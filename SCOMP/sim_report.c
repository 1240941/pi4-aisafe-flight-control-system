#include "sim_report.h"
#include "sim_config.h"
#include "sim_safety.h"

#include <stdio.h>

static const char *exec_status_label(SimFlightExecStatus st) {
    switch (st) {
    case SIM_EXEC_COMPLETED_OK:
        return "COMPLETED OK";
    case SIM_EXEC_INCOMPLETE:
        return "INCOMPLETE (simulation stopped early)";
    case SIM_EXEC_EXIT_ERROR:
        return "EXIT ERROR";
    case SIM_EXEC_SIGNALED:
        return "TERMINATED BY SIGNAL";
    case SIM_EXEC_WAIT_FAILED:
        return "WAIT FAILED";
    case SIM_EXEC_UNKNOWN:
    default:
        return "UNKNOWN";
    }
}

static const char *safety_kind_label(int kind) {
    if (kind == SIM_SAFETY_EV_LOS) {
        return "Too-close-now";
    }
    if (kind == SIM_SAFETY_EV_PRED) {
        return "Predicted conflict";
    }
    return "Safety event";
}

// Verifica se a simulacao passou em todos os criterios de validacao
static int validation_pass(int flight_count, const SimFlightExecStatus *exec_status, const int *reg_esperados, const int *records_read, int simulation_run_ok, unsigned long loss_events, unsigned long predicted_events) {
    int i;

    if (!simulation_run_ok) {
        return 0;
    }
    if (loss_events > 0 || predicted_events > 0) {
        return 0;
    }
    for (i = 0; i < flight_count; i++) {
        if (exec_status[i] != SIM_EXEC_COMPLETED_OK) {
            return 0;
        }
        if (records_read[i] != reg_esperados[i]) {
            return 0;
        }
    }
    return 1;
}

// Escreve a posicao geografica formatada no relatorio
static void fprintf_position(FILE *out, const Coordinate *pos) {
    fprintf(out, "lat=%.6f lon=%.6f alt=%.1f m", pos->latitude, pos->longitude, pos->altitude);
}

// Escreve os vetores de velocidade formatados no relatorio
static void fprintf_velocity(FILE *out, double vx, double vy, double vz) {
    fprintf(out, "vx=%.2f vy=%.2f vz=%.2f m/s (east/north/vertical)", vx, vy, vz);
}

// Escreve o resumo detalhado da trajetoria de um voo
static void write_flight_trajectory_summary(FILE *out, int flight_index, const FlightPlan *plan, const FlightSimulation *rows, int n) {
    int k;

    fprintf(out, "Flight %d - plan id %d, route %s, type %s\n", flight_index + 1, plan->id, plan->route, plan->type);
    fprintf(out, "  departure time (plan): %s\n", plan->departure_time);
    fprintf(out, "  records received: %d\n", n);
    if (n <= 0) {
        fprintf(out, "\n");
        return;
    }
    fprintf(out, "  time_s  leg seg step  phase      lat        lon        alt_m   TAS_kt  fuel_kg\n");
    for (k = 0; k < n; k++) {
        const FlightSimulation *r = &rows[k];
        fprintf(out, "  %6.1f  %3d %3d %4d  %-8s  %9.4f  %9.4f  %6.0f  %5.0f  %7.1f\n", r->flight_time_s, r->leg_index, r->segment_index, r->step, r->phase, r->position.latitude, r->position.longitude, r->position.altitude, r->tas_knots, r->remaining_fuel_kg);
    }
    {
        const FlightSimulation *last = &rows[n - 1];
        fprintf(out, "  trajectory end: t=%.1f s, distance ~%.2f km, fuel remaining %.1f kg\n\n", last->flight_time_s, last->cumulative_distance_m / 1000.0, last->remaining_fuel_kg);
    }
}

