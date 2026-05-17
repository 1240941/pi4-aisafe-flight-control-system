# US102 — Safety report and termination policy

## 1. Context

US102 extends US101 with **structured storage** of safety events, richer reporting, and coordinated **termination** when too many violations occur.

## 2. Requirements (summary)

- Persist safety events for the final report (in-memory records).
- Include counts: loss of separation, predicted, suppressed lines.
- React with **SIGUSR1** and optional **termination** when event count crosses threshold (report file is **US109**).
- Terminate children when violation count crosses threshold (shared with US101).

## 3. How it works

| Step              | Component                                                                                  |
|-------------------|--------------------------------------------------------------------------------------------|
| During simulation | `sim_safety_on_position_update` stores `SimSafetyEventRecord` entries; may signal children |
| Threshold         | `sim_run` checks `sim_safety_total_events()` → `sim_run_force_stop_children`               |
| End of run        | `sim_safety_flush_buffered` + `sim_safety_print_summary` on stderr                         |
| Threshold stop    | `sim_run_force_stop_children` when events ≥ `SAFETY_VIOLATION_TERMINATE_THRESHOLD`         |

**Code:** `SCOMP/sim_safety.c`, `sim_child_signal.c`, orchestration in `SCOMP/sim_run.c`. File report: [us_109/readme.md](us_109/readme.md).

## 4. Implementation status

Implemented (`sim_report.o` in `Makefile`).

## 5. Demonstration

```bash
cd SCOMP
make
./simulator tests/plans/conflict_a.json tests/plans/conflict_b.json
```

Watch stderr for SIGUSR1-related messages; run may stop early if threshold is hit.

## 6. Observations

- See US101 for separation geometry; US102 focuses on **reaction** (signals + stop).
- Final PASS/FAIL file is **US109** (`simulation_report.txt`).
