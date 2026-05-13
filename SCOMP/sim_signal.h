#ifndef SIM_SIGNAL_H
#define SIM_SIGNAL_H

#include <signal.h>
#include <sys/types.h>

void sim_handle_sigint(int sig);
void sim_terminate_children(const pid_t *pids, int flight_count);
void sim_stop_reset(void);

/* Leitura do pedido de paragem (SIGINT). O flag real fica privado em sim_signal.c. */
int sim_should_stop(void);

#endif
