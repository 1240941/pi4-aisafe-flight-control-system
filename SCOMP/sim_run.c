#include "flight_simulator.h"

#include "sim_child.h"
#include "sim_config.h"
#include "sim_pipe.h"
#include "sim_safety.h"
#include "sim_signal.h"
#include "sim_ui.h"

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

// pipes, fork, leitura no pai e impressao no fim
int run_simulation(const FlightPlan *plans, int flight_count, int total_steps_per_segment) {
    int pipes[MAX_FLIGHTS][2];
    pid_t pids[MAX_FLIGHTS];
    FlightSimulation **simulation = NULL;
    int *reg_esperados = NULL; // por voo: quantos FlightSimulation vamos ler (conta feita antes)
    int i, j;
    int sucess = 0;
    struct sigaction sa, old_sigint;
    int have_sigint_action = 0;

    for (i = 0; i < MAX_FLIGHTS; i++) {
        // deixar os pipes fechados, para evitar erros
        pipes[i][0] = -1;
        pipes[i][1] = -1;
    }

    if (plans == NULL || flight_count <= 0 || flight_count > MAX_FLIGHTS || total_steps_per_segment <= 0) {
        fprintf(stderr, "Invalid parameter.\n");
        return -1;
    }

    memset(pids, 0, sizeof(pids));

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
        // pipes[i][0] leitura no pai, pipes[i][1] escrita no filho
        if (pipe(pipes[i]) == -1) {
            perror("Pipe failed");
            for (j = 0; j < i; j++) {
                sim_close_pipe_pair(pipes[j]);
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

    sim_safety_reset();

    for (i = 0; i < flight_count; i++) {
        pid_t pid = fork(); // pid==0 filho, pid>0 pai, -1 erro
        if (pid == -1) {
            perror("Fork fail.");
            for (j = 0; j < flight_count; j++) {
                sim_close_pipe_pair(pipes[j]);
            }
            for (j = 0; j < i; j++) {
                (void)waitpid(pids[j], NULL, 0);
            }
            sucess = -1;
            goto set_free_mem;
        }

        if (pid > 0) {
            // pai: guardar pid e fechar lado de escrita, so o filho escreve
            pids[i] = pid;
            if (close(pipes[i][1]) == -1) {
                perror("close parent pipe write end");
            } else {
                pipes[i][1] = -1;
            }
        } else {
            // filho: sim_child_run nao regressa (termina com _exit)
            sim_child_run(i, &plans[i], pipes[i][1], pipes, flight_count, total_steps_per_segment);
        }
    }

    // ler na ordem: um struct completo por iteracao, igual ao que o filho escreveu
    for (i = 0; i < flight_count; i++) {
        int k;
        for (k = 0; k < reg_esperados[i]; k++) {
            if (sim_should_stop()) {
                sim_terminate_children(pids, flight_count);
                sucess = -1;
                goto close_pipes_and_mem;
            }
            // read bloqueia ate sizeof(FlightSimulation) bytes ou erro
            if (sim_read_all(pipes[i][0], &simulation[i][k], sizeof(FlightSimulation)) != 0) {
                if (sim_should_stop()) {
                    sim_terminate_children(pids, flight_count);
                } else {
                    fprintf(stderr, "Failed to read simulation from flight %d (record %d).\n", i, k);
                }
                sucess = -1;
                goto close_pipes_and_mem;
            }
            // US101: historico + comparacao com voos ja lidos (sim_safety)
            sim_safety_on_position_update(i, k, simulation, reg_esperados, flight_count);
        }
        if (pipes[i][0] >= 0 && close(pipes[i][0]) == -1) {
            perror("parent close read end");
        }
        pipes[i][0] = -1;
    }

    for (i = 0; i < flight_count; i++) {
        int status = 0;
        // filhos ja deviam ter fechado o pipe e feito _exit; isto apanha o codigo de saida
        if (waitpid(pids[i], &status, 0) == -1) {
            perror("waitpid");
        } else if (WIFEXITED(status)) {
            if (WEXITSTATUS(status) != 0) {
                fprintf(stderr, "Child %d exited with status %d.\n", i, WEXITSTATUS(status));
            }
        } else if (WIFSIGNALED(status)) {
            fprintf(stderr, "Child %d terminated by signal %d.\n", i, WTERMSIG(status));
        }
    }

    // US101: seguranca em stderr antes do relatorio em stdout
    if (sim_safety_has_buffered()) {
        sim_safety_flush_buffered(stderr);
        fprintf(stderr, "\n");
    }
    sim_safety_print_summary(stderr);
    fflush(stderr);

    sim_ui_print_reports(flight_count, total_steps_per_segment, SIMULATION_STEP_DT_SECONDS, plans, simulation, reg_esperados);
    fflush(stdout);

    sucess = 0;
    goto set_free_mem;

close_pipes_and_mem:
    // erro ou paragem (controlc, sigint, sigterm) fechar o que ficou aberto e tentar recolher filhos
    for (i = 0; i < flight_count; i++) {
        sim_close_pipe_pair(pipes[i]); // fechar as pipes de cada voo (tp dizia para o fazer)
    }
    for (i = 0; i < flight_count; i++) {
        if (pids[i] > 0) {
            (void)waitpid(pids[i], NULL, 0);
            pids[i] = 0;
        }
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