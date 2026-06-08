#include "weather_tcp.h"

#include "net_line.h"

#include <stdio.h>
#include <string.h>
#include <unistd.h>

int weather_tcp_open(WeatherTcpSession *session, const char *host, const char *port) {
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
        weather_tcp_close(session);
        return -1;
    }
    if (strncmp(greeting, WEATHER_TCP_GREETING_PREFIX, strlen(WEATHER_TCP_GREETING_PREFIX)) != 0) {
        fprintf(stderr, "Unexpected greeting: %s\n", greeting);
        weather_tcp_close(session);
        return -1;
    }
    return 0;
}

void weather_tcp_close(WeatherTcpSession *session) {
    if (session->fd >= 0) {
        char buf[256];
        if (tcp_write_line(session->fd, "BYE") == 0) {
            (void) tcp_read_line(session->fd, buf, sizeof(buf));
        }
        close(session->fd);
        session->fd = -1;
    }
}

int weather_tcp_exchange(WeatherTcpSession *session, const char *command,
                         char *buf, size_t cap) {
    if (tcp_write_line(session->fd, command) != 0) {
        return -1;
    }
    if (tcp_read_line(session->fd, buf, cap) != 1) {
        return -1;
    }
    return 0;
}

int weather_tcp_response_ok(const char *response) {
    return response != NULL && strncmp(response, WEATHER_TCP_OK, strlen(WEATHER_TCP_OK)) == 0;
}

int weather_tcp_bulk_import(WeatherTcpSession *session, const char *dataSourceId,
                            const char *csvPath, char *buf, size_t cap) {
    char command[512];
    char line[4096];
    FILE *f;

    snprintf(command, sizeof(command), "BULK_BEGIN|%s", dataSourceId);
    if (tcp_write_line(session->fd, command) != 0) {
        return -1;
    }

    f = fopen(csvPath, "r");
    if (f == NULL) {
        perror("fopen");
        return -1;
    }

    while (fgets(line, (int) sizeof(line), f) != NULL) {
        size_t len = strlen(line);
        while (len > 0 && (line[len - 1] == '\n' || line[len - 1] == '\r')) {
            line[--len] = '\0';
        }
        if (len == 0) {
            continue;
        }
        if (tcp_write_line(session->fd, line) != 0) {
            fclose(f);
            return -1;
        }
    }
    fclose(f);

    if (tcp_write_line(session->fd, "BULK_END") != 0) {
        return -1;
    }
    if (tcp_read_line(session->fd, buf, cap) != 1) {
        return -1;
    }
    return 0;
}
