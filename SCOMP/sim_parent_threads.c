#include "sim_parent_threads.h"

#include "sim_environment.h"
#include "sim_config.h"
#include "sim_report.h"
#include "sim_safety.h"
#include "sim_signal.h"
#include "sim_ui.h"

#include <errno.h>
#include <signal.h>
#include <stdio.h>
#include <string.h>
#include <unistd.h>

static void parent_notify_sigusr1(int flight_a, int flight_b, const pid_t *pids, int flight_count) {
    if (pids == NULL || flight_count <= 0) {
        return;
    }
    if (flight_a >= 0 && flight_a < flight_count && pids[flight_a] > 0) {
        (void)kill(pids[flight_a], SIGUSR1);
    }
    if (flight_b >= 0 && flight_b < flight_count && pids[flight_b] > 0) {
        (void)kill(pids[flight_b], SIGUSR1);
    }
}

static void parent_force_stop_children(ParentSimCtrl *ctrl) {
    SimSharedEnv *env;
    SimSharedRegion *shared;
    int i;

    if (ctrl == NULL || ctrl->env == NULL || ctrl->env->region == NULL) {
        return;
    }
    env = ctrl->env;
    shared = env->region;
    shared->stop = 1;

    for (i = 0; i < ctrl->flight_count; i++) {
        if (env->tick_sem[i] != NULL) {
            (void)sim_shared_sem_post(env->tick_sem[i]);
        }
    }

    for (i = 0; i < ctrl->flight_count; i++) {
        if (ctrl->pids[i] <= 0) {
            continue;
        }
        (void)kill(ctrl->pids[i], SIGTERM);
    }
    for (i = 0; i < ctrl->flight_count; i++) {
        if (ctrl->pids[i] <= 0) {
            continue;
        }
        (void)kill(ctrl->pids[i], SIGKILL);
    }
}

int parent_sim_ctrl_init(ParentSimCtrl *ctrl) {
    if (ctrl == NULL) {
        return -1;
    }
    memset(ctrl, 0, sizeof(*ctrl));
    if (pthread_mutex_init(&ctrl->lock, NULL) != 0) {
        return -1;
    }
    if (pthread_cond_init(&ctrl->step_ready, NULL) != 0) {
        (void)pthread_mutex_destroy(&ctrl->lock);
        return -1;
    }
    if (pthread_cond_init(&ctrl->safety_done, NULL) != 0) {
        (void)pthread_cond_destroy(&ctrl->step_ready);
        (void)pthread_mutex_destroy(&ctrl->lock);
        return -1;
    }
    if (pthread_cond_init(&ctrl->violation, NULL) != 0) {
        (void)pthread_cond_destroy(&ctrl->safety_done);
        (void)pthread_cond_destroy(&ctrl->step_ready);
        (void)pthread_mutex_destroy(&ctrl->lock);
        return -1;
    }
    if (pthread_cond_init(&ctrl->violation_done, NULL) != 0) {
        (void)pthread_cond_destroy(&ctrl->violation);
        (void)pthread_cond_destroy(&ctrl->safety_done);
        (void)pthread_cond_destroy(&ctrl->step_ready);
        (void)pthread_mutex_destroy(&ctrl->lock);
        return -1;
    }
    if (pthread_cond_init(&ctrl->sim_finished, NULL) != 0) {
        (void)pthread_cond_destroy(&ctrl->violation_done);
        (void)pthread_cond_destroy(&ctrl->violation);
        (void)pthread_cond_destroy(&ctrl->safety_done);
        (void)pthread_cond_destroy(&ctrl->step_ready);
        (void)pthread_mutex_destroy(&ctrl->lock);
        return -1;
    }
    if (pthread_cond_init(&ctrl->env_step, NULL) != 0) {
        (void)pthread_cond_destroy(&ctrl->sim_finished);
        (void)pthread_cond_destroy(&ctrl->violation_done);
        (void)pthread_cond_destroy(&ctrl->violation);
        (void)pthread_cond_destroy(&ctrl->safety_done);
        (void)pthread_cond_destroy(&ctrl->step_ready);
        (void)pthread_mutex_destroy(&ctrl->lock);
        return -1;
    }
    if (pthread_cond_init(&ctrl->env_done, NULL) != 0) {
        (void)pthread_cond_destroy(&ctrl->env_step);
        (void)pthread_cond_destroy(&ctrl->sim_finished);
        (void)pthread_cond_destroy(&ctrl->violation_done);
        (void)pthread_cond_destroy(&ctrl->violation);
        (void)pthread_cond_destroy(&ctrl->safety_done);
        (void)pthread_cond_destroy(&ctrl->step_ready);
        (void)pthread_mutex_destroy(&ctrl->lock);
        return -1;
    }
    return 0;
}

