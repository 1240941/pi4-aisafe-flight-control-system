#include "flight_simulator.h"

#include "sim_child.h"
#include "sim_config.h"
#include "sim_safety.h"
#include "sim_signal.h"
#include "sim_shared.h"
#include "sim_ui.h"
#include "sim_report.h"

#include <signal.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <sys/types.h>
#include <sys/wait.h>
#include <unistd.h>

static int expected_records(const FlightPlan *plan, int steps_per_segment) {
    int li;
    int total = 0;
    for (li = 0; li < plan->leg_count; li++) {
        total += plan->legs[li].segment_count * steps_per_segment;
    }
    return total;
}

static int max_expected_records(const int *reg_esperados, int flight_count) {
    int i;
    int max_rec = 0;

    for (i = 0; i < flight_count; i++) {
        if (reg_esperados[i] > max_rec) {
            max_rec = reg_esperados[i];
        }
    }
    return max_rec;
}

static void sim_run_force_stop_children(const SimSharedEnv *env, pid_t *pids) {
    int i;
    SimSharedRegion *shared;
    int flight_count;

    if (env == NULL || env->region == NULL) {
        return;
    }
    shared = env->region;
    flight_count = env->flight_count;
    shared->stop = 1;

    for (i = 0; i < flight_count; i++) {
        if (env->tick_sem[i] != NULL) {
            (void)sim_shared_sem_post(env->tick_sem[i]);
        }
    }

    sim_terminate_children(pids, flight_count);

    for (i = 0; i < flight_count; i++) {
        if (pids[i] <= 0) {
            continue;
        }
        (void)kill(pids[i], SIGKILL);
    }
}

