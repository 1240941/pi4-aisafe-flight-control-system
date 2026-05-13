#include "sim_signal.h"

#include <signal.h>
#include <unistd.h>

/* Unico sitio onde isto existe: handler só faz atribuicao a sig_atomic_t */
static volatile sig_atomic_t g_interrupted;

void sim_stop_reset(void) {
    g_interrupted = 0;
}

/* Ctrl+C: só assinala; o pai trata do resto */
void sim_handle_sigint(int sig __attribute__((unused))) {
    g_interrupted = 1;
}

int sim_should_stop(void) {
    return (int)g_interrupted;
}

void sim_terminate_children(const pid_t *pids, int flight_count) {
    int i;
    for (i = 0; i < flight_count; i++) {
        if (pids[i] > 0) {
            /* SIGTERM primeiro: deixa o filho fechar pipes com calma (idealmente) */
            kill(pids[i], SIGTERM);
        }
    }
}
