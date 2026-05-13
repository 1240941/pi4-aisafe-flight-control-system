#include "flight_simulator.h"

#include <signal.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <sys/types.h>
#include <sys/wait.h>
#include <unistd.h>

int run_simulation(const FlightPlan *plan,int flight_count, int total_steps_per_segment) {
    int pipes[MAX_FLIGHTS][2];
    pid_t pids[MAX_FLIGHTS];
    FlightSimulation **simulation = NULL;
    int *reg_esperados = NULL; // numero de registos esperados vindo da simulacao -> steps * n de segmentos
    int i;

    if (plans == NULL || flight_count <= 0 || flight_count > MAX_FLIGHTS || total_steps_per_segment <= 0) {
        fprintf(stderr, "Parametro invalido.\n");
        return -1;
    }

    for (i = 0; i < flight_count; i++) {
        if (plans[i].leg_count <= 0) {
            fprintf(stderr, "Plano %d sem legs.\n", i);
            return -1;
        }
    }

    simulation = (FlightSimulation **)malloc((size_t)flight_count * sizeof(FlightSimulation *)); // reservar espaco para o array de ponteiros
    reg_esperados = (int *)malloc((size_t)flight_count * sizeof(int));

    if (simulation == NULL || reg_esperados == NULL) {
        perror("erro no malloc");
        goto set_free_mem;
    }

    memset(simulation, 0, (size_t)flight_count * sizeof(FlightSimulation *));
    memset(reg_esperados, 0, (size_t)flight_count * sizeof(int));


    for (i = 0; i < flight_count; i++) { // reservar espaco para cada simulacao (cada voo) tendo em conta a quantidade de registos esperados.
        reg_esperados[i] = plans[i].legs[0].segment_count * total_steps_per_segment; // STEPS_PER_SEGMENT * nºtotal de segmentos
        simulation[i] = (FlightSimulation *)malloc((size_t)reg_esperados[i] * sizeof(FlightSimulation));

        if (simulation[i] == NULL) {
            perror("erro no malloc");
            goto set_free_mem;
        }

        memset(simulation[i], 0, (size_t)reg_esperados[i] * sizeof(FlightSimulation));
    }

    for (i = 0; i < flight_count; i++) { // verificar se falha a criar o pipe
        if (pipe(pipes[i]) == -1) {
            perror("Pipe failed");
            for (j = 0; j < i; j++) {
                close(pipes[j][0]);
                close(pipes[j][1]);
            }
        goto set_free_mem;
        }
    }

    for(i=0; i< flight_count; i++) {
        pid_t pid;
        pid = fork();

        if (pid == -1)
            perror("Fork fail."); // verificar se falha a dar fork()
            for (j=0; j< flight_count; j++) {
                close(pipes[j][0]);
                close(pipes[j][1]);
            }
            for (j = 0; j < i; j++) { // se o fork falhar depois de algum que tenha sucedido, bloquear o pai ate esse filho terminar
                waitpid(pids[j], NULL, 0);
            }
            goto set_free_mem;
        }

        if (pid>0) { // pai
            pids[i] = pid: // guardar pid do filho
            if (close(pipes[i][1]) == -1) {
                perror("fechar o escritor do pai nao sucedeu.")
            }
        } else { // filho
            // to do (fechar pipes nao usados e executar plano de voo)
        }
    }

set_free_mem: // label para liberar a memoria caso de erro em operacoes de memoria
    if (simulation != NULL) {
        for (i = 0; i < flight_count; i++) {
            if (simulation[i] != NULL) {
            free(simulation[i]);
            }
        }
    free(simulation);
    }

    return 0;
}

int main(int argc, char *argv[]) {
    FlightPlan plans[MAX_FLIGHTS];
    int flight_count = 0;

    flight_count = argc - 1;
    if (flight_count > MAX_FLIGHTS) {
        fprintf(stderr, "Maximo %d voos.\n", MAX_FLIGHTS);
        return 1;
    }

    memset(plans, 0, sizeof(plans));

    for (int i = 0; i < flight_count; i++) {
        if (load_flight_plan_json(argv[i + 1], &plans[i]) != 0) { // load_flight_plant_json preciso implementar
            fprintf(stderr,"Falha ao ler o json: %s\n", argv[i + 1]);
            return 1;
        }
    }

    return run_simulation(plans, flight_count, STEPS_PER_SEGMENT);
}



