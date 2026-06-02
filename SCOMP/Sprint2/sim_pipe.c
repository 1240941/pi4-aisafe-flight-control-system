#include "sim_pipe.h"

#include <sys/types.h>
#include <unistd.h>

/*
 * Ler/escrever exatamente n bytes (read/write podem devolver menos que pedido).
 * Com SIGINT configurado com SA_RESTART, chamadas interrompidas por
 * sinal voltam a bloquear em vez de falhar com EINTR — nao e preciso tratar EINTR aqui.
 */
int sim_write_all(int fd, const void *buf, size_t n) {
    const char *p = (const char *)buf;
    while (n > 0) { // so para quando o write der write a todos os bytes
        ssize_t w = write(fd, p, n);
        if (w < 0) {
            return -1;
        }
        if (w == 0) {
            return -1;
        }
        n -= (size_t)w;
        p += w;
    }
    return 0;
}

int sim_read_all(int fd, void *buf, size_t n) {
    char *p = (char *)buf;
    while (n > 0) {
        ssize_t r = read(fd, p, n);
        if (r < 0) {
            return -1;
        }
        if (r == 0) {
            return -1;
        }
        n -= (size_t)r;
        p += r;
    }
    return 0;
}

void sim_close_pipe_pair(int p[2]) {
    if (p[0] >= 0) {
        close(p[0]);
        p[0] = -1;
    }
    if (p[1] >= 0) {
        close(p[1]);
        p[1] = -1;
    }
}
