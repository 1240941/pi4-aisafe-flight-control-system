#ifndef SIM_SAFETY_H
#define SIM_SAFETY_H

#include "flight_simulator.h"
#include "sim_shared.h"

#include <stddef.h>
#include <stdio.h>

// Tipos de evento devolvidos a sim_run (US102) para SIGUSR1 e limiar
#define SIM_SAFETY_EV_NONE 0
#define SIM_SAFETY_EV_LOS  1
#define SIM_SAFETY_EV_PRED 2

// Evento estruturado para o relatorio final US109
typedef struct {
    int kind;
    int flight_a;
    int flight_b;
    int plan_a;
    int plan_b;
    double time_s;
    double horiz_m;
    double vert_m;
    Coordinate pos_a;
    Coordinate pos_b;
    double vx_a;
    double vy_a;
    double vz_a;
    double vx_b;
    double vy_b;
    double vz_b;
} SimSafetyEventRecord;

// Faz reset aos contadores e limpa o buffer estatico de alertas
void sim_safety_reset(void);

// Apos cada registo lido: counts_read[j] = quantos ja temos do voo j; *peer_flight_idx = outro voo no alerta
int sim_safety_on_position_update(int flight_idx, int rec_idx, FlightSimulation **all_sims, const int *counts_read, int flight_count, int *peer_flight_idx);

// US107: le shared->latest[] no passo actual; sem stderr (a thread de relatorio regista)
int sim_safety_check_shared_step(int flight_idx, int rec_idx, const SimSharedRegion *shared, FlightSimulation **all_sims, const int *counts_read, int flight_count, int *peer_flight_idx, char *detail_out, size_t detail_out_len);

// Soma perdas reais + conflitos previstos (comparar com SAFETY_VIOLATION_TERMINATE_THRESHOLD)
unsigned long sim_safety_total_events(void);

void sim_safety_get_counts(unsigned long *loss_out, unsigned long *predicted_out, unsigned long *suppressed_out);

int sim_safety_stored_event_count(void);

const SimSafetyEventRecord *sim_safety_stored_event(int index);

int sim_safety_has_buffered(void);

// Imprime linhas em buffer (ex.: stderr) e esvazia o buffer
void sim_safety_flush_buffered(FILE *out);

// Contadores: perda de separacao vs conflito previsto
void sim_safety_print_summary(FILE *out);

// US107: thread de relatorio imprime evento estruturado por indice (stderr, tempo real)
void sim_safety_log_event_realtime(FILE *out, int event_index, const char *detail_line);

#endif