int sim_report_write_file(const char *path, int flight_count, int steps_per_segment, double step_dt_s, const FlightPlan *plans, FlightSimulation **simulation, const int *reg_esperados, const int *records_read, const SimFlightExecStatus *exec_status, int simulation_run_ok, int threshold_terminated) {
    FILE *out;
    unsigned long loss_ev = 0;
    unsigned long pred_ev = 0;
    unsigned long suppressed = 0;
    int pass;
    int i;
    int ev_i;

    if (path == NULL || path[0] == '\0') {
        path = SIM_REPORT_FILENAME;
    }
    out = fopen(path, "w");
    if (out == NULL) {
        perror("sim_report fopen");
        return -1;
    }

    sim_safety_get_counts(&loss_ev, &pred_ev, &suppressed);

    fprintf(out, "============================================================\n");
    fprintf(out, "           FINAL SIMULATION REPORT (US109)\n");
    fprintf(out, "============================================================\n\n");

    pass = validation_pass(flight_count, exec_status, reg_esperados, records_read, simulation_run_ok, loss_ev, pred_ev);
    fprintf(out, "FINAL VALIDATION RESULT: %s\n\n", pass ? "PASS" : "FAIL");

    fprintf(out, "--- Summary ---\n");
    fprintf(out, "Total flights: %d\n", flight_count);
    fprintf(out, "Steps per segment: %d\n", steps_per_segment);
    fprintf(out, "Step time model: path_m / TAS (fallback %.1f s)\n", step_dt_s);
    fprintf(out, "Synchronized run completed without abort: %s\n", simulation_run_ok ? "yes" : "no");
    fprintf(out, "Safety violation threshold termination: %s\n", threshold_terminated ? "yes" : "no");
    fprintf(out, "Safety events - too-close-now: %lu, predicted conflicts: %lu", loss_ev, pred_ev);
    if (suppressed > 0) {
        fprintf(out, ", suppressed detail: %lu", suppressed);
    }
    fprintf(out, "\n\n");

    fprintf(out, "--- Flight execution status ---\n");
    for (i = 0; i < flight_count; i++) {
        const FlightPlan *p = &plans[i];
        fprintf(out, "Flight %d (plan id %d, route %s): %s", i + 1, p->id, p->route, exec_status_label(exec_status[i]));
        fprintf(out, " - records %d / %d expected\n", records_read[i], reg_esperados[i]);
    }
    fprintf(out, "\n");

    fprintf(out, "--- Safety violation events (detailed) ---\n");
    fprintf(out, "Stored structured events: %d\n\n", sim_safety_stored_event_count());
    for (ev_i = 0; ev_i < sim_safety_stored_event_count(); ev_i++) {
        const SimSafetyEventRecord *ev = sim_safety_stored_event(ev_i);
        if (ev == NULL) {
            continue;
        }
        fprintf(out, "Event %d: %s\n", ev_i + 1, safety_kind_label(ev->kind));
        fprintf(out, "  Simulated time: %.1f s\n", ev->time_s);
        fprintf(out, "  Flights: %d vs %d (plan ids %d, %d)\n", ev->flight_a + 1, ev->flight_b + 1, ev->plan_a, ev->plan_b);
        fprintf(out, "  Separation at event: horizontal %.1f m, vertical %.1f m\n", ev->horiz_m, ev->vert_m);
        fprintf(out, "  Flight %d position: ", ev->flight_a + 1);
        fprintf_position(out, &ev->pos_a);
        fprintf(out, "\n  Flight %d velocity: ", ev->flight_a + 1);
        fprintf_velocity(out, ev->vx_a, ev->vy_a, ev->vz_a);
        fprintf(out, "\n  Flight %d position: ", ev->flight_b + 1);
        fprintf_position(out, &ev->pos_b);
        fprintf(out, "\n  Flight %d velocity: ", ev->flight_b + 1);
        fprintf_velocity(out, ev->vx_b, ev->vy_b, ev->vz_b);
        fprintf(out, "\n\n");
    }
    if (sim_safety_stored_event_count() == 0) {
        fprintf(out, "(no safety violation events recorded)\n\n");
    }

    fprintf(out, "--- Flight trajectory data (as received) ---\n\n");
    for (i = 0; i < flight_count; i++) {
        int n = records_read[i];
        if (n > reg_esperados[i]) {
            n = reg_esperados[i];
        }
        if (simulation != NULL && simulation[i] != NULL) {
            write_flight_trajectory_summary(out, i, &plans[i], simulation[i], n);
        }
    }

    fprintf(out, "============================================================\n");
    fprintf(out, "Validation criteria: PASS if the run finished without abort,\n");
    fprintf(out, "all flights completed with exit status 0 and full record count,\n");
    fprintf(out, "and there are zero too-close-now events and zero predicted conflicts.\n");
    fprintf(out, "FINAL VALIDATION RESULT: %s\n", pass ? "PASS" : "FAIL");
    fprintf(out, "============================================================\n");

    if (fclose(out) != 0) {
        perror("sim_report fclose");
        return -1;
    }

    fprintf(stderr, "Final report saved to %s (validation: %s)\n", path, pass ? "PASS" : "FAIL");
    return 0;
}

// US107: append em tempo real antes do relatorio final US109
int sim_report_append_live_violation(const char *path, const char *detail_line) {
    FILE *out;

    if (detail_line == NULL || detail_line[0] == '\0') {
        return 0;
    }
    if (path == NULL || path[0] == '\0') {
        path = SIM_REPORT_FILENAME;
    }
    out = fopen(path, "a");
    if (out == NULL) {
        perror("sim_report live violation fopen");
        return -1;
    }
    fprintf(out, "[live safety] %s\n", detail_line);
    if (fclose(out) != 0) {
        perror("sim_report live violation fclose");
        return -1;
    }
    return 0;
}