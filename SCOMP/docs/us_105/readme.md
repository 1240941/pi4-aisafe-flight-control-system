# US105 - Hybrid simulation environment with shared memory

## 1. Context

**US105** initializes the Sprint 3 flight simulator with a **multi-threaded parent process**, **forked child flight processes**, and a **POSIX shared memory segment** for inter-process data exchange. Named semaphores (US108) and parent pthreads (US106) build on this foundation.

Implementation lives in **`SCOMP/`** (`sim_run.c`, `sim_shared.c`, `sim_child.c`).

## 2. Requirements (summary)

- Parent process spawns dedicated threads for orchestration (US106).
- Each flight runs as an independent child process (`fork`, US100).
- A shared memory segment is allocated and initialized (`SimSharedRegion` via `shm_open` / `mmap`).
- Flight processes are configured to use semaphores for step synchronization (US108).
- Component implemented in C using threads, mutexes, condition variables, and signals.

## 3. How it works

```text
run_simulation (parent, sim_run.c)
  → sim_shared_create() - shm_open + mmap + tick/done semaphores
  → fork() per flight plan → sim_child_run (US100)
  → parent_sim_run_threads() - US106/US110 on same SimSharedEnv
  → pthread_join → waitpid → sim_shared_teardown()
child (sim_child.c)
  → sim_shared_child_open_sems(owner_pid, index)
  → loop: sem_wait(tick) → physics → SHM latest[i] → sem_post(done)
```

**Build:** `cd SCOMP && make` → `./simulator tests/plans/fleet_sep_01.json tests/plans/fleet_sep_02.json`  
See [`../README.md`](../README.md).

## 4. Design artifacts

- Component view: [`../README.md`](../README.md)
- Orchestration: `SCOMP/sim_run.c` (`run_simulation`)
- SHM + semaphores: `SCOMP/sim_shared.c`, `SCOMP/sim_shared.h`
- Child loop: `SCOMP/sim_child.c`, `SCOMP/sim_child_signal.c`
- Parent threads (downstream): `SCOMP/sim_parent_threads.c`
- Legacy pipe model: `SCOMP/Sprint2/` (not linked in active `Makefile`)

## 5. Implementation status

| Item                                              | Status      |
|---------------------------------------------------|-------------|
| `shm_open` / `mmap` shared region                 | Implemented |
| Named semaphores per flight (`tick` / `done`)     | Implemented |
| `fork` + `waitpid` per JSON plan (US100)          | Implemented |
| Child reads/writes `SimSharedRegion.latest[]`     | Implemented |
| Parent threads on shared env (US106)              | Implemented |
| `sim_shared_teardown` on normal / error exit      | Implemented |
| Linked in `Makefile` (`sim_shared.o`, `sim_run.o`, `sim_child.o`) | Yes |

## 6. Tests / demonstration

Manual:

```bash
cd SCOMP
make
./simulator tests/plans/fleet_sep_01.json tests/plans/fleet_sep_02.json
```

Expect `[live]` progress on stderr, aligned time steps, and **`simulation_report.txt`** with PASS/FAIL (US109).

## 7. Observations

- US105 replaces the Sprint 2 pipe-sync model with SHM + semaphores (US108).
- Environment wind (US110) is stored in `SimSharedRegion.environment` before each tick batch.
- Related: [us_100](us_100/readme.md), [us_106](us_106/readme.md), [us_108](us_108/readme.md), [us_110](us_110/readme.md).
