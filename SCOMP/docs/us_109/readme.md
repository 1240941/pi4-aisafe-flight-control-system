# US109 - Relatório final da simulação

## 1. Context

After the synchronized multi-flight run completes (US100–US108), **US109** produces a **file report** with validation outcome **PASS** or **FAIL**, aggregated safety events, per-flight execution status, and trajectory summaries.

Implementation lives in **`SCOMP/`** (`sim_report.c`, `sim_report.h`; invoked from `sim_run.c` after `waitpid`).

## 2. Requirements (summary)

- Write a human-readable report to disk (`simulation_report.txt` - `SIM_REPORT_FILENAME` in `sim_config.h`).
- Include simulation metadata (flight count, steps per segment, threshold termination flag).
- List **safety violation events** with positions, velocities, separation at event time.
- Summarize each flight: execution status, records received vs expected, trajectory table.
- **PASS** only if: no abort, all flights OK with full record count, **zero** loss-of-separation and **zero** predicted conflicts.

## 3. How it works

```text
run_simulation (parent)
  → … US100 fork, US108 sync, US101/US102 safety …
  → waitpid on all children
  → sim_safety_flush_buffered / sim_safety_print_summary (stderr)
  → sim_report_write_file(SIM_REPORT_FILENAME, …)
       → validation_pass(…) → PASS or FAIL banner
  → sim_ui_print_reports (stdout)
```

**Build:** `cd SCOMP && make` → `./simulator flight_plan.json flight_plan_2.json`  
See [`../README.md`](../README.md).

## 4. Design artifacts

- Component view: [`../README.md`](../README.md)
- Report writer: `SCOMP/sim_report.c`, `SCOMP/sim_report.h`
- Filename constant: `SIM_REPORT_FILENAME` in `SCOMP/sim_config.h`
- Event source: `sim_safety_stored_event()` in `SCOMP/sim_safety.c`
- Test plans: [`../tests/plans/README.md`](../tests/plans/README.md)

## 5. Implementation status

| Item                                  | Status                           |
|---------------------------------------|----------------------------------|
| `sim_report_write_file`               | Implemented                      |
| PASS/FAIL in `validation_pass`        | Implemented                      |
| Stored events from `sim_safety`       | Up to `SAFETY_MAX_STORED_EVENTS` |
| Linked in `Makefile` (`sim_report.o`) | Yes                              |

## 6. Tests / demonstration

Manual:

```bash
cd SCOMP
make
./simulator flight_plan.json flight_plan_2.json
cat simulation_report.txt
```

**PASS:** separated trajectories, full record counts, clean exit. **FAIL:** overlapping plans, threshold stop, or incomplete records.

## 7. Observations

- US102 feeds events that US109 prints; US101 performs the geometry checks; US107 may append live lines during the run.
- Report filename is **`simulation_report.txt`**, not `sim_report.txt`.
- Related: [us_101](us_101/readme.md), [us_102](us_102/readme.md), [us_107](us_107/readme.md).
