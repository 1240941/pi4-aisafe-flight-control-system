# US106 - Parent threading model

## 1. Context

**US106** moves orchestration in the **parent process** from a single blocking loop into **pthread workers** that cooperate via **mutex + condition variables** (`ParentSimCtrl` in `sim_parent_threads.h`). US110 adds a fourth thread (**environment**) on the same control structure.

Implementation lives in **`SCOMP/`** (`sim_parent_threads.c`, `sim_parent_threads.h`).

## 2. Requirements (summary)

- Parent runs dedicated threads for simulation coordination (alongside `fork` child processes).
- Threads synchronize with `pthread_mutex_t` and `pthread_cond_t` (`step_ready`, `safety_done`, `violation`, `env_done`, …).
- Safety checks and live reporting proceed without blocking child processes.
- Sync thread waits for safety (and environment) before posting the next tick batch.

## 3. How it works

```text
run_simulation (parent)
  → sim_shared_create + fork children
  → parent_sim_run_threads()
       → parent_environment_thread (US110)
       → parent_sync_thread (US103/US108)
       → parent_safety_thread (US107)
       → parent_report_thread (US107)
  → pthread_join all → waitpid → US109 report
```

**Build:** `cd SCOMP && make` → `./simulator tests/plans/fleet_sep_01.json tests/plans/fleet_sep_02.json`  
See [`../README.md`](../README.md).

## 4. Design artifacts

- Component view: [`../README.md`](../README.md)
- Thread model: `SCOMP/sim_parent_threads.c`, `SCOMP/sim_parent_threads.h`
- Startup: `parent_sim_run_threads()` in `SCOMP/sim_run.c`
- SHM used by sync thread: `SCOMP/sim_shared.c`
- Legacy single-thread loop: `SCOMP/Sprint2/`

## 5. Implementation status

| Item                                          | Status                   |
|-----------------------------------------------|--------------------------|
| Four parent pthreads (incl. environment)      | Implemented              |
| Mutex/condvar sync ↔ safety ↔ report          | Implemented              |
| `parent_sim_run_threads` + join               | Implemented              |
| Linked in `Makefile` (`sim_parent_threads.o`) | Yes                      |
| Legacy single-thread parent loop              | Removed (see `Sprint2/`) |

## 6. Tests / demonstration

Manual:

```bash
cd SCOMP
make
./simulator tests/plans/fleet_sep_01.json tests/plans/fleet_sep_02.json
```

During the run, stderr shows `[live]` progress; conflict plans also show `[safety report]` lines.

## 7. Observations

- Children are **processes** (US100); parent coordination is **threads** (US106).
- Related: [us_107](us_107/readme.md), [us_108](us_108/readme.md), [us_110](us_110/readme.md).