void parent_sim_ctrl_destroy(ParentSimCtrl *ctrl) {
    if (ctrl == NULL) {
        return;
    }
    (void)pthread_cond_destroy(&ctrl->env_done);
    (void)pthread_cond_destroy(&ctrl->env_step);
    (void)pthread_cond_destroy(&ctrl->sim_finished);
    (void)pthread_cond_destroy(&ctrl->violation_done);
    (void)pthread_cond_destroy(&ctrl->violation);
    (void)pthread_cond_destroy(&ctrl->safety_done);
    (void)pthread_cond_destroy(&ctrl->step_ready);
    (void)pthread_mutex_destroy(&ctrl->lock);
}

// US108: indice global s; sem_post tick e sem_wait done por voo activo
static void *parent_sync_thread(void *arg) {
    ParentSimCtrl *ctrl = (ParentSimCtrl *)arg;
    SimSharedEnv *env;
    SimSharedRegion *shared;
    int flight_count;
    int s;
    int i;

    if (ctrl == NULL || ctrl->env == NULL || ctrl->env->region == NULL) {
        return NULL;
    }
    env = ctrl->env;
    shared = env->region;
    flight_count = ctrl->flight_count;

    sim_ui_log_live_start(flight_count, ctrl->max_step);

    for (s = 0; s < ctrl->max_step; s++) {
        int active_this_step = 0;

        if (sim_should_stop() || shared->stop) {
            ctrl->sync_rc = -1;
            break;
        }

        sim_ui_log_live_step_begin(s, ctrl->max_step);

        pthread_mutex_lock(&ctrl->lock);
        ctrl->steps_env_requested = s + 1;
        pthread_cond_broadcast(&ctrl->env_step);
        while (ctrl->steps_env_updated < ctrl->steps_env_requested && ctrl->sync_rc == 0) {
            if (ctrl->threshold_terminated) {
                ctrl->sync_rc = -1;
                break;
            }
            pthread_cond_wait(&ctrl->env_done, &ctrl->lock);
        }
        pthread_mutex_unlock(&ctrl->lock);

        if (ctrl->sync_rc != 0 || ctrl->threshold_terminated) {
            break;
        }

        for (i = 0; i < flight_count; i++) {
            if (ctrl->counts_read[i] < ctrl->reg_esperados[i]) {
                active_this_step = 1;
                sim_ui_log_live_tick_sent(i, &ctrl->plans[i]);
                if (sim_shared_sem_post(env->tick_sem[i]) != 0) {
                    perror("parent sem_post tick");
                    ctrl->sync_rc = -1;
                    goto sync_done;
                }
            }
        }
        if (!active_this_step) {
            break;
        }

        for (i = 0; i < flight_count; i++) {
            if (ctrl->counts_read[i] >= ctrl->reg_esperados[i]) {
                continue;
            }
            if (sim_shared_sem_wait(env->done_sem[i]) != 0) {
                fprintf(stderr, "Failed to wait for flight %d (time step %d).\n", i, s);
                ctrl->sync_rc = -1;
                goto sync_done;
            }
            ctrl->simulation[i][ctrl->counts_read[i]] = shared->latest[i];
            ctrl->counts_read[i]++;
            sim_ui_log_live_flight_record(i, s, &ctrl->plans[i], &ctrl->simulation[i][ctrl->counts_read[i] - 1]);
        }

        pthread_mutex_lock(&ctrl->lock);
        ctrl->steps_completed = s + 1;
        pthread_cond_broadcast(&ctrl->step_ready);

        while (ctrl->steps_safety_checked < ctrl->steps_completed && ctrl->sync_rc == 0) {
            if (ctrl->threshold_terminated) {
                ctrl->sync_rc = -1;
                break;
            }
            pthread_cond_wait(&ctrl->safety_done, &ctrl->lock);
        }
        pthread_mutex_unlock(&ctrl->lock);

        if (ctrl->sync_rc != 0 || ctrl->threshold_terminated) {
            break;
        }
    }

sync_done:
    pthread_mutex_lock(&ctrl->lock);
    ctrl->sync_finished = 1;
    pthread_cond_broadcast(&ctrl->step_ready);
    pthread_cond_broadcast(&ctrl->safety_done);
    pthread_cond_broadcast(&ctrl->violation);
    pthread_cond_broadcast(&ctrl->violation_done);
    pthread_cond_broadcast(&ctrl->env_step);
    pthread_cond_broadcast(&ctrl->env_done);
    pthread_cond_broadcast(&ctrl->sim_finished);
    pthread_mutex_unlock(&ctrl->lock);

    if (ctrl->sync_rc != 0) {
        parent_force_stop_children(ctrl);
    }
    return NULL;
}

