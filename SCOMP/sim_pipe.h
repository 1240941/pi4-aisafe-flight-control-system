#ifndef SIM_PIPE_H
#define SIM_PIPE_H

#include <stddef.h>

/* Ler/escrever exatamente n bytes no descritor (padrao dos TPs de pipes). */
int sim_write_all(int fd, const void *buf, size_t n);
int sim_read_all(int fd, void *buf, size_t n);

void sim_close_pipe_pair(int p[2]);

#endif
