#ifndef SIM_UI_H
#define SIM_UI_H

#include "flight_simulator.h"

void sim_ui_log_live_start(int flight_count, int step_max);

void sim_ui_log_live_step_begin(int step_index, int step_max);

void sim_ui_log_live_tick_sent(int flight_index, const FlightPlan *plan);

void sim_ui_log_live_flight_record(int flight_index, int step_index, const FlightPlan *plan, const FlightSimulation *rec);

void sim_ui_print_reports(int flight_count, int steps_per_segment, double step_dt_s, const FlightPlan *plans, FlightSimulation **simulation, const int *reg_esperados);

#endif