#include "sim_pipe.h"
#include "sim_signal.h"

#include <errno.h>
#include <sys/types.h>
#include <sys/wait.h>
#include <unistd.h>

// waitpid pode voltar com -1 e errno==EINTR se um sinal interromper voltamos a tentar
pid_t sim_waitpid_nointr(pid_t pid, int *status, int options) {
    for (;;) {
        pid_t w = waitpid(pid, status, options);
        if (w == (pid_t)-1 && errno == EINTR) {
            continue;
        }
        return w;
    }
}

// escrever todos os bytes pedidos; write parcial => avança ponteiro
int sim_write_all(int fd, const void *buf, size_t n) {
    const char *p = (const char *)buf;
    while (n > 0) {
        ssize_t w = write(fd, p, n);
        if (w < 0) {
            if (errno == EINTR) { // igual ao read, sinal no meio da escrita
                continue;
            }
            return -1;
        }
        if (w == 0) { // fd estranho, nao devia acontecer num pipe aberto
            return -1;
        }
        n -= (size_t)w;
        p += w;
    }
    return 0;
}

// ler exatamente n bytes para buf; se o filho fechar o pipe cedo, read devolve 0 e falha
int sim_read_all(int fd, void *buf, size_t n) {
    char *p = (char *)buf;
    while (n > 0) {
        ssize_t r = read(fd, p, n);
        if (r < 0) {
            if (errno == EINTR) {
                if (sim_should_stop()) { // ctrl+c: sair do loop, o pai trata fora
                    return -1;
                }
                continue; // outro sinal qualquer, tentar outra vez
            }
            return -1;
        }
        if (r == 0) { // EOF - menos dados do que esperavamos
            return -1;
        }
        n -= (size_t)r;
        p += r;
    }
    return 0;
}

// fechar os dois fds e marcar -1 para nao fechar duas vezes por engano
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
