#ifndef SIM_SAFETY_H
#define SIM_SAFETY_H

#include "flight_simulator.h"
#include <stdio.h>

// Faz reset aos contadores e limpa o buffer estatico de alertas
void sim_safety_reset(void);

// Processa a nova posicao recebida do pipe e compara com os outros voos
void sim_safety_on_position_update(int flight_idx, int rec_idx, FlightSimulation **all_sims,
                                   const int *counts, int flight_count);

// Indica se o buffer estatico tem alguma mensagem guardada (retorna 1 se sim, 0 se nao)
int sim_safety_has_buffered(void);

// Imprime todas as mensagens acumuladas no buffer (por omissao descarrega no stderr)
void sim_safety_flush_buffered(FILE *out);

// Mostra no ecra o resumo estatistico final (alertas reais vs previsoes de conflito)
void sim_safety_print_summary(FILE *out);

#endif