#ifndef SIM_PARENT_THREADS_H
#define SIM_PARENT_THREADS_H

#include "flight_simulator.h"
#include "sim_config.h"
#include "sim_shared.h"

#include <pthread.h>

/* US106: estado partilhado entre threads do pai (mutex + condvars). */
typedef struct {
    pthread_mutex_t lock;
    pthread_cond_t step_ready;       /* sync -> safety: passo s disponivel */
    pthread_cond_t safety_done;      /* safety -> sync: passo s verificado */
    pthread_cond_t violation;        /* safety -> report: evento de violacao */
    pthread_cond_t violation_done;   /* report -> safety: evento consumido (US107) */
    pthread_cond_t sim_finished;     /* sync -> report: loop de passos terminou */

    SimSharedEnv *env;
    const FlightPlan *plans;
    FlightSimulation **simulation;
    const int *reg_esperados;
    pid_t *pids;
    int flight_count;
    int max_step;

    int counts_read[MAX_FLIGHTS];
    int steps_completed;       /* passos concluidos pela sync (0..max) */
    int steps_safety_checked;  /* passos analisados pela safety */

    int sync_rc;
    int threshold_terminated;
    int sync_finished;
    int safety_finished;
    int report_finished;

    int violation_pending;                              /* US107: report ainda nao consumiu */
    char violation_detail[SAFETY_DETAIL_LINE_CHARS];    /* US107: linha para a thread de relatorio */
    int violation_event_index;                        /* US107: indice fixo no handshake */
} ParentSimCtrl;

int parent_sim_ctrl_init(ParentSimCtrl *ctrl);
void parent_sim_ctrl_destroy(ParentSimCtrl *ctrl);

/* Cria sync + safety + report; bloqueia ate as tres terminarem. Devolve sync_rc. */
int parent_sim_run_threads(ParentSimCtrl *ctrl);

#endif
