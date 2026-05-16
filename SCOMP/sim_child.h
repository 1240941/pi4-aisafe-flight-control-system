#ifndef SIM_CHILD_H
#define SIM_CHILD_H

#include "flight_simulator.h"

// Processo-filho: simula um plano, obedece a ticks US103 e envia FlightSimulation ao pai
void sim_child_run(int flight_index, const FlightPlan *plan, int pipe_write_fd, int sync_read_fd, int all_pipes[MAX_FLIGHTS][2], int flight_count, int total_steps_per_segment);

#endif
