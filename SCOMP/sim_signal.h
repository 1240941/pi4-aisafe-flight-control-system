#ifndef SIM_SIGNAL_H
#define SIM_SIGNAL_H

#include <signal.h>
#include <sys/types.h>

/* Partilhado com sim_pipe (read) e o handler de SIGINT */
extern volatile sig_atomic_t sim_stop_requested;

void sim_handle_sigint(int sig);
void sim_terminate_children(const pid_t *pids, int flight_count);
void sim_stop_reset(void);

#endif
