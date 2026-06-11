#ifndef SIM_ENVIRONMENT_H
#define SIM_ENVIRONMENT_H

#include "sim_parent_threads.h"

/* US110: configura area/data do servico meteorologico (env vars ou defaults). */
void sim_environment_configure(ParentSimCtrl *ctrl);

/* US110: preenche vento por defeito quando o servico TCP nao esta disponivel. */
void sim_environment_apply_defaults(SimEnvironmentData *out, int step_index, const char *area_code);

/* US110: thread do pai que consulta o servico meteorologico e escreve SHM a cada passo. */
void *parent_environment_thread(void *arg);

#endif
