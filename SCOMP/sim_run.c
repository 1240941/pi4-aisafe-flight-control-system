#include "flight_simulator.h"

#include "sim_child.h"
#include "sim_config.h"
#include "sim_parent_threads.h"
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
    ParentSimCtrl parent_ctrl;
    int simulation_run_ok = 0;
    int threshold_terminated = 0;
    int read_rc = 0;
    int i, j;
    int sucess = 0;
    struct sigaction sa, old_sigint;
    int have_sigint_action = 0;
    int parent_ctrl_ready = 0;

    memset(&shm_env, 0, sizeof(shm_env));
    memset(&parent_ctrl, 0, sizeof(parent_ctrl));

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

    if (parent_sim_ctrl_init(&parent_ctrl) != 0) {
        perror("parent_sim_ctrl_init");
        sucess = -1;
        goto teardown_shm;
    }
    parent_ctrl_ready = 1;

    parent_ctrl.env = &shm_env;
    parent_ctrl.plans = plans;
    parent_ctrl.simulation = simulation;
    parent_ctrl.reg_esperados = reg_esperados;
    parent_ctrl.pids = pids;
    parent_ctrl.flight_count = flight_count;
    parent_ctrl.max_step = max_expected_records(reg_esperados, flight_count);
    memset(parent_ctrl.counts_read, 0, sizeof(parent_ctrl.counts_read));

    sim_stop_reset();
    memset(&sa, 0, sizeof(sa));
    sa.sa_handler = sim_handle_sigint;
    sigemptyset(&sa.sa_mask);
    sa.sa_flags = SA_RESTART;

    if (sigaction(SIGINT, &sa, &old_sigint) == -1) {
        perror("sigaction");
        sucess = -1;
        goto teardown_parent;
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
            goto teardown_parent;
        }

        if (pid > 0) {
            pids[i] = pid;
        } else {
            sim_child_run(i, &plans[i], shm_env.region, total_steps_per_segment);
        }
    }

    read_rc = parent_sim_run_threads(&parent_ctrl);
    threshold_terminated = parent_ctrl.threshold_terminated;
    for (i = 0; i < flight_count; i++) {
        records_read[i] = parent_ctrl.counts_read[i];
    }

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

teardown_parent:
    if (parent_ctrl_ready) {
        parent_sim_ctrl_destroy(&parent_ctrl);
        parent_ctrl_ready = 0;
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
