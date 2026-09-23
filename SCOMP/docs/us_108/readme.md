# US108 - Step synchronization with semaphores

## 1. Context

**US108** advances all **flight child processes** and the **parent sync thread** in **lockstep** through each simulation time step. Progression is gated by **POSIX named semaphores** (`sem_open`, `sem_wait`, `sem_post`). Each flight writes its latest record into **shared memory** (`SimSharedRegion.latest[]`).

Implementation lives in **`SCOMP/`** (`sim_shared.c`, `sim_child.c`, `sim_parent_threads.c`).

## 2. Requirements (summary)

- Semaphores control progression of **each simulation time step**.
- All active flight processes compute **one** physics step per global tick.
- Parent does not advance to step `s + 1` until every active child has finished step `s`.
- Parent safety/report threads (US106/US107) run **after** the semaphore barrier.

## 3. How it works

```text
parent_sync_thread (step s)
  → env_step (US110) → wait env_done
  → sem_post(tick_sem[i]) for each active flight
  → child: sem_wait(tick) → physics → SHM latest[i] → sem_post(done)
  → parent: sem_wait(done_sem[i]) → copy latest[] → simulation[][]
  → signal safety → wait safety_done → s++
```

**Build:** `cd SCOMP && make` → `./simulator tests/plans/fleet_sep_01.json tests/plans/fleet_sep_02.json`  
See [`../README.md`](../README.md).

## 4. Design artifacts

- Component view: [`../README.md`](../README.md)
- SHM + semaphores: `SCOMP/sim_shared.c`, `SCOMP/sim_shared.h`
- Child loop: `SCOMP/sim_child.c`
- Sync thread: `SCOMP/sim_parent_threads.c` (`parent_sync_thread`)
- Semaphore names: `/scomp_<parent_pid>_tick_<i>`, `/scomp_<parent_pid>_done_<i>`
- Legacy pipes: `SCOMP/Sprint2/` (not linked in active `Makefile`)

## 5. Implementation status

| Item                                  | Status      |
|---------------------------------------|-------------|
| Named semaphores per flight           | Implemented |
| SHM `latest[]` child → parent         | Implemented |
| EINTR-safe `sem_wait` / `sem_post`    | Implemented |
| Sync thread + safety wait (US106)     | Implemented |
| Linked in `Makefile` (`sim_shared.o`) | Yes         |

## 6. Tests / demonstration

Manual:

```bash
cd SCOMP
make
./simulator tests/plans/fleet_sep_01.json tests/plans/fleet_sep_02.json
```

Expect aligned `[live] time step` lines and **PASS** in `simulation_report.txt`.

## 7. Observations

- US103 defines the global step index; US108 is the semaphore + SHM mechanism.
- Related: [us_103](us_103/readme.md), [us_106](us_106/readme.md), [us_110](us_110/readme.md).
