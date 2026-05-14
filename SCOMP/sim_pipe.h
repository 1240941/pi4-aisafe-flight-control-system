#ifndef SIM_PIPE_H
#define SIM_PIPE_H

#include <sys/types.h>
#include <stddef.h>

//waitpid a volta do EINTR
pid_t sim_waitpid_nointr(pid_t pid, int *status, int options);

// write/read completos; read consulta sim_should_stop() em EINTR
int sim_write_all(int fd, const void *buf, size_t n);
int sim_read_all(int fd, void *buf, size_t n);

void sim_close_pipe_pair(int p[2]);

#endif
