#ifndef SIM_SHARED_H
#define SIM_SHARED_H

#include "flight_simulator.h"

#include <semaphore.h>
#include <signal.h>
#include <stddef.h>
#include <sys/types.h>

// US110: condicoes ambientais do passo corrente (vento escrito pela thread environment)
typedef struct {
    int step_index;
    double wind_direction_deg;
    double wind_speed_mps;
    char area_code[32];
    int valid;
} SimEnvironmentData;

// Dados em shm_open + mmap (memoria partilhada)
typedef struct {
    int flight_count;
    pid_t owner_pid; // pid do pai na criacao, para os nomes dos semaforos
    volatile sig_atomic_t stop;
    SimEnvironmentData environment;
    FlightSimulation latest[MAX_FLIGHTS];
} SimSharedRegion;

 // Ambiente do pai, com a memoria partilhada, semaforos e etc (sem_open, sem_wait...)
typedef struct {
    SimSharedRegion *region;
    int shm_fd;
    char shm_name[64];
    int flight_count;
    sem_t *tick_sem[MAX_FLIGHTS]; // US108: pai sem_post — filho sem_wait
    sem_t *done_sem[MAX_FLIGHTS]; // US108: filho sem_post — pai sem_wait
} SimSharedEnv;

size_t sim_shared_region_size(void);

int sim_shared_create(SimSharedEnv *env, int flight_count);
int sim_shared_child_open_sems(pid_t owner_pid, int flight_index, sem_t **out_tick, sem_t **out_done);
int sim_shared_child_close_sems(sem_t *tick, sem_t *done);
int sim_shared_teardown(SimSharedEnv *env);

int sim_shared_sem_wait(sem_t *sem);
int sim_shared_sem_post(sem_t *sem);

#endif
