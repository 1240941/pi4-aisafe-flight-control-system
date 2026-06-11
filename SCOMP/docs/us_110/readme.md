# US110 - Environmental influences (wind) in simulation

## 1. Context

**US110** adds dynamic environmental conditions to the C simulator. A dedicated **environment thread** in the parent process loads wind speed and direction from the **Weather TCP service** (US044) and writes them into **shared memory** before each simulation time step. Flight children read `shared->environment` and apply wind drift in `flight_physics.c`.

## 2. Requirements (summary)

- Parent spawns an **environment thread** at simulation start.
- Thread loads wind configuration from the weather service (`CONSULT|area|yyyy-MM-dd`).
- Environment data is written to `SimSharedRegion.environment` at **each time step**.

## 3. How it works

| Step         | Behaviour                                                                              |
|--------------|----------------------------------------------------------------------------------------|
| Start        | `parent_sim_run_threads` creates `parent_environment_thread` (US110).                  |
| Per step `s` | Sync thread sets `steps_env_requested = s+1`, waits for `env_done`.                    |
| Environment  | Fetches wind (TCP or defaults), writes `shared->environment`.                          |
| Children     | After `sem_wait(tick)`, `physics_apply_step(..., &shared->environment)` applies drift. |

### Shared memory

```c
typedef struct {
    int step_index;
    double wind_direction_deg;
    double wind_speed_mps;
    char area_code[32];
    int valid;
} SimEnvironmentData;
```

### Configuration (environment variables)

| Variable               | Default      | Purpose                        |
|------------------------|--------------|--------------------------------|
| `WEATHER_TCP_HOST`     | `127.0.0.1`  | Weather server host            |
| `WEATHER_TCP_PORT`     | `10100`      | Weather server port            |
| `WEATHER_TCP_EMAIL`    | -            | Weather Person login           |
| `WEATHER_TCP_PASSWORD` | -            | Weather Person password        |
| `WEATHER_AREA`         | `PT_NORTH`   | Air control area for `CONSULT` |
| `WEATHER_CONSULT_DAY`  | `2026-06-01` | Day for `CONSULT`              |

If the service is unavailable or credentials are missing, the simulator uses a **default wind profile** (`sim_config.h`).

## 4. Build and test

```bash
cd SCOMP
make clean && make
./simulator flight_plan.json
```

With backoffice weather TCP server running:

```bash
export WEATHER_TCP_EMAIL=wx@aisafe.com
export WEATHER_TCP_PASSWORD=<password>
export WEATHER_AREA=PT_NORTH
./simulator tests/plans/fleet_sep_01.json tests/plans/fleet_sep_02.json
```

## 5. Code map

| File                    | Role                                       |
|-------------------------|--------------------------------------------|
| `sim_environment.c`     | Environment thread + defaults              |
| `sim_weather_service.c` | TCP client (`LOGIN`, `CONSULT`)            |
| `sim_shared.h`          | `SimEnvironmentData` in SHM                |
| `sim_parent_threads.c`  | Sync waits for env before `sem_post(tick)` |
| `flight_physics.c`      | Wind drift on horizontal position          |

## 6. Related user stories

| US    | Role                                          |
|-------|-----------------------------------------------|
| US044 | Weather TCP server (Java backoffice)          |
| US108 | Step barrier before children read environment |
| US106 | Parent threading model                        |
