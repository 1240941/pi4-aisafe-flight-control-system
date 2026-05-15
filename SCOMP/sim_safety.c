#include "sim_safety.h"
#include "sim_config.h"
#include "flight_physics.h" /* haversine_m, physics_coordinate_extrapolate */

#include <math.h>
#include <stdarg.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>

// contadores globais (eventos, nao linhas de detalhe)
static unsigned long g_loss_of_separation;
static unsigned long g_predicted_conflict;
static unsigned long g_suppressed; // detalhe descartado por SAFETY_MAX_DETAIL_LINES
static unsigned g_los_detail_printed;
static unsigned g_pred_detail_printed;

// linhas de detalhe em buffer ate sim_safety_flush_buffered (stderr antes do relatorio)
static char **g_buf_lines;
static size_t g_buf_n;
static size_t g_buf_cap;

static void buffer_free_all(void) {
    size_t i;
    for (i = 0; i < g_buf_n; i++) {
        free(g_buf_lines[i]);
    }
    free(g_buf_lines);
    g_buf_lines = NULL;
    g_buf_n = 0;
    g_buf_cap = 0;
}

static int buffer_append_fmt(const char *fmt, ...) {
    char tmp[512];
    va_list ap;
    char *line;
    int n;

    va_start(ap, fmt);
    n = vsnprintf(tmp, sizeof tmp, fmt, ap);
    va_end(ap);
    if (n < 0 || (size_t)n >= sizeof tmp) {
        return -1; // formatacao invalida ou linha demasiado longa
    }
    if (g_buf_n >= g_buf_cap) {
        const size_t ncap = g_buf_cap ? g_buf_cap * 2u : 64u;
        char **p = (char **)realloc(g_buf_lines, ncap * sizeof *p);
        if (p == NULL) {
            return -1;
        }
        g_buf_lines = p;
        g_buf_cap = ncap;
    }
    line = (char *)malloc((size_t)n + 1u);
    if (line == NULL) {
        return -1;
    }
    memcpy(line, tmp, (size_t)n + 1u);
    g_buf_lines[g_buf_n++] = line; // impressao adiada para flush
    return 0;
}

// Indice do registo do outro voo com flight_time_s mais proximo (s).
static int closest_index_by_time(const FlightSimulation *rows, int n, double target_t) {
    int k;
    int best = 0;
    double best_diff = fabs(rows[0].flight_time_s - target_t);

    if (n <= 0) {
        return 0;
    }
    for (k = 1; k < n; k++) {
        const double d = fabs(rows[k].flight_time_s - target_t);
        if (d < best_diff) {
            best_diff = d;
            best = k;
        }
    }
    return best;
}

void sim_safety_reset(void) {
    buffer_free_all();
    g_loss_of_separation = 0;
    g_predicted_conflict = 0;
    g_suppressed = 0;
    g_los_detail_printed = 0;
    g_pred_detail_printed = 0;
}

