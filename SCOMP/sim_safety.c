#include "sim_safety.h"
#include "sim_config.h"
#include "flight_physics.h"
#include <stdio.h>
#include <stdlib.h>
#include <string.h>

// Limite maximo de linhas que guardamos no nosso buffer estatico
#define MAX_BUFFER_LINES 100
#define MAX_LINE_SIZE 256

// Contadores globais para o relatorio final de seguranca
static unsigned long g_loss_of_separation = 0;
static unsigned long g_predicted_conflict = 0;
static unsigned long g_suppressed = 0;

// Buffer estatico simples para guardar as mensagens antes de fazer o flush
static char g_buffer_lines[MAX_BUFFER_LINES][MAX_LINE_SIZE];
static int g_buf_n = 0;

// Inicializa ou limpa as variaveis globais de controlo
void sim_safety_reset(void) {
    g_loss_of_separation = 0;
    g_predicted_conflict = 0;
    g_suppressed = 0;
    g_buf_n = 0;
}

// Procura o registo do outro voo que tem o tempo simulado mais proximo do alvo
static int closest_index_by_time(const FlightSimulation *rows, int n, double target_t) {
    int best = 0;

    // Fazemos o calculo da diferenca inicial a mao sem usar fabs()
    double best_diff = rows[0].flight_time_s - target_t;
    if (best_diff < 0) {
        best_diff = -best_diff;
    }

    for (int k = 1; k < n; k++) {
        double d = rows[k].flight_time_s - target_t;
        if (d < 0) {
            d = -d; // Se for negativo, passa a positivo
        }

        if (d < best_diff) {
            best_diff = d;
            best = k;
        }
    }
    return best;
}

// Adiciona uma string formatada ao nosso buffer estatico de segurança
static void buffer_append_string(const char *msg) {
    if (g_buf_n < MAX_BUFFER_LINES) {
        // Copia o texto de forma segura garantindo o terminador nulo no fim
        strncpy(g_buffer_lines[g_buf_n], msg, MAX_LINE_SIZE - 1);
        g_buffer_lines[g_buf_n][MAX_LINE_SIZE - 1] = '\0';
        g_buf_n++;
    } else {
        // Se o buffer estatico estiver cheio, apenas contamos as linhas omitidas
        g_suppressed++;
    }
}

