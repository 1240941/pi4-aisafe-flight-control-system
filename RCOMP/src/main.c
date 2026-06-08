#define _POSIX_C_SOURCE 200809L

#include "net_line.h"
#include "weather_tcp.h"

#include <stdio.h>
#include <stdlib.h>
#include <string.h>

#define LINE_BUF 8192
#define INPUT_BUF 512

static void trim_newline(char *s) {
    size_t n = strlen(s);
    while (n > 0 && (s[n - 1] == '\n' || s[n - 1] == '\r')) {
        s[--n] = '\0';
    }
}

static void read_line_stdin(const char *prompt, char *buf, size_t cap) {
    printf("%s", prompt);
    fflush(stdout);
    if (fgets(buf, (int) cap, stdin) == NULL) {
        buf[0] = '\0';
        return;
    }
    trim_newline(buf);
}

static void do_register(WeatherTcpSession *session) {
    char area[INPUT_BUF];
    char at[INPUT_BUF];
    char dir[INPUT_BUF];
    char speed[INPUT_BUF];
    char command[LINE_BUF];
    char response[LINE_BUF];

    read_line_stdin("Area code: ", area, sizeof(area));
    read_line_stdin("Observation (yyyy-MM-ddTHH:mm:ss): ", at, sizeof(at));
    read_line_stdin("Wind direction (deg): ", dir, sizeof(dir));
    read_line_stdin("Wind speed (m/s): ", speed, sizeof(speed));

    snprintf(command, sizeof(command), "REGISTER|%s|%s|%s|%s", area, at, dir, speed);
    if (weather_tcp_exchange(session, command, response, sizeof(response)) != 0) {
        printf("Connection error.\n");
        return;
    }
    printf("%s\n", response);
}

static void do_consult(WeatherTcpSession *session) {
    char area[INPUT_BUF];
    char day[INPUT_BUF];
    char command[LINE_BUF];
    char response[LINE_BUF];

    read_line_stdin("Area code: ", area, sizeof(area));
    read_line_stdin("Day (yyyy-MM-dd): ", day, sizeof(day));

    snprintf(command, sizeof(command), "CONSULT|%s|%s", area, day);
    if (weather_tcp_exchange(session, command, response, sizeof(response)) != 0) {
        printf("Connection error.\n");
        return;
    }
    printf("%s\n", response);
}

static void do_bulk_import(WeatherTcpSession *session) {
    char source[INPUT_BUF];
    char path[INPUT_BUF];
    char response[LINE_BUF];

    read_line_stdin("Data source id: ", source, sizeof(source));
    read_line_stdin("Local CSV path: ", path, sizeof(path));

    if (weather_tcp_bulk_import(session, source, path, response, sizeof(response)) != 0) {
        printf("Bulk import failed (I/O or connection).\n");
        return;
    }
    printf("%s\n", response);
}

int main(int argc, char **argv) {
    const char *host = argc > 1 ? argv[1] : "localhost";
    const char *port = argc > 2 ? argv[2] : "10100";
    WeatherTcpSession session;
    char email[INPUT_BUF];
    char password[INPUT_BUF];
    char command[LINE_BUF];
    char response[LINE_BUF];
    char option[INPUT_BUF];

    if (weather_tcp_open(&session, host, port) != 0) {
        return 1;
    }
    printf("Connected to %s:%s\n", host, port);

    read_line_stdin("Email: ", email, sizeof(email));
    read_line_stdin("Password: ", password, sizeof(password));

    snprintf(command, sizeof(command), "LOGIN|%s|%s", email, password);
    if (weather_tcp_exchange(&session, command, response, sizeof(response)) != 0) {
        printf("Connection error during login.\n");
        weather_tcp_close(&session);
        return 1;
    }
    if (!weather_tcp_response_ok(response)) {
        printf("Login failed: %s\n", response);
        weather_tcp_close(&session);
        return 1;
    }
    printf("Logged in.\n");

    for (;;) {
        printf("\n1 Register weather data\n");
        printf("2 Consult weather data\n");
        printf("3 Bulk import CSV file\n");
        printf("0 Logout\n");
        read_line_stdin("Option: ", option, sizeof(option));

        if (strcmp(option, "1") == 0) {
            do_register(&session);
        } else if (strcmp(option, "2") == 0) {
            do_consult(&session);
        } else if (strcmp(option, "3") == 0) {
            do_bulk_import(&session);
        } else if (strcmp(option, "0") == 0) {
            if (weather_tcp_exchange(&session, "LOGOUT", response, sizeof(response)) == 0) {
                printf("%s\n", response);
            }
            break;
        } else {
            printf("Invalid option.\n");
        }
    }

    weather_tcp_close(&session);
    return 0;
}
