#include "sim_ui.h"
#include "sim_config.h"

#include <stdio.h>

static void sim_ui_live_stderr_setup(void) {
    static int done = 0;

    if (!done) {
        (void)setvbuf(stderr, NULL, _IONBF, 0);
        done = 1;
    }
}

static void sim_ui_live_pause(void) {
    volatile unsigned long i;
    unsigned long n;

    n = (unsigned long)SIM_LIVE_SPIN_ITERATIONS;
    for (i = 0; i < n; i++) {
    }
}

void sim_ui_log_live_start(int flight_count, int step_max) {
    sim_ui_live_stderr_setup();
    fprintf(stderr, "[live] synchronized run (%d flight(s), up to %d time step(s))\n", flight_count, step_max);
    sim_ui_live_pause();
}

void sim_ui_log_live_step_begin(int step_index, int step_max) {
    sim_ui_live_stderr_setup();
    fprintf(stderr, "[live] --- time step %d/%d ---\n", step_index + 1, step_max);
    sim_ui_live_pause();
}

void sim_ui_log_live_tick_sent(int flight_index, const FlightPlan *plan) {
    sim_ui_live_stderr_setup();
    if (plan != NULL) {
        fprintf(stderr, "  [tick] flight %d (plan %d route %s) released\n", flight_index + 1, plan->id, plan->route);
    } else {
        fprintf(stderr, "  [tick] flight %d released\n", flight_index + 1);
    }
    sim_ui_live_pause();
}

void sim_ui_log_live_flight_record(int flight_index, int step_index, const FlightPlan *plan, const FlightSimulation *rec) {
    sim_ui_live_stderr_setup();
    if (rec == NULL) {
        return;
    }
    if (plan != NULL) {
        fprintf(stderr,
                "  [data] flight %d plan %d route %s step %d t=%.1fs %s lat=%.4f lon=%.4f alt=%.0fm\n", flight_index + 1, plan->id, plan->route, step_index + 1, rec->flight_time_s, rec->phase, rec->position.latitude, rec->position.longitude, rec->position.altitude);
    } else {
        fprintf(stderr, "  [data] flight %d step %d t=%.1fs %s\n", flight_index + 1, step_index + 1, rec->flight_time_s, rec->phase);
    }
    sim_ui_live_pause();
}

// impressao simples para stdout, nada de logica de simulacao aqui
void sim_ui_print_reports(int flight_count, int steps_per_segment, double step_dt_s, const FlightPlan *plans, FlightSimulation **simulation, const int *reg_esperados) {
    int i;
    int k;

    printf("\n=== Simulation report ===\n");
    (void)step_dt_s;
    printf("Flights: %d   steps/segment: %d   step time: path_m / TAS (fallback %.1f s)\n\n", flight_count, steps_per_segment, step_dt_s);

    for (i = 0; i < flight_count; i++) {
        const FlightSimulation *rows = simulation[i];
        const int n = reg_esperados[i];
        const FlightPlan *p = &plans[i];
        const int fuel_planned = (p->leg_count > 0) ? p->legs[0].fuel_quantity_kg : 0;

        printf("--- Flight %d / %d ---\n", i + 1, flight_count);
        printf("  plan id %d  type %s  route %s  depart %s  records %d\n", p->id, p->type, p->route, p->departure_time, n);
        if (p->leg_count > 0) {
            const FlightLeg *lg = &p->legs[0];
            printf("  first leg %s -> %s   fuel on plan %d kg\n", lg->departure, lg->arrival, lg->fuel_quantity_kg);
        }

        if (n <= 0) {
            putchar('\n');
            continue;
        }

        printf("  time_s  L S st  phase      lat        lon        alt_m  fuel_kg  dist_km  TAS_kt\n");
        for (k = 0; k < n; k++) {
            const FlightSimulation *r = &rows[k];
            printf("  %6.1f  %d %d %2d  %-8s  %9.4f  %9.4f  %6.0f  %7.1f  %6.2f  %5.0f\n",
                   r->flight_time_s,
                   r->leg_index,
                   r->segment_index,
                   r->step,
                   r->phase,
                   r->position.latitude,
                   r->position.longitude,
                   r->position.altitude,
                   r->remaining_fuel_kg,
                   r->cumulative_distance_m / 1000.0,
                   r->tas_knots);
        }

        {
            const FlightSimulation *last = &rows[n - 1];
            double fuel_used = (double)fuel_planned - last->remaining_fuel_kg;
            if (fuel_used < 0.0) {
                fuel_used = 0.0;
            }
            printf("  summary: time %.1f s (%.1f min)  dist ~%.2f km  fuel left ~%.1f kg  used ~%.1f kg  last TAS %.0f kt\n",
                   last->flight_time_s,
                   last->flight_time_s / 60.0,
                   last->cumulative_distance_m / 1000.0,
                   last->remaining_fuel_kg,
                   fuel_used,
                   last->tas_knots);
            if (p->leg_count > 0) {
                printf("  route: %s\n", p->route);
            }
        }
        putchar('\n');
    }

    puts("=== end of report ===\n");
}
