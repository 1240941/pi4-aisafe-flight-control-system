#ifndef SIM_UI_H
#define SIM_UI_H

#include "flight_simulator.h"

void sim_ui_print_reports(int flight_count, int steps_per_segment, double step_dt_s,
                          const FlightPlan *plans, FlightSimulation **simulation,
                          const int *reg_esperados);

#endif