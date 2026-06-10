# US107 — Notify report thread via condition variables on safety violation

## 1. Context

**US107** extends the **US106** parent-thread model (sync + safety + report). The safety thread monitors `SimSharedRegion.latest[]` directly; on violation it signals the report thread under a mutex. The report thread logs immediately to **stderr** and appends to `simulation_report.txt` before the final **US109** summary.

## 2. Requirements (summary)

- Safety violation detection thread monitors shared memory for flight conflicts.
- On violation, signal the report generation thread using condition variables.
- Report thread waits on the condition variable, processes the event, and logs it.
- Mutex locking ensures thread-safe notification.

## 3. How it works (on top of US106)

US106 provides three pthreads in `sim_parent_threads.c`:

| Thread                 | Role                                                                                                                              |
|------------------------|-----------------------------------------------------------------------------------------------------------------------------------|
| `parent_sync_thread`   | **US108:** `tick`/`done` semaphores with children; copies `latest[]` into `simulation[][]`                                        |
| `parent_safety_thread` | **US107:** reads `shared->latest[]` via `sim_safety_check_shared_step()`                                                          |
| `parent_report_thread` | **US107:** waits on `violation` / `violation_done`, logs via `sim_safety_log_event_realtime` + `sim_report_append_live_violation` |

Handshake per violation (mutex + `while`):

1. Safety sets `violation_detail` + `violation_event_index`, signals `violation`.
2. Report logs to stderr and `simulation_report.txt`, clears `violation_pending`, signals `violation_done`.
3. Safety continues to the next pair / step.

**US102** unchanged: safety still sends `SIGUSR1` and checks `SAFETY_VIOLATION_TERMINATE_THRESHOLD`.

**Code:** `sim_parent_threads.c`, `sim_safety.c` (`sim_safety_check_shared_step`, `sim_safety_log_event_realtime`), `sim_report.c` (`sim_report_append_live_violation`).

## 4. Build and test

```bash
cd SCOMP
make clean && make
./simulator tests/plans/conflict_a.json tests/plans/conflict_b.json
```

Expect `[safety report]` on stderr and `[live safety]` lines in `simulation_report.txt` during the run.

## 5. Related user stories

| US    | Role                                                    |
|-------|---------------------------------------------------------|
| US106 | Parent sync + safety + report threads (`ParentSimCtrl`) |
| US101 | Separation rules (`sim_safety.c`)                       |
| US102 | SIGUSR1 + termination threshold                         |
| US109 | Final validated report file                             |