static void sim_run_notify_sigusr1(int flight_a, int flight_b, const pid_t *pids, int flight_count) {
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

static int read_flights_timestep_sync(const SimSharedEnv *env, const FlightPlan *plans, FlightSimulation **simulation, const int *reg_esperados, const pid_t *pids, int *records_read_out, int *threshold_terminated_out) {
    SimSharedRegion *shared;
    int flight_count;
    int counts_read[MAX_FLIGHTS];
    int max_step;
    int s;
    int i;
    int rc = 0;
    int threshold_terminated = 0;

    if (env == NULL || env->region == NULL) {
        return -1;
    }
    shared = env->region;
    flight_count = env->flight_count;

    memset(counts_read, 0, sizeof(counts_read));
    max_step = max_expected_records(reg_esperados, flight_count);

    sim_ui_log_live_start(flight_count, max_step);

    for (s = 0; s < max_step; s++) {
        int threshold_hit = 0;
        int active_this_step = 0;

        if (sim_should_stop() || shared->stop) {
            rc = -1;
            break;
        }

        sim_ui_log_live_step_begin(s, max_step);

        for (i = 0; i < flight_count; i++) {
            if (counts_read[i] < reg_esperados[i]) {
                active_this_step = 1;
                sim_ui_log_live_tick_sent(i, &plans[i]);
                if (sim_shared_sem_post(env->tick_sem[i]) != 0) {
                    perror("parent sem_post tick");
                    rc = -1;
                    goto done_sync;
                }
            }
        }
        if (!active_this_step) {
            break;
        }

        for (i = 0; i < flight_count; i++) {
            if (counts_read[i] >= reg_esperados[i]) {
                continue;
            }
            if (sim_shared_sem_wait(env->done_sem[i]) != 0) {
                fprintf(stderr, "Failed to wait for flight %d (time step %d).\n", i, s);
                rc = -1;
                goto done_sync;
            }
            simulation[i][counts_read[i]] = shared->latest[i];
            counts_read[i]++;
            sim_ui_log_live_flight_record(i, s, &plans[i], &simulation[i][s]);
        }

        if (flight_count > 1) {
            for (i = 0; i < flight_count; i++) {
                int peer;
                int ev;

                if (counts_read[i] <= s) {
                    continue;
                }
                peer = -1;
                ev = sim_safety_on_position_update(i, s, simulation, counts_read, flight_count, &peer);
                if (ev != SIM_SAFETY_EV_NONE && peer >= 0) {
                    sim_run_notify_sigusr1(i, peer, pids, flight_count);
                    if (sim_safety_total_events() >= SAFETY_VIOLATION_TERMINATE_THRESHOLD) {
                        fprintf(stderr, "Safety: violation threshold (%u) reached - terminating all aircraft.\n", SAFETY_VIOLATION_TERMINATE_THRESHOLD);
                        threshold_hit = 1;
                        threshold_terminated = 1;
                        break;
                    }
                }
            }
        }

        if (threshold_hit) {
            rc = -1;
            goto done_sync;
        }
    }

done_sync:
    if (records_read_out != NULL) {
        for (i = 0; i < flight_count; i++) {
            records_read_out[i] = counts_read[i];
        }
    }
    if (threshold_terminated_out != NULL) {
        *threshold_terminated_out = threshold_terminated;
    }
    if (rc != 0) {
        sim_run_force_stop_children(env, (pid_t *)pids);
    }
    return rc;
}

static void sim_run_reap_children(int flight_count, pid_t *pids, const int *reg_esperados, const int *records_read, SimFlightExecStatus *exec_status) {
    int i;

    for (i = 0; i < flight_count; i++) {
        int status = 0;

        exec_status[i] = SIM_EXEC_UNKNOWN;
        if (pids[i] <= 0) {
            continue;
        }
        if (waitpid(pids[i], &status, 0) == -1) {
            perror("waitpid");
            exec_status[i] = SIM_EXEC_WAIT_FAILED;
            pids[i] = 0;
            continue;
        }
        pids[i] = 0;
        if (WIFEXITED(status)) {
            if (WEXITSTATUS(status) != 0) {
                fprintf(stderr, "Child %d exited with status %d.\n", i, WEXITSTATUS(status));
                exec_status[i] = SIM_EXEC_EXIT_ERROR;
            } else if (records_read[i] >= reg_esperados[i]) {
                exec_status[i] = SIM_EXEC_COMPLETED_OK;
            } else {
                exec_status[i] = SIM_EXEC_INCOMPLETE;
            }
        } else if (WIFSIGNALED(status)) {
            fprintf(stderr, "Child %d terminated by signal %d.\n", i, WTERMSIG(status));
            exec_status[i] = SIM_EXEC_SIGNALED;
        }
    }
}

static void sim_run_emit_final_reports(int flight_count, int total_steps_per_segment, const FlightPlan *plans, FlightSimulation **simulation, const int *reg_esperados, const int *records_read, const SimFlightExecStatus *exec_status, int simulation_run_ok, int threshold_terminated) {
    if (sim_safety_has_buffered()) {
        sim_safety_flush_buffered(stderr);
        fprintf(stderr, "\n");
    }
    sim_safety_print_summary(stderr);

    if (simulation != NULL && plans != NULL && reg_esperados != NULL && records_read != NULL) {
        sim_ui_print_reports(flight_count, total_steps_per_segment, SIMULATION_STEP_DT_SECONDS, plans, simulation, records_read);
        (void)sim_report_write_file(SIM_REPORT_FILENAME, flight_count, total_steps_per_segment, SIMULATION_STEP_DT_SECONDS, plans, simulation, reg_esperados, records_read, exec_status, simulation_run_ok, threshold_terminated);
    }
}

int run_simulation(const FlightPlan *plans, int flight_count, int total_steps_per_segment) {
    pid_t pids[MAX_FLIGHTS];
    FlightSimulation **simulation = NULL;
    int *reg_esperados = NULL;
    int records_read[MAX_FLIGHTS];
    SimFlightExecStatus exec_status[MAX_FLIGHTS];
    SimSharedEnv shm_env;
    int simulation_run_ok = 0;
    int threshold_terminated = 0;
    int read_rc = 0;
    int i, j;
    int sucess = 0;
    struct sigaction sa, old_sigint;
    int have_sigint_action = 0;

    memset(&shm_env, 0, sizeof(shm_env));

    if (plans == NULL || flight_count <= 0 || flight_count > MAX_FLIGHTS || total_steps_per_segment <= 0) {
        fprintf(stderr, "Invalid parameter.\n");
        return -1;
    }

    memset(pids, 0, sizeof(pids));
    memset(records_read, 0, sizeof(records_read));
    memset(exec_status, 0, sizeof(exec_status));

    for (i = 0; i < flight_count; i++) {
        if (plans[i].leg_count <= 0) {
            fprintf(stderr, "Plan %d has no legs.\n", i);
            sucess = -1;
            goto set_free_mem;
        }
        if (expected_records(&plans[i], total_steps_per_segment) <= 0) {
            fprintf(stderr, "Plan %d has no segments.\n", i);
            sucess = -1;
            goto set_free_mem;
        }
    }

    simulation = (FlightSimulation **)malloc((size_t)flight_count * sizeof(FlightSimulation *));
    reg_esperados = (int *)malloc((size_t)flight_count * sizeof(int));

    if (simulation == NULL || reg_esperados == NULL) {
        perror("malloc");
        sucess = -1;
        goto set_free_mem;
    }

    memset(simulation, 0, (size_t)flight_count * sizeof(FlightSimulation *));
    memset(reg_esperados, 0, (size_t)flight_count * sizeof(int));

    for (i = 0; i < flight_count; i++) {
        reg_esperados[i] = expected_records(&plans[i], total_steps_per_segment);
        simulation[i] = (FlightSimulation *)malloc((size_t)reg_esperados[i] * sizeof(FlightSimulation));
        if (simulation[i] == NULL) {
            perror("malloc");
            sucess = -1;
            goto set_free_mem;
        }
        memset(simulation[i], 0, (size_t)reg_esperados[i] * sizeof(FlightSimulation));
    }

    if (sim_shared_create(&shm_env, flight_count) != 0) {
        sucess = -1;
        goto set_free_mem;
    }

    sim_stop_reset();
    memset(&sa, 0, sizeof(sa));
    sa.sa_handler = sim_handle_sigint;
    sigemptyset(&sa.sa_mask);
    sa.sa_flags = SA_RESTART;

    if (sigaction(SIGINT, &sa, &old_sigint) == -1) {
        perror("sigaction");
        sucess = -1;
        goto teardown_shm;
    }
    have_sigint_action = 1;

    sim_safety_reset();

    for (i = 0; i < flight_count; i++) {
        pid_t pid = fork();
        if (pid == -1) {
            perror("Fork fail.");
            sim_run_force_stop_children(&shm_env, pids);
            for (j = 0; j < i; j++) {
                (void)waitpid(pids[j], NULL, 0);
            }
            sucess = -1;
            goto teardown_shm;
        }

        if (pid > 0) {
            pids[i] = pid;
        } else {
            sim_child_run(i, &plans[i], shm_env.region, total_steps_per_segment);
        }
    }

    read_rc = read_flights_timestep_sync(&shm_env, plans, simulation, reg_esperados, pids, records_read, &threshold_terminated);
    simulation_run_ok = (read_rc == 0);
    if (!simulation_run_ok && !sim_should_stop()) {
        sucess = -1;
    }

    if (!simulation_run_ok) {
        sim_run_force_stop_children(&shm_env, pids);
    }

    sim_run_reap_children(flight_count, pids, reg_esperados, records_read, exec_status);
    sim_run_emit_final_reports(flight_count, total_steps_per_segment, plans, simulation, reg_esperados, records_read, exec_status, simulation_run_ok, threshold_terminated);
    if (simulation_run_ok) {
        sucess = 0;
    }

teardown_shm:
    if (shm_env.region != NULL) {
        (void)sim_shared_teardown(&shm_env);
    }

set_free_mem:
    if (have_sigint_action) {
        if (sigaction(SIGINT, &old_sigint, NULL) == -1) {
            perror("sigaction restore SIGINT");
        }
        have_sigint_action = 0;
    }
    if (simulation != NULL) {
        for (i = 0; i < flight_count; i++) {
            if (simulation[i] != NULL) {
                free(simulation[i]);
            }
        }
        free(simulation);
    }
    free(reg_esperados);
    return sucess;
}
