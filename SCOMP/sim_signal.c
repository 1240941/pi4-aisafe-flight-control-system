#include "sim_signal.h"

#include <signal.h>
#include <unistd.h>

volatile sig_atomic_t sim_stop_requested;

void sim_stop_reset(void) {
    sim_stop_requested = 0;
}

/* Ctrl+C: só assinala; o pai trata do resto */
void sim_handle_sigint(int sig) {
    (void)sig;
    sim_stop_requested = 1;
}

void sim_terminate_children(const pid_t *pids, int flight_count) {
    int i;
    for (i = 0; i < flight_count; i++) {
        if (pids[i] > 0) {
            /* SIGTERM primeiro: deixa o filho fechar pipes com calma (idealmente) */
            (void)kill(pids[i], SIGTERM);
        }
    }
}
