#include "sim_ui.h"

#include <stdio.h>

// impressao simples para stdout, nada de logica de simulacao aqui
void sim_ui_print_reports(int flight_count, int steps_per_segment, double step_dt_s,
                          const FlightPlan *plans, FlightSimulation **simulation,
                          const int *reg_esperados) {
    int i;
    int k;

    printf("\n=== Simulation report ===\n");
    (void)step_dt_s;
    printf("Flights: %d   steps/segment: %d   step time: path_m / TAS (fallback %.1f s)\n\n", flight_count, steps_per_segment, step_dt_s);

    for (i = 0; i < flight_count; i++) {
        const FlightSimulation *rows = simulation[i];
        const int n = reg_esperados[i]; // quantos registos ja vieram do pipe para este plano
        const FlightPlan *p = &plans[i];
        const int fuel_planned = (p->leg_count > 0) ? p->legs[0].fuel_quantity_kg : 0;

        printf("--- Flight %d / %d ---\n", i + 1, flight_count);
        printf("  plan id %d  type %s  route %s  depart %s  records %d\n",
               p->id, p->type, p->route, p->departure_time, n);
        if (p->leg_count > 0) {
            const FlightLeg *lg = &p->legs[0];
            printf("  first leg %s -> %s   fuel on plan %d kg\n", lg->departure, lg->arrival, lg->fuel_quantity_kg);
        }

        if (n <= 0) {
            putchar('\n');
            continue; // nada para listar, passar ao proximo voo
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
                fuel_used = 0.0; // evitar negativo se o modelo andar estranho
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
