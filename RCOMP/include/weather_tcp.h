#ifndef RCOMP_WEATHER_TCP_H
#define RCOMP_WEATHER_TCP_H

#include <stddef.h>

#define WEATHER_TCP_GREETING_PREFIX "OK|"
#define WEATHER_TCP_OK "OK"
#define WEATHER_TCP_ERR "ERR"

typedef struct {
    int fd;
    char host[256];
    char port[16];
} WeatherTcpSession;

int weather_tcp_open(WeatherTcpSession *session, const char *host, const char *port);
void weather_tcp_close(WeatherTcpSession *session);

/** Send one command line and read one response line into buf (size cap). Returns 0 ok, -1 error. */
int weather_tcp_exchange(WeatherTcpSession *session, const char *command, char *buf, size_t cap);

int weather_tcp_response_ok(const char *response);

/** BULK_BEGIN + file lines + BULK_END; response in buf. */
int weather_tcp_bulk_import(WeatherTcpSession *session, const char *dataSourceId,
                            const char *csvPath, char *buf, size_t cap);

#endif
