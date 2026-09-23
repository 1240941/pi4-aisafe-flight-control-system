#ifndef SIM_CHILD_H
#define SIM_CHILD_H

#include "flight_simulator.h"
#include "sim_shared.h"

// filho: simula um plano, sincroniza via semaforos na memoria partilhada  ( basicamente substitui os pipes pelo ponteiro para a shm )
void sim_child_run(int flight_index, const FlightPlan *plan, SimSharedRegion *shared, int total_steps_per_segment);

#endif