// Funcao principal chamada sempre que chega uma nova posicao vinda do pipe de um voo
void sim_safety_on_position_update(int flight_idx, int rec_idx, FlightSimulation **all_sims,
                                   const int *counts, int flight_count) {

    // Validacao basica dos ponteiros e indices recebidos
    if (flight_idx < 0 || flight_idx >= flight_count || all_sims == NULL || counts == NULL) return;
    if (rec_idx < 0 || rec_idx >= counts[flight_idx]) return;

    // Ponteiro para o aviao atual que acabou de atualizar a sua posicao
    const FlightSimulation *self = &all_sims[flight_idx][rec_idx];

    // Compara a nova posicao com todos os voos anteriores ja armazenados em memoria
    for (int j = 0; j < flight_idx; j++) {
        const FlightSimulation *other_rows = all_sims[j];
        int n_other = counts[j];

        if (n_other <= 0 || other_rows == NULL) continue;

        // Alinha os tempos simulados para conseguir comparar as posicoes no mesmo instante
        int kj = closest_index_by_time(other_rows, n_other, self->flight_time_s);
        const FlightSimulation *other = &other_rows[kj];

        // Calcula a diferenca de tempo absoluta entre as amostras a mao
        double time_diff = other->flight_time_s - self->flight_time_s;
        if (time_diff < 0) {
            time_diff = -time_diff;
        }

        // Se o desfasamento de tempo for muito grande, ignora este par de registos
        if (time_diff > SAFETY_MAX_TIME_ALIGN_S) {
            continue;
        }

        // Calcula a distancia real horizontal (Haversine) e vertical absoluta
        double horiz_m = haversine_m(self->position.latitude, self->position.longitude,
                                     other->position.latitude, other->position.longitude);

        double vert_m = self->position.altitude - other->position.altitude;
        if (vert_m < 0) {
            vert_m = -vert_m; // Garante o valor absoluto da distancia vertical
        }

        // CASO 1: Perda de Separacao Real (Quebra imediata dos limites configurados)
        if (horiz_m < SAFETY_HORIZONTAL_SEP_M && vert_m < SAFETY_VERTICAL_SEP_M) {
            g_loss_of_separation++;

            char tmp[MAX_LINE_SIZE];
            snprintf(tmp, sizeof(tmp),
                     "Loss of separation: flight %d vs flight %d (plan ids %d, %d) at t=%.1fs (horiz=%.0fm, vert=%.0fm)",
                     flight_idx + 1, j + 1, self->plan_id, other->plan_id, self->flight_time_s, horiz_m, vert_m);
            buffer_append_string(tmp);
        }

        // CASO 2: Conflito Previsto (Antecipacao por extrapolacao com base no historico do pipe)
        if (rec_idx > 0 && kj > 0) {
            const FlightSimulation *self_prev = &all_sims[flight_idx][rec_idx - 1];
            const FlightSimulation *oth_prev = &other_rows[kj - 1];

            double dt_self = self->flight_time_s - self_prev->flight_time_s;
            double dt_oth = other->flight_time_s - oth_prev->flight_time_s;

            // Protecao simples contra divisao por zero se o tempo nao tiver avancado no pipe
            if (dt_self < 1e-3 || dt_oth < 1e-3) continue;

            Coordinate pred_self;
            Coordinate pred_oth;

            // Extrapola a posicao futura usando a velocidade/trajetoria do passo anterior
            physics_coordinate_extrapolate(&self_prev->position, &self->position,
                                           SAFETY_PREDICT_HORIZON_S / dt_self, &pred_self);
            physics_coordinate_extrapolate(&oth_prev->position, &other->position,
                                           SAFETY_PREDICT_HORIZON_S / dt_oth, &pred_oth);

            double h2 = haversine_m(pred_self.latitude, pred_self.longitude,
                                    pred_oth.latitude, pred_oth.longitude);

            double v2 = pred_self.altitude - pred_oth.altitude;
            if (v2 < 0) {
                v2 = -v2; // Valor absoluto para a altitude futura prevista
            }

            // Se no futuro vai haver colisao, mas AGORA ainda estao separados, gera aviso
            if (h2 < SAFETY_HORIZONTAL_SEP_M && v2 < SAFETY_VERTICAL_SEP_M &&
                !(horiz_m < SAFETY_HORIZONTAL_SEP_M && vert_m < SAFETY_VERTICAL_SEP_M)) {

                g_predicted_conflict++;

                char tmp[MAX_LINE_SIZE];
                snprintf(tmp, sizeof(tmp),
                         "Potential loss of separation within %.0fs: flight %d vs flight %d (plans %d, %d; predicted horiz=%.0fm vert=%.0fm)",
                         SAFETY_PREDICT_HORIZON_S, flight_idx + 1, j + 1, self->plan_id, other->plan_id, h2, v2);
                buffer_append_string(tmp);
            }
        }
    }
}

// Retorna se o buffer estatico tem linhas guardadas prontas para imprimir
int sim_safety_has_buffered(void) {
    if (g_buf_n > 0) {
        return 1;
    }
    return 0;
}

// Imprime o conteudo do buffer estatico no canal especificado e esvazia o indice
void sim_safety_flush_buffered(FILE *out) {
    if (out == NULL) {
        out = stderr; // Por omissao, o TP direciona alertas de seguranca para o stderr
    }

    for (int i = 0; i < g_buf_n; i++) {
        fprintf(out, "%s\n", g_buffer_lines[i]);
    }
    g_buf_n = 0; // Reset ao contador para reutilizar o array estatico no proximo ciclo
}

// Imprime a linha de resumo com as estatisticas acumuladas dos voos
void sim_safety_print_summary(FILE *out) {
    if (out == NULL) {
        out = stderr;
    }

    fprintf(out, "Safety tracking: loss-of-separation events=%lu, predicted conflicts=%lu",
            g_loss_of_separation, g_predicted_conflict);

    if (g_suppressed > 0) {
        fprintf(out, ", suppressed detail lines=%lu", g_suppressed);
    }
    fprintf(out, "\n");
}