# US108 - Step-by-step simulation synchronization with semaphores

## 1. Context

**US108** requires the simulation engine to advance all **flight child processes** and the **parent sync thread** in **lockstep** through each simulation time step. Progression is gated by **POSIX named semaphores** (`sem_open`, `sem_wait`, `sem_post`), not by pipe bytes.

Each flight writes its latest `FlightSimulation` record into **shared memory** (`SimSharedRegion.latest[]`); the parent reads that snapshot only after every active child has signalled completion for the current step.

## 2. Requirements (summary)

- Semaphores control progression of **each simulation time step**.
- All active flight processes compute **one** physics step per global tick.
- The parent does not advance to step `s + 1` until every active child has finished step `s`.
- Parent safety/report threads (US106/US107) run **after** the semaphore barrier for step `s` (pthread condition variables between parent threads).

## 3. Semaphore protocol (per flight)

For flight index `i`, the parent creates two named semaphores when `sim_shared_create()` runs:

| Semaphore     | Initial value | Parent                                       | Child                             |
|---------------|---------------|----------------------------------------------|-----------------------------------|
| `tick_sem[i]` | 0             | `sem_post` - release child for next step     | `sem_wait` - block until tick     |
| `done_sem[i]` | 0             | `sem_wait` - block until child finished step | `sem_post` - signal step complete |

Names: `/scomp_<parent_pid>_tick_<i>` and `/scomp_<parent_pid>_done_<i>`.

### Global step loop (`parent_sync_thread`)

For each global step index `s`:

1. **Release** - `sem_post(tick_sem[i])` for every flight `i` still active (`counts_read[i] < reg_esperados[i]`).
2. **Compute** - each child wakes on `sem_wait(tick)`, runs `physics_apply_step()`, stores result in `shared->latest[i]`, then `sem_post(done)`.
3. **Collect** - parent `sem_wait(done_sem[i])` for each active flight, then copies `shared->latest[i]` into `simulation[i][]`.
4. **Parent barrier (US106)** - broadcast `step_ready`; wait on `safety_done` before posting ticks for step `s + 1`.

Shutdown: `shared->stop = 1` and post all `tick_sem` to unblock children waiting on a tick.

## 4. Code map

| File                            | Role                                                                          |
|---------------------------------|-------------------------------------------------------------------------------|
| `sim_shared.c` / `sim_shared.h` | SHM (`shm_open` + `mmap`), named semaphores, EINTR-safe `sem_wait`/`sem_post` |
| `sim_child.c`                   | Child loop: `sem_wait(tick)` → physics → SHM → `sem_post(done)`               |
| `sim_parent_threads.c`          | `parent_sync_thread`: global step loop with tick/done semaphores              |
| `sim_run.c`                     | `sim_shared_create`, `fork`, `parent_sim_run_threads`, teardown               |

Legacy pipe-based sync is kept under `Sprint2/` for reference only; the active `Makefile` does **not** link `sim_pipe.c`.

## 5. Build and test

```bash
cd SCOMP
make clean && make
./simulator tests/plans/fleet_sep_01.json tests/plans/fleet_sep_02.json
```

Expect aligned `[live] time step` lines for both flights and **PASS** in `simulation_report.txt`.

Conflict scenario (still valid lockstep; safety fires on same step index):

```bash
./simulator tests/plans/conflict_a.json tests/plans/conflict_b.json
```

## 6. Related user stories

| US          | Role                                                                   |
|-------------|------------------------------------------------------------------------|
| US103       | Conceptual **global time-step index** and barrier before safety checks |
| US106       | Three parent pthreads; sync thread waits for safety after each step    |
| US107       | Safety reads `shared->latest[]`; report thread via condition variables |
| US101/US102 | Separation rules and SIGUSR1 after each synchronized step              |
