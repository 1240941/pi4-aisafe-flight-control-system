#ifndef RCOMP_REMOTE_TCP_H
#define RCOMP_REMOTE_TCP_H

#include <stddef.h>

#define REMOTE_TCP_GREETING_PREFIX "SUCCESS:"

typedef struct {
    int fd;
    char host[256];
    char port[16];
} RemoteTcpSession;

int remote_tcp_open(RemoteTcpSession *session, const char *host, const char *port);
void remote_tcp_close(RemoteTcpSession *session);

int remote_tcp_exchange(RemoteTcpSession *session, const char *command, char *buf, size_t cap);
int remote_tcp_send_line(RemoteTcpSession *session, const char *line);
int remote_tcp_response_ok(const char *response);

#endif
