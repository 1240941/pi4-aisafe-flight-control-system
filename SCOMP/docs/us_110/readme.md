# US110 - Environmental influences (wind)

## 1. Context

**US110** adds dynamic environmental conditions to the C simulator. A dedicated **environment thread** in the parent loads wind speed and direction from the **Weather TCP service** (US044) and writes them into **shared memory** before each simulation time step. Children apply wind drift in `flight_physics.c`.

Implementation lives in **`SCOMP/`** (`sim_environment.c`, `sim_weather_service.c`).

## 2. Requirements (summary)

- Parent spawns an **environment thread** at simulation start (US106).
- Thread loads wind from the weather service (`CONSULT|area|yyyy-MM-dd`).
- Environment data is written to `SimSharedRegion.environment` at **each time step**.
- If the service is unavailable, use a **default wind profile**.

## 3. How it works

```text
parent_sync_thread (step s)
  → request env update → wait env_done
parent_environment_thread
  → TCP LOGIN + CONSULT (or defaults) → shared->environment
parent_sync_thread
  → sem_post(tick_sem[i]) for active flights
child
  → sem_wait(tick) → physics_apply_step(..., &shared->environment) → SHM
```

**Build:** `cd SCOMP && make` → `./simulator flight_plan.json`  
See [`../README.md`](../README.md).

## 4. Design artifacts

- Component view: [`../README.md`](../README.md)
- Environment thread: `SCOMP/sim_environment.c`, `SCOMP/sim_environment.h`
- TCP client: `SCOMP/sim_weather_service.c`
- SHM type: `SimEnvironmentData` in `SCOMP/sim_shared.h`
- Wind drift: `SCOMP/flight_physics.c`
- Env vars: `WEATHER_TCP_HOST`, `WEATHER_TCP_PORT`, `WEATHER_TCP_EMAIL`, `WEATHER_TCP_PASSWORD`, `WEATHER_AREA`, `WEATHER_CONSULT_DAY`

## 5. Implementation status

| Item                                                                | Status      |
|---------------------------------------------------------------------|-------------|
| `parent_environment_thread`                                         | Implemented |
| TCP weather client                                                  | Implemented |
| SHM `environment` write per step                                    | Implemented |
| Wind drift in physics                                               | Implemented |
| Fallback default wind                                               | Implemented |
| Linked in `Makefile` (`sim_environment.o`, `sim_weather_service.o`) | Yes         |

## 6. Tests / demonstration

Manual:

```bash
cd SCOMP
make
./simulator flight_plan.json
```

With backoffice weather TCP on port 10100:

```bash
export WEATHER_TCP_EMAIL=wx@aisafe.com
export WEATHER_TCP_PASSWORD=<password>
export WEATHER_AREA=PT_NORTH
./simulator tests/plans/fleet_sep_01.json tests/plans/fleet_sep_02.json
```

Without server, stderr shows default-wind notice and simulation continues.

## 7. Observations

- US044 (Java backoffice) provides the weather server; SCOMP is the client only.
- Sync thread waits for `env_done` before posting ticks.
- Related: [us_106](us_106/readme.md), [us_108](us_108/readme.md).
