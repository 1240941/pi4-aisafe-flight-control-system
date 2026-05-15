#ifndef SIM_SIGNAL_H
#define SIM_SIGNAL_H

#include <signal.h>
#include <sys/types.h>

int sim_setup_signals(void);
void sim_handle_sigint(int signo);
void sim_stop_reset(void);
int sim_should_stop(void);
void sim_terminate_children(const pid_t *pids, int flight_count);

#endif