void sim_safety_on_position_update(int flight_idx, int rec_idx, FlightSimulation **all_sims,
                                   const int *counts, int flight_count) {
    const FlightSimulation *self;
    int j;

    if (flight_idx < 0 || flight_idx >= flight_count || all_sims == NULL || counts == NULL) {
        return;
    }
    if (rec_idx < 0 || rec_idx >= counts[flight_idx]) {
        return;
    }
    self = &all_sims[flight_idx][rec_idx]; // posicao acabada de ler do pipe

    // so comparar com voos cujo pipe ja foi lido por completo (indices 0 .. flight_idx-1)
    for (j = 0; j < flight_idx; j++) {
        const FlightSimulation *other_rows = all_sims[j];
        const int n_other = counts[j];
        int kj;
        double horiz_m;
        double vert_m;
        const FlightSimulation *other;

        if (n_other <= 0 || other_rows == NULL) {
            continue;
        }
        // alinhar no tempo simulado com o registo mais proximo do outro voo
        kj = closest_index_by_time(other_rows, n_other, self->flight_time_s);
        other = &other_rows[kj];
        // amostras concurrentes: |delta t| <= SAFETY_MAX_TIME_ALIGN_S
        if (fabs(other->flight_time_s - self->flight_time_s) > SAFETY_MAX_TIME_ALIGN_S) {
            continue; // instantes demasiado desfasados, ignorar par
        }

        horiz_m = haversine_m(self->position.latitude, self->position.longitude,
                              other->position.latitude, other->position.longitude);
        vert_m = fabs(self->position.altitude - other->position.altitude); // |delta alt| em m

        // perda de separacao: horiz < SAFETY_HORIZONTAL_SEP_M e vert < SAFETY_VERTICAL_SEP_M
        if (horiz_m < SAFETY_HORIZONTAL_SEP_M && vert_m < SAFETY_VERTICAL_SEP_M) {
            if (g_los_detail_printed < SAFETY_MAX_DETAIL_LINES) {
                (void)buffer_append_fmt(
                        "Loss of separation: flight %d vs flight %d (plan ids %d, %d) at t=%.1fs "
                        "(horiz=%.0fm < %.0fm, vert=%.0fm < %.0fm)",
                        flight_idx + 1, j + 1, self->plan_id, other->plan_id, self->flight_time_s,
                        horiz_m, SAFETY_HORIZONTAL_SEP_M, vert_m, SAFETY_VERTICAL_SEP_M);
                g_los_detail_printed++;
            } else {
                g_suppressed++; // contador sobe, mensagem nao entra no buffer
            }
            g_loss_of_separation++; // conta todos os eventos, com ou sem linha de detalhe
        }

        // conflito previsto: extrapolacao SAFETY_PREDICT_HORIZON_S a frente, sem violacao atual
        if (rec_idx > 0 && kj > 0) {
            const FlightSimulation *self_prev = &all_sims[flight_idx][rec_idx - 1];
            const FlightSimulation *oth_prev = &other_rows[kj - 1];
            const double dt_self = self->flight_time_s - self_prev->flight_time_s;
            const double dt_oth = other->flight_time_s - oth_prev->flight_time_s;
            Coordinate pred_self;
            Coordinate pred_oth;
            double h2;
            double v2;

            if (dt_self < 1e-3 || dt_oth < 1e-3) {
                continue; // intervalo demasiado curto para extrapolar
            }
            physics_coordinate_extrapolate(&self_prev->position, &self->position,
                                           SAFETY_PREDICT_HORIZON_S / dt_self, &pred_self);
            physics_coordinate_extrapolate(&oth_prev->position, &other->position,
                                           SAFETY_PREDICT_HORIZON_S / dt_oth, &pred_oth);
            h2 = haversine_m(pred_self.latitude, pred_self.longitude, pred_oth.latitude,
                             pred_oth.longitude);
            v2 = fabs(pred_self.altitude - pred_oth.altitude);
            // violacao prevista mas posicoes atuais ainda separadas
            if (h2 < SAFETY_HORIZONTAL_SEP_M && v2 < SAFETY_VERTICAL_SEP_M
                && !(horiz_m < SAFETY_HORIZONTAL_SEP_M && vert_m < SAFETY_VERTICAL_SEP_M)) {
                if (g_pred_detail_printed < SAFETY_MAX_DETAIL_LINES) {
                    (void)buffer_append_fmt(
                            "Potential loss of separation within %.0fs: flight %d vs flight %d "
                            "(plans %d, %d; predicted horiz=%.0fm vert=%.0fm)",
                            SAFETY_PREDICT_HORIZON_S, flight_idx + 1, j + 1, self->plan_id,
                            other->plan_id, h2, v2);
                    g_pred_detail_printed++;
                } else {
                    g_suppressed++;
                }
                g_predicted_conflict++;
            }
        }
    }
}

int sim_safety_has_buffered(void) { return g_buf_n > 0 ? 1 : 0; }

void sim_safety_flush_buffered(FILE *out) {
    size_t i;

    if (out == NULL) {
        out = stderr; // destino por omissao
    }
    for (i = 0; i < g_buf_n; i++) {
        fputs(g_buf_lines[i], out);
        fputc('\n', out);
        free(g_buf_lines[i]);
    }
    free(g_buf_lines);
    g_buf_lines = NULL;
    g_buf_n = 0;
    g_buf_cap = 0; // buffer vazio apos flush
}

void sim_safety_print_summary(FILE *out) {
    if (out == NULL) {
        out = stderr;
    }
    fprintf(out,
            "Safety tracking: loss-of-separation events=%lu, predicted conflicts=%lu",
            g_loss_of_separation, g_predicted_conflict);
    if (g_suppressed > 0) {
        fprintf(out, ", suppressed detail lines=%lu", g_suppressed);
    }
    fprintf(out, "\n");
}