#include "flight_simulator.h"

#include <signal.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <sys/types.h>
#include <sys/wait.h>
#include <unistd.h>

int run_simulation(const FlightPlan *plan, int total_steps_per_segment) {
    return 0;
}

int main(int argc, char *argv[]) {
    FlightPlan plan;
    const char *json_path = "flight_plan.json"; // caminho default para ler o .json

    // caso quiser colocar o ficheiro pelo terminal
    if (argc > 1) {
        json_path = argv[1];
    }

    if (load_flight_plan_json(json_path, &plan) != 0) {
        return 1;
    }
    return run_simulation(&plan, STEPS_PER_SEGMENT);
}