static void *parent_safety_thread(void *arg) {
    ParentSimCtrl *ctrl = (ParentSimCtrl *)arg;
    SimSharedRegion *shared;

    if (ctrl == NULL || ctrl->env == NULL || ctrl->env->region == NULL) {
        return NULL;
    }
    shared = ctrl->env->region;

    for (;;) {
        int s;
        int i;
        int threshold_hit = 0;

        pthread_mutex_lock(&ctrl->lock);
        while (ctrl->steps_safety_checked >= ctrl->steps_completed && !ctrl->sync_finished) {
            pthread_cond_wait(&ctrl->step_ready, &ctrl->lock);
        }
        if (ctrl->sync_finished && ctrl->steps_safety_checked >= ctrl->steps_completed) {
            pthread_mutex_unlock(&ctrl->lock);
            break;
        }
        s = ctrl->steps_safety_checked;
        pthread_mutex_unlock(&ctrl->lock);

        // US107: monitoriza shared->latest[] (sem stderr; a thread de relatorio regista)
        if (ctrl->flight_count > 1) {
            for (i = 0; i < ctrl->flight_count; i++) {
                int peer;
                int ev;
                int event_index;
                char detail[SAFETY_DETAIL_LINE_CHARS];

                if (ctrl->counts_read[i] <= s) {
                    continue;
                }

                detail[0] = '\0';
                peer = -1;
                ev = sim_safety_check_shared_step(i, s, shared, ctrl->simulation, ctrl->counts_read,
                                                  ctrl->flight_count, &peer, detail, sizeof(detail));
                if (ev != SIM_SAFETY_EV_NONE && peer >= 0) {
                    parent_notify_sigusr1(i, peer, ctrl->pids, ctrl->flight_count);
                    event_index = sim_safety_stored_event_count() - 1;

                    pthread_mutex_lock(&ctrl->lock);
                    strncpy(ctrl->violation_detail, detail, sizeof(ctrl->violation_detail) - 1);
                    ctrl->violation_detail[sizeof(ctrl->violation_detail) - 1] = '\0';
                    ctrl->violation_event_index = event_index;
                    ctrl->violation_pending = 1;
                    pthread_cond_signal(&ctrl->violation);
                    while (ctrl->violation_pending && !ctrl->sync_finished) {
                        pthread_cond_wait(&ctrl->violation_done, &ctrl->lock);
                    }
                    pthread_mutex_unlock(&ctrl->lock);

                    if (sim_safety_total_events() >= SAFETY_VIOLATION_TERMINATE_THRESHOLD) {
                        fprintf(stderr, "Safety: violation threshold (%u) reached - terminating all aircraft.\n", SAFETY_VIOLATION_TERMINATE_THRESHOLD);
                        threshold_hit = 1;
                    }
                }
            }
        }

        pthread_mutex_lock(&ctrl->lock);
        ctrl->steps_safety_checked = s + 1;
        if (threshold_hit) {
            ctrl->threshold_terminated = 1;
            ctrl->sync_rc = -1;
        }
        pthread_cond_signal(&ctrl->safety_done);
        pthread_mutex_unlock(&ctrl->lock);

        if (threshold_hit) {
            break;
        }
    }

    pthread_mutex_lock(&ctrl->lock);
    ctrl->safety_finished = 1;
    pthread_cond_broadcast(&ctrl->safety_done);
    pthread_cond_broadcast(&ctrl->violation);
    pthread_cond_broadcast(&ctrl->violation_done);
    pthread_mutex_unlock(&ctrl->lock);
    return NULL;
}

