# US109 — Relatório final da simulação

## 1. Context

After the synchronized multi-flight run completes (US100–US103), **US109** produces a **file report** with validation outcome **PASS** or **FAIL**, aggregated safety events, per-flight execution status, and trajectory summaries.

Implementation: `SCOMP/sim_report.c`, `SCOMP/sim_report.h`; invoked from `sim_run.c` after `waitpid`.

## 2. Requirements (summary)

- Write a human-readable report to disk (`simulation_report.txt` by default — see `SIM_REPORT_FILENAME` in `sim_config.h`).
- Include simulation metadata (flight count, steps per segment, threshold termination flag).
- List **safety violation events** with positions, velocities, separation at event time.
- Summarize each flight: execution status, records received vs expected, trajectory table.
- **PASS** only if: run completed without abort, all flights exited OK with full record count, **zero** loss-of-separation and **zero** predicted conflict events.

## 3. How it works

```text
run_simulation (parent)
  → … US100 fork/pipes, US103 sync loop, US101/US102 safety …
  → waitpid on all children
  → sim_safety_flush_buffered / sim_safety_print_summary (stderr)
  → sim_report_write_file(SIM_REPORT_FILENAME, …)
       → reads sim_safety_stored_event(i)
       → validation_pass(…) → PASS or FAIL banner
  → sim_ui_print_reports (stdout)
```

| Output               | Stream / file                                                       |
|----------------------|---------------------------------------------------------------------|
| Live / safety detail | stderr (during run)                                                 |
| Per-flight tables    | stdout (after report write)                                         |
| **US109 report**     | `simulation_report.txt` (and line on stderr: “Final report saved…”) |

## 4. Report contents (sections)

1. **FINAL VALIDATION RESULT** (PASS/FAIL) — top and bottom.
2. **Summary** — flights, steps, safety counters, threshold stop yes/no.
3. **Flight execution status** — `COMPLETED OK`, `INCOMPLETE`, `EXIT ERROR`, `TERMINATED BY SIGNAL`, etc.
4. **Safety violation events (detailed)** — structured `SimSafetyEventRecord` (too-close-now vs predicted).
5. **Flight trajectory data** — tabular `FlightSimulation` rows per flight.

## 5. Implementation status

| Item                                    | Status                           |
|-----------------------------------------|----------------------------------|
| `sim_report_write_file`                 | Implemented                      |
| Linked in `Makefile` (`sim_report.o`)   | Yes                              |
| PASS/FAIL criteria in `validation_pass` | Implemented                      |
| Stored events from `sim_safety`         | Up to `SAFETY_MAX_STORED_EVENTS` |

## 6. Demonstration

```bash
cd SCOMP
make
./simulator flight_plan.json flight_plan_2.json
cat simulation_report.txt
```

- **PASS example:** separated trajectories, full record counts, clean exit.
- **FAIL example:** duplicate overlapping plans, threshold stop, or incomplete records — see [`../tests/plans/README.md`](../tests/plans/README.md).

## 7. Observations

- US102 (SIGUSR1, threshold) feeds events that US109 prints; US101 performs the geometry checks.
- The report filename is **`simulation_report.txt`** (`SIM_REPORT_FILENAME`), not `sim_report.txt`.
- See also [`../README.md`](../README.md) (component diagram and group self-assessment).
