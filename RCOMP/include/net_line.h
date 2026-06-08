#ifndef RCOMP_NET_LINE_H
#define RCOMP_NET_LINE_H

#include <stddef.h>

/** Connected TCP socket, or -1 on failure. Caller must close(). */
int tcp_connect(const char *host, const char *port);

/** Read one UTF-8 line (without CR/LF). Returns 1 ok, 0 EOF, -1 error. */
int tcp_read_line(int fd, char *buf, size_t cap);

/** Write line + LF. Returns 0 ok, -1 error. */
int tcp_write_line(int fd, const char *line);

#endif
