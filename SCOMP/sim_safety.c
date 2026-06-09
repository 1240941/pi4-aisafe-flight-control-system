#include "sim_safety.h"
#include "sim_config.h"
#include "sim_shared.h"
#include "flight_physics.h"
#include <stdio.h>
#include <string.h>

// Contadores globais para o relatorio final de seguranca
static unsigned long g_loss_of_separation = 0;
static unsigned long g_predicted_conflict = 0;
static unsigned long g_suppressed = 0;

// Buffer estatico (tamanhos em sim_config.h) para detalhe antes do flush no fim
static char g_buffer_lines[SAFETY_MAX_DETAIL_LINES][SAFETY_DETAIL_LINE_CHARS];
static int g_buf_n = 0;

// Registos estruturados US109 (timestamp, posicoes, velocidades)
static SimSafetyEventRecord g_events[SAFETY_MAX_STORED_EVENTS];
static int g_event_n = 0;
static int g_events_suppressed = 0;

void sim_safety_reset(void) {
    g_loss_of_separation = 0;
    g_predicted_conflict = 0;
    g_suppressed = 0;
    g_buf_n = 0;
    g_event_n = 0;
    g_events_suppressed = 0;
}

void sim_safety_get_counts(unsigned long *loss_out, unsigned long *predicted_out, unsigned long *suppressed_out) {
    if (loss_out != NULL) {
        *loss_out = g_loss_of_separation;
    }
    if (predicted_out != NULL) {
        *predicted_out = g_predicted_conflict;
    }
    if (suppressed_out != NULL) {
        *suppressed_out = g_suppressed + (unsigned long)g_events_suppressed;
    }
}

int sim_safety_stored_event_count(void) {
    return g_event_n;
}

const SimSafetyEventRecord *sim_safety_stored_event(int index) {
    if (index < 0 || index >= g_event_n) {
        return NULL;
    }
    return &g_events[index];
}

// Velocidade aproximada (m/s): norte/leste por delta lat/lon; vertical por dh/dt
static void velocity_mps(const FlightSimulation *cur, const FlightSimulation *prev, double *vx, double *vy, double *vz) {
    double dt;
    double dlat;
    double dlon;
    double m_per_deg_lat;
    double m_per_deg_lon;

    *vx = 0.0;
    *vy = 0.0;
    *vz = cur->dh_dt_mps;
    if (prev == NULL) {
        return;
    }
    dt = cur->flight_time_s - prev->flight_time_s;
    if (dt < 1e-6) {
        return;
    }
    // ~111.32 km por grau de latitude
    m_per_deg_lat = 111320.0;
    // ~111320 * cos(40 graus) m por grau de longitude
    m_per_deg_lon = 85400.0;
    dlat = cur->position.latitude - prev->position.latitude;
    dlon = cur->position.longitude - prev->position.longitude;
    *vy = dlat * m_per_deg_lat / dt;
    *vx = dlon * m_per_deg_lon / dt;
}

static void record_structured_event(int kind, int flight_a, int flight_b, const FlightSimulation *self, const FlightSimulation *self_prev, const FlightSimulation *other, const FlightSimulation *other_prev, double horiz_m, double vert_m) {
    SimSafetyEventRecord *ev;

    if (g_event_n >= SAFETY_MAX_STORED_EVENTS) {
        g_events_suppressed++;
        return;
    }
    ev = &g_events[g_event_n];
    ev->kind = kind;
    ev->flight_a = flight_a;
    ev->flight_b = flight_b;
    ev->plan_a = self->plan_id;
    ev->plan_b = other->plan_id;
    ev->time_s = self->flight_time_s;
    ev->horiz_m = horiz_m;
    ev->vert_m = vert_m;
    ev->pos_a = self->position;
    ev->pos_b = other->position;
    velocity_mps(self, self_prev, &ev->vx_a, &ev->vy_a, &ev->vz_a);
    velocity_mps(other, other_prev, &ev->vx_b, &ev->vy_b, &ev->vz_b);
    g_event_n++;
}

// Total de eventos (reais + previstos); o pai compara com SAFETY_VIOLATION_TERMINATE_THRESHOLD (US102)
unsigned long sim_safety_total_events(void) {
    return g_loss_of_separation + g_predicted_conflict;
}

// Procura o registo do outro voo que tem o tempo simulado mais proximo do alvo
static int closest_index_by_time(const FlightSimulation *rows, int n, double target_t) {
    int best = 0;

    // Diferenca inicial a mao, sem usar fabs()
    double best_diff = rows[0].flight_time_s - target_t;
    if (best_diff < 0) {
        best_diff = -best_diff;
    }

    for (int k = 1; k < n; k++) {
        double d = rows[k].flight_time_s - target_t;
        if (d < 0) {
            d = -d;
        }
        if (d < best_diff) {
            best_diff = d;
            best = k;
        }
    }
    return best;
}

