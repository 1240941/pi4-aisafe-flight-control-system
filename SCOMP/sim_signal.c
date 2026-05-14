#include "sim_signal.h"

#include <signal.h>
#include <stdio.h>
#include <string.h>
#include <unistd.h>

// flag especie de semaforo, mas sem usar semaforo porque nao podemos!
static volatile sig_atomic_t g_interrupted;

static void sim_handle_sigint(int signo) { // funcao chamada com o SIGINT ou SIGTERM
    (void)signo; // descartar o signo dado que so nos interessa o g_interrupted passar para 1 (pedir para parar)
    g_interrupted = 1;
}

void sim_stop_reset(void) { // para resetar a flag
    g_interrupted = 0;
}

int sim_should_stop(void) { // verificar o estado da flag
    return (int)g_interrupted;
}

int sim_setup_signals(void) {
    struct sigaction act;

    memset(&act, 0, sizeof(struct sigaction));
    act.sa_handler = sim_handle_sigint; // definir a funcao para quando receber um sinal
    sigemptyset(&act.sa_mask); // nao bloquear outros sinais
    act.sa_flags = SA_RESTART;  

    if (sigaction(SIGINT, &act, NULL) == -1) {  // terminar manualmente no terminal (ctrl c)
        perror("sigaction(SIGINT)");
        return -1;
    }
    if (sigaction(SIGTERM, &act, NULL) == -1) { // terminar o programa atravas de outro processo (tipo kill pid)
        perror("sigaction(SIGTERM)");
        return -1;
    }
    return 0;
}

void sim_terminate_children(const pid_t *pids, int flight_count) {
    int i;

    for (i = 0; i < flight_count; i++) {
        if (pids[i] > 0) {
            (void)kill(pids[i], SIGTERM); // usamos o cast para void para descartar o return, e evitar outro if
        }
    }
    
}
