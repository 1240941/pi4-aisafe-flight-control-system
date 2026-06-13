#include "remote_tcp.h"

#include "net_line.h"

#include <stdio.h>
#include <string.h>
#include <unistd.h>

int remote_tcp_open(RemoteTcpSession *session, const char *host, const char *port) {
    char greeting[512];

    memset(session, 0, sizeof(*session));
    strncpy(session->host, host, sizeof(session->host) - 1);
    strncpy(session->port, port, sizeof(session->port) - 1);

    session->fd = tcp_connect(host, port);
    if (session->fd < 0) {
        return -1;
    }

    if (tcp_read_line(session->fd, greeting, sizeof(greeting)) != 1) {
        fprintf(stderr, "Failed to read server greeting.\n");
        remote_tcp_close(session);
        return -1;
    }
    if (strncmp(greeting, REMOTE_TCP_GREETING_PREFIX, strlen(REMOTE_TCP_GREETING_PREFIX)) != 0) {
        fprintf(stderr, "Unexpected greeting: %s\n", greeting);
        remote_tcp_close(session);
        return -1;
    }
    return 0;
}

void remote_tcp_close(RemoteTcpSession *session) {
    if (session->fd >= 0) {
        char buf[256];
        if (tcp_write_line(session->fd, "BYE") == 0) {
            (void) tcp_read_line(session->fd, buf, sizeof(buf));
        }
        close(session->fd);
        session->fd = -1;
    }
}

int remote_tcp_exchange(RemoteTcpSession *session, const char *command, char *buf, size_t cap) {
    if (tcp_write_line(session->fd, command) != 0) {
        return -1;
    }
    if (tcp_read_line(session->fd, buf, cap) != 1) {
        return -1;
    }
    return 0;
}

int remote_tcp_send_line(RemoteTcpSession *session, const char *line) {
    if (session == NULL || session->fd < 0) {
        return -1;
    }
    return tcp_write_line(session->fd, line);
}

int remote_tcp_response_ok(const char *response) {
    return response != NULL && strncmp(response, REMOTE_TCP_GREETING_PREFIX, strlen(REMOTE_TCP_GREETING_PREFIX)) == 0;
}
