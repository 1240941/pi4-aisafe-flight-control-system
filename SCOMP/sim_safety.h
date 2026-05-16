#ifndef SIM_SAFETY_H
#define SIM_SAFETY_H

#include "flight_simulator.h"
#include <stdio.h>

// Tipos de evento devolvidos a sim_run (US102) para SIGUSR1 e limiar
#define SIM_SAFETY_EV_NONE 0
#define SIM_SAFETY_EV_LOS  1
#define SIM_SAFETY_EV_PRED 2

// Faz reset aos contadores e limpa o buffer estatico de alertas
void sim_safety_reset(void);

// Apos cada registo lido: counts_read[j] = quantos ja temos do voo j; *peer_flight_idx = outro voo no alerta
int sim_safety_on_position_update(int flight_idx, int rec_idx, FlightSimulation **all_sims,
                                  const int *counts_read, int flight_count, int *peer_flight_idx);

// Soma perdas reais + conflitos previstos (comparar com SAFETY_VIOLATION_TERMINATE_THRESHOLD)
unsigned long sim_safety_total_events(void);

int sim_safety_has_buffered(void);

// Imprime linhas em buffer (ex.: stderr) e esvazia o buffer
void sim_safety_flush_buffered(FILE *out);

// Contadores: perda de separacao vs conflito previsto
void sim_safety_print_summary(FILE *out);

#endif