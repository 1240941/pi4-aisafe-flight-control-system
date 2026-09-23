# US100 — Multi-process flight simulator

## 1. Context

US100 delivers the **C simulator core**: load flight plan JSON, run **one child process per plan**, communicate via **pipes**, handle **signals**, and collect results in the parent with **`waitpid`**.

Implementation lives in **`SCOMP/`** (not `eapli.base`).

## 2. Requirements (summary)

- Read flight plan(s) from JSON file(s).
- `fork()` one child per plan; parent coordinates I/O.
- `pipe()` for `FlightSimulation` records (fixed-size structs).
- Signal handling (`SIGINT` stop, child lifecycle).
- Parent prints a report after children exit.

## 3. How it works

```text
sim_main (argv = JSON paths)
  → load_flight_plan_json → FlightPlan[]
  → run_simulation (sim_run.c)
       → pipe + fork per flight
       → child: sim_child → flight_physics → write FlightSimulation
       → parent: read pipe(s), optional safety (US101), waitpid
       → sim_ui_print_reports (stdout)
```

**Build:** `cd SCOMP && make` → `./simulator plan.json`  
See [`../README.md`](../README.md).

## 4. Design artifacts

- Component view: [`../README.md`](../README.md)
- Types: `SCOMP/flight_simulator.h`, `SCOMP/sim_config.h`

## 5. Implementation status

| Item                        | Status                                                 |
|-----------------------------|--------------------------------------------------------|
| JSON load                   | Implemented (`load_flight_plan_json.c`)                |
| fork / pipe / wait          | Implemented (`sim_run.c`, `sim_child.c`, `sim_pipe.c`) |
| Physics steps               | Implemented (`flight_physics.c`)                       |
| SIGINT / terminate          | Implemented (`sim_signal.c`)                           |
| Makefile target `simulator` | Implemented (`SCOMP/Makefile`)                         |

## 6. Tests / demonstration

Manual:

```bash
cd SCOMP
make
./simulator flight_plan.json
```

Expect per-flight tables on stdout; exit code 0 on success.

## 7. Observations

- US101/US102/US103/US109 extend the same parent loop; see [us_101](us_101/readme.md), [us_102](us_102/readme.md), [us_103](us_103/readme.md), [us_109](us_109/readme.md).
- On Windows, build and run under **WSL** in `SCOMP/`.
