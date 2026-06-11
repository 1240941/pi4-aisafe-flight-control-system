#include "sim_weather_service.h"

#include "sim_config.h"

#include <netdb.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <sys/socket.h>
#include <unistd.h>

static int weather_tcp_connect(const char *host, const char *port) {
    struct addrinfo hints;
    struct addrinfo *res = NULL;
    int fd = -1;
    int err;

    memset(&hints, 0, sizeof(hints));
    hints.ai_family = AF_UNSPEC;
    hints.ai_socktype = SOCK_STREAM;

    err = getaddrinfo(host, port, &hints, &res);
    if (err != 0) {
        fprintf(stderr, "weather getaddrinfo: %s\n", gai_strerror(err));
        return -1;
    }

    for (struct addrinfo *p = res; p != NULL; p = p->ai_next) {
        fd = socket(p->ai_family, p->ai_socktype, p->ai_protocol);
        if (fd < 0) {
            continue;
        }
        if (connect(fd, p->ai_addr, p->ai_addrlen) == 0) {
            break;
        }
        close(fd);
        fd = -1;
    }

    freeaddrinfo(res);
    if (fd < 0) {
        perror("weather connect");
    }
    return fd;
}

static int weather_read_line(int fd, char *buf, size_t cap) {
    size_t i = 0;

    if (cap == 0) {
        return -1;
    }

    while (i + 1 < cap) {
        char c;
        ssize_t n = read(fd, &c, 1);
        if (n == 0) {
            if (i == 0) {
                return 0;
            }
            break;
        }
        if (n < 0) {
            return -1;
        }
        if (c == '\n') {
            break;
        }
        if (c != '\r') {
            buf[i++] = c;
        }
    }
    buf[i] = '\0';
    return 1;
}

static int weather_write_line(int fd, const char *line) {
    size_t len = strlen(line);
    if (write(fd, line, len) != (ssize_t)len) {
        return -1;
    }
    if (write(fd, "\n", 1) != 1) {
        return -1;
    }
    return 0;
}

static int weather_exchange(SimWeatherSession *session, const char *command, char *buf, size_t cap) {
    if (session == NULL || session->fd < 0) {
        return -1;
    }
    if (weather_write_line(session->fd, command) != 0) {
        return -1;
    }
    if (weather_read_line(session->fd, buf, cap) != 1) {
        return -1;
    }
    return 0;
}

static int weather_response_ok(const char *response) {
    return response != NULL && strncmp(response, "OK", 2) == 0;
}

static const char *weather_payload(const char *response) {
    const char *sep;
    if (response == NULL) {
        return NULL;
    }
    sep = strchr(response, '|');
    if (sep == NULL) {
        return NULL;
    }
    return sep + 1;
}

static int weather_parse_consult_row(const char *payload, int step_index, SimEnvironmentData *out) {
    char *work;
    char *token;
    char *save = NULL;
    int count = 0;
    int row = 0;
    int target = 0;
    int field = 0;
    char area[32] = "";
    double direction = WEATHER_WIND_DIRECTION_DEFAULT_DEG;
    double speed = WEATHER_WIND_SPEED_DEFAULT_MPS;

    if (payload == NULL || out == NULL) {
        return -1;
    }

    work = strdup(payload);
    if (work == NULL) {
        return -1;
    }

    token = strtok_r(work, ";", &save);
    while (token != NULL) {
        if (strncmp(token, "count=", 6) == 0) {
            count = atoi(token + 6);
        } else {
            switch (field % 4) {
                case 0:
                    strncpy(area, token, sizeof(area) - 1);
                    area[sizeof(area) - 1] = '\0';
                    break;
                case 1:
                    break;
                case 2:
                    direction = atof(token);
                    break;
                case 3:
                    speed = atof(token);
                    if (count > 0) {
                        target = step_index % count;
                        if (row == target) {
                            out->wind_direction_deg = direction;
                            out->wind_speed_mps = speed;
                            strncpy(out->area_code, area, sizeof(out->area_code) - 1);
                            out->area_code[sizeof(out->area_code) - 1] = '\0';
                            out->valid = 1;
                            free(work);
                            return 0;
                        }
                        row++;
                    }
                    break;
                default:
                    break;
            }
            field++;
        }
        token = strtok_r(NULL, ";", &save);
    }

    free(work);
    if (count <= 0) {
        return -1;
    }
    return -1;
}

int sim_weather_session_open(SimWeatherSession *session, const char *host, const char *port, const char *email, const char *password) {
    char greeting[512];
    char response[4096];
    char command[512];

    if (session == NULL || host == NULL || port == NULL) {
        return -1;
    }

    memset(session, 0, sizeof(*session));
    session->fd = weather_tcp_connect(host, port);
    if (session->fd < 0) {
        return -1;
    }

    if (weather_read_line(session->fd, greeting, sizeof(greeting)) != 1) {
        fprintf(stderr, "weather: failed to read greeting.\n");
        sim_weather_session_close(session);
        return -1;
    }
    if (strncmp(greeting, "OK|", 3) != 0) {
        fprintf(stderr, "weather: unexpected greeting: %s\n", greeting);
        sim_weather_session_close(session);
        return -1;
    }

    if (email == NULL || password == NULL || email[0] == '\0' || password[0] == '\0') {
        sim_weather_session_close(session);
        return -1;
    }

    snprintf(command, sizeof(command), "LOGIN|%s|%s", email, password);
    if (weather_exchange(session, command, response, sizeof(response)) != 0) {
        sim_weather_session_close(session);
        return -1;
    }
    if (!weather_response_ok(response)) {
        fprintf(stderr, "weather: login failed: %s\n", response);
        sim_weather_session_close(session);
        return -1;
    }
    session->logged_in = 1;
    return 0;
}

void sim_weather_session_close(SimWeatherSession *session) {
    char buf[256];

    if (session == NULL) {
        return;
    }
    if (session->fd >= 0) {
        if (session->logged_in) {
            (void)weather_exchange(session, "BYE", buf, sizeof(buf));
        }
        close(session->fd);
        session->fd = -1;
    }
    session->logged_in = 0;
}

int sim_weather_fetch_wind(SimWeatherSession *session, const char *area_code, const char *day_yyyy_mm_dd, int step_index, SimEnvironmentData *out) {
    char command[256];
    char response[4096];
    const char *payload;

    if (session == NULL || !session->logged_in || area_code == NULL || day_yyyy_mm_dd == NULL || out == NULL) {
        return -1;
    }

    memset(out, 0, sizeof(*out));
    snprintf(command, sizeof(command), "CONSULT|%s|%s", area_code, day_yyyy_mm_dd);
    if (weather_exchange(session, command, response, sizeof(response)) != 0) {
        return -1;
    }
    if (!weather_response_ok(response)) {
        fprintf(stderr, "weather: consult failed: %s\n", response);
        return -1;
    }

    payload = weather_payload(response);
    if (payload == NULL || weather_parse_consult_row(payload, step_index, out) != 0) {
        return -1;
    }

    out->step_index = step_index;
    return 0;
}
