#ifndef SIM_SAFETY_H
#define SIM_SAFETY_H

#include "flight_simulator.h"
#include <stdio.h>

/* Comparacao multi-voo: distancias em metros (limiares em sim_config.h).
 * Detalhe fica em buffer durante a leitura dos pipes; impressao em stderr
 * antes do relatorio em stdout (sim_run). */

void sim_safety_reset(void);

// Apos cada FlightSimulation lido: compara com voos 0..flight_idx-1 ja em memoria.
void sim_safety_on_position_update(int flight_idx, int rec_idx, FlightSimulation **all_sims,
                                   const int *counts, int flight_count);

int sim_safety_has_buffered(void);

// Imprime linhas em buffer (ex.: stderr) e esvazia o buffer.
void sim_safety_flush_buffered(FILE *out);

// Contadores: perda de separacao vs conflito previsto (extrapolacao).
void sim_safety_print_summary(FILE *out);

#endif