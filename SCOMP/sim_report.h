#ifndef SIM_REPORT_H
#define SIM_REPORT_H

#include "flight_simulator.h"

// Estado de execucao de cada voo (apos waitpid e contagem de registos)
typedef enum {
    SIM_EXEC_UNKNOWN = 0,
    SIM_EXEC_COMPLETED_OK,
    SIM_EXEC_INCOMPLETE,
    SIM_EXEC_EXIT_ERROR,
    SIM_EXEC_SIGNALED,
    SIM_EXEC_WAIT_FAILED
} SimFlightExecStatus;

// US109: importar os dados no fim da simulacao e gravar relatorio completo no ficheiro
int sim_report_write_file(const char *path, int flight_count, int steps_per_segment, double step_dt_s, const FlightPlan *plans, FlightSimulation **simulation, const int *reg_esperados, const int *records_read, const SimFlightExecStatus *exec_status, int simulation_run_ok, int threshold_terminated);

// US107: thread de relatorio acrescenta linha de violacao ao ficheiro em tempo real
int sim_report_append_live_violation(const char *path, const char *detail_line);

#endif