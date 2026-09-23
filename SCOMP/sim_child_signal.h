#ifndef SIM_CHILD_SIGNAL_H
#define SIM_CHILD_SIGNAL_H

// Gestao de sinais no processo-filho (US102)

// Instalar SIGUSR1 e SIGTERM (padrao TP4: handler minimo + sa_mask no SIGUSR1)
void sim_child_signals_install(int flight_index);

// Imprime aviso se o handler recebeu SIGUSR1 (chamar no ciclo da simulacao, nao dentro do handler)
void sim_child_signals_poll_notices(int flight_index);

// 1 se o pai pediu paragem com SIGTERM (limiar US102 ou shutdown do simulador)
int sim_child_should_terminate(void);

#endif