// Copia a mensagem para o buffer estatico; se estiver cheio, so incrementa g_suppressed
static void buffer_append_string(const char *msg) {
    if (g_buf_n < SAFETY_MAX_DETAIL_LINES) {
        strncpy(g_buffer_lines[g_buf_n], msg, SAFETY_DETAIL_LINE_CHARS - 1);
        g_buffer_lines[g_buf_n][SAFETY_DETAIL_LINE_CHARS - 1] = '\0';
        g_buf_n++;
    } else {
        g_suppressed++;
    }
}

// US102: alerta imediato em stderr (alem do buffer para o resumo US101 no fim)
static void log_now_stderr(const char *msg) {
    fprintf(stderr, "%s\n", msg);
}

static int safety_evaluate_step(int flight_idx, int rec_idx, const FlightSimulation *self_current, FlightSimulation **all_sims, const int *counts_read, int flight_count, int *peer_flight_idx, char *detail_out, size_t detail_out_len, int log_stderr) {
    int events = SIM_SAFETY_EV_NONE;
    int last_peer = -1;
    char tmp[SAFETY_DETAIL_LINE_CHARS];

    if (peer_flight_idx != NULL) {
        *peer_flight_idx = -1;
    }
    if (flight_idx < 0 || flight_idx >= flight_count || self_current == NULL
        || all_sims == NULL || counts_read == NULL) {
        return SIM_SAFETY_EV_NONE;
    }
    if (rec_idx < 0 || rec_idx >= counts_read[flight_idx]) {
        return SIM_SAFETY_EV_NONE;
    }

    const FlightSimulation *self = self_current;

    for (int j = 0; j < flight_count; j++) {
        const FlightSimulation *other_rows;
        int n_other;
        int kj;
        const FlightSimulation *other;
        double time_diff;
        double horiz_m;
        double vert_m;

        if (j == flight_idx) {
            continue;
        }
        n_other = counts_read[j];
        if (n_other <= 0 || all_sims[j] == NULL) {
            continue;
        }

        other_rows = all_sims[j];
        kj = closest_index_by_time(other_rows, n_other, self->flight_time_s);
        other = &other_rows[kj];

        time_diff = other->flight_time_s - self->flight_time_s;
        if (time_diff < 0) {
            time_diff = -time_diff;
        }
        if (time_diff > SAFETY_MAX_TIME_ALIGN_S) {
            continue;
        }

        horiz_m = haversine_m(self->position.latitude, self->position.longitude, other->position.latitude, other->position.longitude);
        vert_m = self->position.altitude - other->position.altitude;
        if (vert_m < 0) {
            vert_m = -vert_m;
        }

        if (horiz_m < SAFETY_HORIZONTAL_SEP_M && vert_m < SAFETY_VERTICAL_SEP_M) {
            const FlightSimulation *self_prev = NULL;
            const FlightSimulation *oth_prev = NULL;

            g_loss_of_separation++;
            snprintf(tmp, sizeof(tmp),
                     "Too-close-now: flight %d vs flight %d (plan ids %d, %d) at t=%.1fs (horiz=%.0fm, vert=%.0fm)",
                     flight_idx + 1, j + 1, self->plan_id, other->plan_id, self->flight_time_s, horiz_m, vert_m);
            if (log_stderr) {
                log_now_stderr(tmp);
                buffer_append_string(tmp);
            }
            if (detail_out != NULL && detail_out_len > 0) {
                strncpy(detail_out, tmp, detail_out_len - 1);
                detail_out[detail_out_len - 1] = '\0';
            }
            if (rec_idx > 0) {
                self_prev = &all_sims[flight_idx][rec_idx - 1];
            }
            if (kj > 0) {
                oth_prev = &other_rows[kj - 1];
            }
            record_structured_event(SIM_SAFETY_EV_LOS, flight_idx, j, self, self_prev, other, oth_prev, horiz_m, vert_m);
            events |= SIM_SAFETY_EV_LOS;
            last_peer = j;
        }

        if (rec_idx > 0 && kj > 0) {
            const FlightSimulation *self_prev = &all_sims[flight_idx][rec_idx - 1];
            const FlightSimulation *oth_prev = &other_rows[kj - 1];
            double dt_self = self->flight_time_s - self_prev->flight_time_s;
            double dt_oth = other->flight_time_s - oth_prev->flight_time_s;
            Coordinate pred_self;
            Coordinate pred_oth;
            double h2;
            double v2;

            if (dt_self < 1e-3 || dt_oth < 1e-3) {
                continue;
            }

            physics_coordinate_extrapolate(&self_prev->position, &self->position, SAFETY_PREDICT_HORIZON_S / dt_self, &pred_self);
            physics_coordinate_extrapolate(&oth_prev->position, &other->position, SAFETY_PREDICT_HORIZON_S / dt_oth, &pred_oth);
            h2 = haversine_m(pred_self.latitude, pred_self.longitude, pred_oth.latitude, pred_oth.longitude);
            v2 = pred_self.altitude - pred_oth.altitude;
            if (v2 < 0) {
                v2 = -v2;
            }

            if (h2 < SAFETY_HORIZONTAL_SEP_M && v2 < SAFETY_VERTICAL_SEP_M
                && !(horiz_m < SAFETY_HORIZONTAL_SEP_M && vert_m < SAFETY_VERTICAL_SEP_M)) {
                g_predicted_conflict++;
                snprintf(tmp, sizeof(tmp),
                         "Potential loss of separation within %.0fs: flight %d vs flight %d (plans %d, %d; predicted horiz=%.0fm vert=%.0fm)",
                         SAFETY_PREDICT_HORIZON_S, flight_idx + 1, j + 1, self->plan_id, other->plan_id, h2, v2);
                if (log_stderr) {
                    log_now_stderr(tmp);
                    buffer_append_string(tmp);
                }
                if (detail_out != NULL && detail_out_len > 0) {
                    strncpy(detail_out, tmp, detail_out_len - 1);
                    detail_out[detail_out_len - 1] = '\0';
                }
                record_structured_event(SIM_SAFETY_EV_PRED, flight_idx, j, self, self_prev, other, oth_prev, h2, v2);
                events |= SIM_SAFETY_EV_PRED;
                last_peer = j;
            }
        }
    }

    if (peer_flight_idx != NULL && last_peer >= 0) {
        *peer_flight_idx = last_peer;
    }
    return events;
}

