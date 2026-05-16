#include "sim_child_signal.h"

#include <signal.h>
#include <stdio.h>
#include <string.h>
#include <unistd.h>

// Flags vistas no handler e no ciclo principal do filho
static volatile sig_atomic_t g_terminate;
static volatile sig_atomic_t g_violation_pending;
static volatile sig_atomic_t g_flight_index;

// Handler POSIX: so assinala (async-signal-safe); o texto imprime-se em poll_notices
static void child_handle_sigusr1(int signo, siginfo_t *info, void *ucontext) {
    (void)signo;
    (void)info;
    (void)ucontext;
    g_violation_pending = 1;
}

// Flag para parar o ciclo principal e fazer cleanup
static void child_handle_sigterm(int signo) {
    (void)signo;
    g_terminate = 1;
}

void sim_child_signals_install(int flight_index) {
    struct sigaction act;

    g_terminate = 0;
    g_violation_pending = 0;
    g_flight_index = (sig_atomic_t)flight_index;

    memset(&act, 0, sizeof(act));
    sigfillset(&act.sa_mask); // bloquear outros sinais durante o handler
    act.sa_sigaction = child_handle_sigusr1;
    act.sa_flags = SA_SIGINFO | SA_RESTART;
    if (sigaction(SIGUSR1, &act, NULL) == -1) {
        perror("sigaction SIGUSR1");
    }

    memset(&act, 0, sizeof(act));
    sigemptyset(&act.sa_mask);
    act.sa_handler = child_handle_sigterm;
    act.sa_flags = SA_RESTART;
    if (sigaction(SIGTERM, &act, NULL) == -1) {
        perror("sigaction SIGTERM");
    }
}

void sim_child_signals_poll_notices(int flight_index) {
    if (!g_violation_pending) {
        return;
    }
    g_violation_pending = 0; // consumir o aviso antes de imprimir
    fprintf(stderr,
            "[flight %d] Safety violation notified by controller (SIGUSR1).\n",
            flight_index + 1);
    fflush(stderr);
}

int sim_child_should_terminate(void) { return (int)g_terminate; }
