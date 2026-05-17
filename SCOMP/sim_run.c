#include "flight_simulator.h"

#include "sim_child.h"
#include "sim_config.h"
#include "sim_pipe.h"
#include "sim_safety.h"
#include "sim_signal.h"
#include "sim_ui.h"
#include "sim_report.h"

#include <poll.h>
#include <signal.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <sys/types.h>
#include <sys/wait.h>
#include <unistd.h>

// Aqui tratamos dos filhos e fd's, cada mensagem no pipe é um FlightSimulation

static int expected_records(const FlightPlan *plan, int steps_per_segment) {
    int li;
    int total = 0;
    for (li = 0; li < plan->leg_count; li++) {
        total += plan->legs[li].segment_count * steps_per_segment; // segmentos * passos por segmento
    }
    return total;
}

// Maior numero de registos entre voos (ciclo de passos de tempo global)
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

// Paragem forcada apos limiar US102, Ctrl+C ou erro; waitpid fica em sim_run_reap_children
static void sim_run_force_stop_children(int flight_count, int pipes[MAX_FLIGHTS][2], int sync_pipes[MAX_FLIGHTS][2], pid_t *pids) {
    int i;

    sim_terminate_children(pids, flight_count);

    for (i = 0; i < flight_count; i++) {
        if (sync_pipes[i][1] >= 0) {
            (void)close(sync_pipes[i][1]);
            sync_pipes[i][1] = -1;
        }
        if (pipes[i][0] >= 0) {
            (void)close(pipes[i][0]);
            pipes[i][0] = -1;
        }
    }

    for (i = 0; i < flight_count; i++) {
        if (pids[i] <= 0) {
            continue;
        }
        (void)kill(pids[i], SIGKILL);
    }
}

// US102: enviar SIGUSR1 aos dois PIDs do par em conflito (logica de sinais fica no filho)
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

// US102: leitura com poll — mantido no codigo; o caminho ativo e read_flights_timestep_sync
static int read_flights_with_realtime_safety(int flight_count, int pipes[MAX_FLIGHTS][2], FlightSimulation **simulation, const int *reg_esperados, const pid_t *pids) {
    int *counts_read;   // quantos FlightSimulation ja recebemos por voo (parcial, durante a corrida)
    struct pollfd *pfds;
    int active;         // pipes de leitura ainda abertos
    int i;
    int rc = 0;

    counts_read = (int *)calloc((size_t)flight_count, sizeof(int));
    pfds = (struct pollfd *)calloc((size_t)flight_count, sizeof(struct pollfd));
    if (counts_read == NULL || pfds == NULL) {
        free(counts_read);
        free(pfds);
        perror("calloc poll");
        return -1;
    }

    active = flight_count;
    for (i = 0; i < flight_count; i++) {
        pfds[i].fd = pipes[i][0]; // lado de leitura no pai
        pfds[i].events = POLLIN;
        pfds[i].revents = 0;
    }

    while (active > 0) {
        int pr;
        int threshold_hit = 0; // 1 se atingimos SAFETY_VIOLATION_TERMINATE_THRESHOLD

        if (sim_should_stop()) {
            rc = -1;
            break;
        }
        // Bloqueia ate haver dados em algum pipe (timeout -1 = esperar sem limite)
        pr = poll(pfds, (nfds_t)flight_count, -1);
        if (pr < 0) {
            if (sim_should_stop()) {
                rc = -1;
                break;
            }
            perror("poll");
            rc = -1;
            break;
        }

        for (i = 0; i < flight_count; i++) {
            int peer;
            int ev;

            if (counts_read[i] >= reg_esperados[i]) {
                continue; // este voo ja terminou de enviar
            }
            if (pfds[i].fd < 0 || !(pfds[i].revents & (POLLIN | POLLHUP | POLLERR))) {
                continue; // poll nao sinalizou este fd nesta volta
            }

            // Um struct completo por iteracao (igual ao que o filho escreveu)
            if (sim_read_all(pipes[i][0], &simulation[i][counts_read[i]], sizeof(FlightSimulation)) != 0) {
                fprintf(stderr, "Failed to read simulation from flight %d (record %d).\n", i, counts_read[i]);
                rc = -1;
                goto done_poll;
            }
            counts_read[i]++;

            if (flight_count > 1) {
                peer = -1;
                // counts_read passa a sim_safety: comparar com todos os outros voos ja lidos
                ev = sim_safety_on_position_update(i, counts_read[i] - 1, simulation, counts_read, flight_count, &peer);
                if (ev != SIM_SAFETY_EV_NONE && peer >= 0) {
                    sim_run_notify_sigusr1(i, peer, pids, flight_count);
                    if (sim_safety_total_events() >= SAFETY_VIOLATION_TERMINATE_THRESHOLD) {
                        fprintf(stderr, "Safety: violation threshold (%u) reached - terminating all aircraft.\n", SAFETY_VIOLATION_TERMINATE_THRESHOLD);
                        sim_terminate_children(pids, flight_count);
                        threshold_hit = 1;
                    }
                }
            }

            if (counts_read[i] >= reg_esperados[i]) {
                if (pipes[i][0] >= 0 && close(pipes[i][0]) == -1) {
                    perror("parent close read end");
                }
                pipes[i][0] = -1;
                pfds[i].fd = -1; // retirar do poll
                active--;
            }

            if (threshold_hit) {
                rc = -1;
                goto done_poll; // sair sem esperar pelos restantes registos
            }
        }
    }

done_poll:
    free(counts_read);
    free(pfds);
    return rc;
}

