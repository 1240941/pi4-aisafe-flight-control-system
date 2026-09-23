# US103 — Sincronização por passo de tempo

## 1. Context

**US103** ensures all flights advance on the **same simulation time step** before the parent compares positions for safety (US101). Without this barrier, pipes could deliver records at different logical times and invalidate separation checks.

## 2. Requirements (summary)

- Parent drives a **global step index** across active flights.
- Each child waits for a **sync tick** from the parent before producing the next `FlightSimulation` record.
- Parent reads one record per flight per step, then runs safety for that step.

## 3. How it works

| Step   | Behaviour                                                                                      |
|--------|------------------------------------------------------------------------------------------------|
| Setup  | Per flight: **data pipe** (child → parent) + **sync pipe** (parent → child).                   |
| Loop   | Parent writes `SIM_SYNC_TICK_BYTE` on each active sync pipe.                                   |
| Child  | `sim_child_run` blocks until tick received, runs one physics step, writes struct to data pipe. |
| Parent | Reads one `FlightSimulation` per flight for that step → `sim_safety_on_position_update`.       |

**Code:** `read_flights_timestep_sync` in `SCOMP/sim_run.c`; sync byte defined in `sim_config.h`.

## 4. Implementation status

Implemented — this is the **active** read path in `run_simulation` (not the legacy poll-based helper).

## 5. Demonstration

```bash
cd SCOMP
make
./simulator tests/plans/fleet_sep_01.json tests/plans/fleet_sep_02.json
```

With separated plans, steps stay aligned; safety events refer to consistent simulated times.

## 6. Related documentation

- US100 (pipes/fork): [us_100/readme.md](us_100/readme.md)
- US101/US102 (safety): [us_101/readme.md](us_101/readme.md), [us_102/readme.md](us_102/readme.md)
- Overview: [../README.md](../README.md)