// US107: posicao actual vem de shared->latest[] (thread de deteccao)
int sim_safety_check_shared_step(int flight_idx, int rec_idx, const SimSharedRegion *shared, FlightSimulation **all_sims, const int *counts_read, int flight_count, int *peer_flight_idx, char *detail_out, size_t detail_out_len) {
    if (shared == NULL || flight_idx < 0 || flight_idx >= shared->flight_count) {
        return SIM_SAFETY_EV_NONE;
    }
    return safety_evaluate_step(flight_idx, rec_idx, &shared->latest[flight_idx], all_sims, counts_read, flight_count, peer_flight_idx, detail_out, detail_out_len, 0);
}

// US107: chamado pela thread de relatorio apos pthread_cond_signal (indice fixo no handshake)
void sim_safety_log_event_realtime(FILE *out, int event_index, const char *detail_line) {
    const SimSafetyEventRecord *ev;

    if (out == NULL) {
        out = stderr;
    }
    if (detail_line != NULL && detail_line[0] != '\0') {
        fprintf(out, "[safety report] %s\n", detail_line);
    }
    ev = sim_safety_stored_event(event_index);
    if (ev != NULL) {
        fprintf(out, "[safety report] structured event flights %d vs %d at t=%.1fs (horiz=%.0fm vert=%.0fm)\n", ev->flight_a + 1, ev->flight_b + 1, ev->time_s, ev->horiz_m, ev->vert_m);
    }
}

// Chamada apos cada FlightSimulation lido no pai; compara com todos os outros voos ja lidos
int sim_safety_on_position_update(int flight_idx, int rec_idx, FlightSimulation **all_sims, const int *counts_read, int flight_count, int *peer_flight_idx) {
    return safety_evaluate_step(flight_idx, rec_idx, &all_sims[flight_idx][rec_idx], all_sims, counts_read, flight_count, peer_flight_idx, NULL, 0, 1);
}

int sim_safety_has_buffered(void) {
    if (g_buf_n > 0) {
        return 1;
    }
    return 0;
}

void sim_safety_flush_buffered(FILE *out) {
    if (out == NULL) {
        out = stderr;
    }
    for (int i = 0; i < g_buf_n; i++) {
        fprintf(out, "%s\n", g_buffer_lines[i]);
    }
    g_buf_n = 0;
}

void sim_safety_print_summary(FILE *out) {
    if (out == NULL) {
        out = stderr;
    }
    fprintf(out, "Safety tracking: too-close-now events=%lu, predicted conflicts=%lu", g_loss_of_separation, g_predicted_conflict);
    if (g_suppressed > 0) {
        fprintf(out, ", suppressed detail lines=%lu", g_suppressed);
    }
    fprintf(out, "\n");
}