// Barreira por passo — tick a todos, ler todos, seguranca (US102), so depois s+1
static int read_flights_timestep_sync(int flight_count, const FlightPlan *plans, int pipes[MAX_FLIGHTS][2], int sync_pipes[MAX_FLIGHTS][2], FlightSimulation **simulation, const int *reg_esperados, const pid_t *pids, int *records_read_out, int *threshold_terminated_out) {
    int counts_read[MAX_FLIGHTS]; // registos ja recebidos por voo (indice = proximo passo)
    int max_step;
    int s;
    int i;
    int rc = 0;
    int threshold_terminated = 0;
    const unsigned char tick = SIM_SYNC_TICK_BYTE;

    memset(counts_read, 0, sizeof(counts_read));
    max_step = max_expected_records(reg_esperados, flight_count);

    sim_ui_log_live_start(flight_count, max_step);

    for (s = 0; s < max_step; s++) {
        int threshold_hit = 0;
        int active_this_step = 0;

        if (sim_should_stop()) {
            rc = -1;
            break;
        }

        sim_ui_log_live_step_begin(s, max_step);

        for (i = 0; i < flight_count; i++) {
            if (counts_read[i] < reg_esperados[i]) {
                active_this_step = 1;
                sim_ui_log_live_tick_sent(i, &plans[i]);
                if (sim_write_all(sync_pipes[i][1], &tick, 1) != 0) {
                    perror("parent sync write");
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
            if (sim_read_all(pipes[i][0], &simulation[i][counts_read[i]], sizeof(FlightSimulation)) != 0) {
                fprintf(stderr, "Failed to read simulation from flight %d (time step %d).\n", i, s);
                rc = -1;
                goto done_sync;
            }
            counts_read[i]++;
            sim_ui_log_live_flight_record(i, s, &plans[i], &simulation[i][s]);
        }

        // US102: comparar pares no indice s (todos alinhados no passo)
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
        sim_run_force_stop_children(flight_count, pipes, sync_pipes, (pid_t *)pids);
    } else {
        //fechar sync no pai; filhos ja terminaram apos ultimo tick
        for (i = 0; i < flight_count; i++) {
            if (sync_pipes[i][1] >= 0 && close(sync_pipes[i][1]) == -1) {
                perror("parent close sync write");
            }
            sync_pipes[i][1] = -1;
        }
    }
    return rc;
}

// US109: waitpid e classificacao de estado por voo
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

// US109: agrega seguranca + trajetorias e grava relatorio (apos waitpid)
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

// pipes, fork, leitura no pai e impressao no fim
int run_simulation(const FlightPlan *plans, int flight_count, int total_steps_per_segment) {
    int pipes[MAX_FLIGHTS][2];      // dados: filho escreve posicoes, pai le
    int sync_pipes[MAX_FLIGHTS][2]; // US103: pai escreve tick, filho le (barreira por passo)
    pid_t pids[MAX_FLIGHTS];
    FlightSimulation **simulation = NULL;
    int *reg_esperados = NULL; // por voo: quantos FlightSimulation vamos ler (conta feita antes)
    int records_read[MAX_FLIGHTS];
    SimFlightExecStatus exec_status[MAX_FLIGHTS];
    int simulation_run_ok = 0;
    int threshold_terminated = 0;
    int read_rc = 0;
    int i, j;
    int sucess = 0;
    struct sigaction sa, old_sigint;
    int have_sigint_action = 0;

    for (i = 0; i < MAX_FLIGHTS; i++) {
        pipes[i][0] = -1;
        pipes[i][1] = -1;
        sync_pipes[i][0] = -1;
        sync_pipes[i][1] = -1;
    }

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

    for (i = 0; i < flight_count; i++) {
        if (pipe(pipes[i]) == -1) {
            perror("Pipe failed");
            for (j = 0; j < i; j++) {
                sim_close_pipe_pair(pipes[j]);
                sim_close_pipe_pair(sync_pipes[j]);
            }
            sucess = -1;
            goto set_free_mem;
        }
        // Segundo pipe por voo: sincronizacao US103 (independente do pipe de posicoes)
        if (pipe(sync_pipes[i]) == -1) {
            perror("Sync pipe failed");
            sim_close_pipe_pair(pipes[i]);
            for (j = 0; j < i; j++) {
                sim_close_pipe_pair(pipes[j]);
                sim_close_pipe_pair(sync_pipes[j]);
            }
            sucess = -1;
            goto set_free_mem;
        }
    }

    sim_stop_reset(); // resetar a flag de parar a simuacao para falsa
    memset(&sa, 0, sizeof(sa));
    sa.sa_handler = sim_handle_sigint;
    sigemptyset(&sa.sa_mask);
    sa.sa_flags = SA_RESTART;

    if (sigaction(SIGINT, &sa, &old_sigint) == -1) {
        perror("sigaction");
        sucess = -1;
        goto close_pipes_and_mem;
    }
    have_sigint_action = 1; // marcar que estamos no novo handler do sinal

    sim_safety_reset(); // contadores e buffer de alertas US101/US102

    for (i = 0; i < flight_count; i++) {
        pid_t pid = fork(); // pid==0 filho, pid>0 pai, -1 erro
        if (pid == -1) {
            perror("Fork fail.");
            for (j = 0; j < flight_count; j++) {
                sim_close_pipe_pair(pipes[j]);
                sim_close_pipe_pair(sync_pipes[j]);
            }
            for (j = 0; j < i; j++) {
                (void)waitpid(pids[j], NULL, 0);
            }
            sucess = -1;
            goto set_free_mem;
        }

        if (pid > 0) {
            pids[i] = pid;
            if (close(pipes[i][1]) == -1) {
                perror("close parent pipe write end");
            } else {
                pipes[i][1] = -1;
            }
            if (close(sync_pipes[i][0]) == -1) {
                perror("close parent sync read end");
            } else {
                sync_pipes[i][0] = -1; // pai so escreve ticks em sync_pipes[i][1]
            }
        } else {
            if (close(sync_pipes[i][1]) == -1) {
                perror("child close sync write end");
            }
            sim_child_run(i, &plans[i], pipes[i][1], sync_pipes[i][0], pipes, flight_count, total_steps_per_segment);
        }
    }

    // US103 ativo: barreira por passo; US102 corre na fase 3 de cada passo
    read_rc = read_flights_timestep_sync(flight_count, plans, pipes, sync_pipes, simulation, reg_esperados, pids, records_read, &threshold_terminated);
    simulation_run_ok = (read_rc == 0);
    if (!simulation_run_ok && !sim_should_stop()) {
        sucess = -1;
    }

close_pipes_and_mem:
  // So forcar paragem se a simulacao nao terminou bem; senao force_stop faz waitpid cedo e exec_status fica UNKNOWN
    if (!simulation_run_ok) {
        sim_run_force_stop_children(flight_count, pipes, sync_pipes, pids);
    }
    for (i = 0; i < flight_count; i++) {
        sim_close_pipe_pair(pipes[i]);
        sim_close_pipe_pair(sync_pipes[i]);
    }

    sim_run_reap_children(flight_count, pids, reg_esperados, records_read, exec_status);
    sim_run_emit_final_reports(flight_count, total_steps_per_segment, plans, simulation, reg_esperados, records_read, exec_status, simulation_run_ok, threshold_terminated);
    if (simulation_run_ok) {
        sucess = 0;
    }

set_free_mem:
    // repor o handler antigo do SIGINT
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