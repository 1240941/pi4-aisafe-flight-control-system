#include "flight_simulator.h"

#include <stdio.h>
#include <stdlib.h>
#include <string.h>

// ponto de entrada: argumentos = caminhos para json de planos de voo
int main(int argc, char *argv[]) {
    FlightPlan plans[MAX_FLIGHTS];
    int flight_count = 0;
    int i;

    flight_count = argc - 1; // argc inclui o nome do programa
    if (flight_count <= 0) {
        fprintf(stderr, "Usage: %s <flight_plan.json> [...]\n", argv[0]);
        return 1;
    }
    if (flight_count > MAX_FLIGHTS) {
        fprintf(stderr, "Maximum %d flights.\n", MAX_FLIGHTS);
        return 1;
    }

    memset(plans, 0, sizeof(plans));

    for (i = 0; i < flight_count; i++) {
        if (load_flight_plan_json(argv[i + 1], &plans[i]) != 0) { // argv[0] e o executavel
            fprintf(stderr, "Failed to read JSON: %s\n", argv[i + 1]);
            return 1;
        }
    }

    return run_simulation(plans, flight_count, STEPS_PER_SEGMENT) == 0 ? 0 : 1;
}