// US107: espera passiva em violation (while + mutex) e regista o evento
static void *parent_report_thread(void *arg) {
    ParentSimCtrl *ctrl = (ParentSimCtrl *)arg;
    char detail[SAFETY_DETAIL_LINE_CHARS];
    int event_index;

    if (ctrl == NULL) {
        return NULL;
    }

    for (;;) {
        pthread_mutex_lock(&ctrl->lock);
        while (!ctrl->violation_pending && !ctrl->sync_finished) {
            pthread_cond_wait(&ctrl->violation, &ctrl->lock);
        }
        if (!ctrl->violation_pending && ctrl->sync_finished) {
            pthread_mutex_unlock(&ctrl->lock);
            break;
        }

        strncpy(detail, ctrl->violation_detail, sizeof(detail) - 1);
        detail[sizeof(detail) - 1] = '\0';
        event_index = ctrl->violation_event_index;
        ctrl->violation_pending = 0;
        pthread_cond_signal(&ctrl->violation_done);
        pthread_mutex_unlock(&ctrl->lock);

        sim_safety_log_event_realtime(stderr, event_index, detail);
        (void)sim_report_append_live_violation(SIM_REPORT_FILENAME, detail);
    }

    pthread_mutex_lock(&ctrl->lock);
    ctrl->report_finished = 1;
    pthread_cond_broadcast(&ctrl->sim_finished);
    pthread_mutex_unlock(&ctrl->lock);
    return NULL;
}

int parent_sim_run_threads(ParentSimCtrl *ctrl) {
    pthread_t tid_sync;
    pthread_t tid_safety;
    pthread_t tid_report;
    pthread_t tid_environment;

    if (ctrl == NULL) {
        return -1;
    }

    sim_environment_configure(ctrl);

    {
        FILE *live = fopen(SIM_REPORT_FILENAME, "w");
        if (live != NULL) {
            fprintf(live, "=== Live safety log (updated during simulation) ===\n");
            fclose(live);
        }
    }

    // US110: thread environment arranca com a simulacao
    if (pthread_create(&tid_environment, NULL, parent_environment_thread, ctrl) != 0) {
        perror("pthread_create environment");
        return -1;
    }
    if (pthread_create(&tid_sync, NULL, parent_sync_thread, ctrl) != 0) {
        perror("pthread_create sync");
        (void)pthread_join(tid_environment, NULL);
        return -1;
    }
    if (pthread_create(&tid_safety, NULL, parent_safety_thread, ctrl) != 0) {
        perror("pthread_create safety");
        (void)pthread_join(tid_sync, NULL);
        (void)pthread_join(tid_environment, NULL);
        return -1;
    }
    if (pthread_create(&tid_report, NULL, parent_report_thread, ctrl) != 0) {
        perror("pthread_create report");
        (void)pthread_join(tid_sync, NULL);
        (void)pthread_join(tid_safety, NULL);
        (void)pthread_join(tid_environment, NULL);
        return -1;
    }

    if (pthread_join(tid_sync, NULL) != 0) {
        perror("pthread_join sync");
    }
    if (pthread_join(tid_safety, NULL) != 0) {
        perror("pthread_join safety");
    }
    if (pthread_join(tid_report, NULL) != 0) {
        perror("pthread_join report");
    }
    if (pthread_join(tid_environment, NULL) != 0) {
        perror("pthread_join environment");
    }

    return ctrl->sync_rc;
}
