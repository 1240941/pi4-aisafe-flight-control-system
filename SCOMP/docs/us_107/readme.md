# US107 - Notify report thread on safety violation

## 1. Context

**US107** extends the **US106** parent-thread model. The safety thread monitors `SimSharedRegion.latest[]`; on violation it signals the report thread under a mutex. The report thread logs immediately to **stderr** and appends to `simulation_report.txt` before the final **US109** summary.

Implementation lives in **`SCOMP/`** (`sim_parent_threads.c`, `sim_safety.c`, `sim_report.c`).

## 2. Requirements (summary)

- Safety thread monitors shared memory for flight conflicts at each step `s`.
- On violation, signal the report thread using **condition variables** (`violation`, `violation_done`).
- Report thread waits, processes the event, and logs it.
- Mutex locking ensures thread-safe notification.

## 3. How it works

```text
parent_safety_thread
  → wait step_ready → sim_safety_check_shared_step(...)
       → on violation: signal violation (condvar)
parent_report_thread
  → wait violation → stderr + sim_report_append_live_violation
       → signal violation_done
  → safety signals safety_done → sync advances s
```

**Build:** `cd SCOMP && make` → `./simulator tests/plans/conflict_a.json tests/plans/conflict_b.json`  
See [`../README.md`](../README.md).

## 4. Design artifacts

- Component view: [`../README.md`](../README.md)
- Threads: `SCOMP/sim_parent_threads.c` (`parent_safety_thread`, `parent_report_thread`)
- Safety checks: `SCOMP/sim_safety.c` (`sim_safety_check_shared_step`, `sim_safety_log_event_realtime`)
- Live report append: `SCOMP/sim_report.c` (`sim_report_append_live_violation`)
- Parent model: [us_106/readme.md](us_106/readme.md)

## 5. Implementation status

| Item                                                          | Status      |
|---------------------------------------------------------------|-------------|
| `parent_safety_thread`                                        | Implemented |
| `parent_report_thread`                                        | Implemented |
| `violation` / `violation_done` handshake                      | Implemented |
| `sim_report_append_live_violation`                            | Implemented |
| Linked in `Makefile` (`sim_parent_threads.o`, `sim_report.o`) | Yes         |

## 6. Tests / demonstration

Manual:

```bash
cd SCOMP
make
./simulator tests/plans/conflict_a.json tests/plans/conflict_b.json
```

Expect `[safety report]` on stderr and live lines in `simulation_report.txt` during the run.

## 7. Observations

- US102 (SIGUSR1, threshold) still runs inside safety checks; US107 adds live file append only.
- Final structured report remains **US109**.
- Related: [us_106](us_106/readme.md), [us_101](us_101/readme.md), [us_109](us_109/readme.md).
