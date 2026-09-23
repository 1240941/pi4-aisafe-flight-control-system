# US101 — Real-time separation monitoring

## 1. Context

While the US100 parent reads position updates from children, **US101** compares flights in memory and detects **loss of separation** (horizontal / vertical limits) and optional **predicted** conflicts over a short horizon.

## 2. Requirements (summary)

- After each position update, compare the flight with others already received at the same logical time.
- Use project constants for min horizontal (NM) and vertical (ft) separation (`sim_config.h`).
- Emit human-readable alerts (buffered, flushed to **stderr**).
- Counters: loss-of-separation events, predicted events, suppressed detail lines.
- Optional: stop simulation after **N** safety events (`SAFETY_VIOLATION_TERMINATE_THRESHOLD`).

## 3. How it works

1. `sim_safety_reset()` at start of `run_simulation`.
2. On each `FlightSimulation` read, `sim_safety_on_position_update(flight_idx, rec_idx, …)`:
   - Haversine horizontal distance + altitude difference vs thresholds.
   - If violated → increment counters, buffer detail line, optionally `SIGUSR1` to conflicting pair (US102 path).
3. After children finish: `sim_safety_flush_buffered(stderr)`, `sim_safety_print_summary(stderr)`.
4. Then `sim_report_write_file` → `simulation_report.txt` (US109), then stdout flight tables (`sim_ui`).

**Code:** `SCOMP/sim_safety.c`, `SCOMP/sim_safety.h`, hooks in `SCOMP/sim_run.c`.

## 4. Configuration

Defined in `SCOMP/sim_config.h` (examples):

- `SAFETY_MIN_HORIZONTAL_NM`, `SAFETY_MIN_VERTICAL_FT`
- `SAFETY_PREDICT_HORIZON_S`
- `SAFETY_VIOLATION_TERMINATE_THRESHOLD`
- `SAFETY_MAX_DETAIL_LINES` (cap verbose output)

## 5. Implementation status

Implemented and linked in `SCOMP/Makefile` (`sim_safety.o`).

## 6. Demonstration

```bash
cd SCOMP
make
./simulator flight_plan.json flight_plan_2.json
```

Watch **stderr** for safety lines before stdout reports. Duplicate plans in two slots increase conflict counts.

## 7. Observations

- **Predicted** conflicts are often zero when trajectories already violate separation at the current step.
- Flight index in messages is the **slot** (1-based), not `plan_id` string from JSON.
- Related: [us_102](us_102/readme.md) (SIGUSR1), [us_103](us_103/readme.md) (sync), [us_109](us_109/readme.md) (report file).
