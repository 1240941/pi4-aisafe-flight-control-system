#define _POSIX_C_SOURCE 200809L

#include "client_ui.h"
#include "protocol.h"
#include "remote_tcp.h"

#include <stdio.h>
#include <stdlib.h>
#include <string.h>

#define LINE_BUF 8192
#define INPUT_BUF 512
#define FILE_BUF 65536

static int g_logged_in = 0;

static int do_login(RemoteTcpSession *session) {
    char email[INPUT_BUF];
    char password[INPUT_BUF];
    char command[LINE_BUF];
    char response[LINE_BUF];

    ui_read_line("Email: ", email, sizeof(email));
    ui_read_line("Password: ", password, sizeof(password));

    snprintf(command, sizeof(command), "LOGIN;%s;%s", email, password);
    if (remote_tcp_exchange(session, command, response, sizeof(response)) != 0) {
        printf("Unable to connect.\n");
        return -1;
    }
    printf("%s\n", response);
    if (protocol_is_auth_failed(response)) {
        return -1;
    }
    if (!protocol_is_success(response)) {
        return -1;
    }
    g_logged_in = 1;
    return 0;
}

static void do_add_weather(RemoteTcpSession *session) {
    char designator[INPUT_BUF];
    char weather_id[INPUT_BUF];
    char command[LINE_BUF];
    char response[LINE_BUF];

    if (!g_logged_in) {
        ui_print_auth_required();
        return;
    }

    ui_read_line("Flight designator: ", designator, sizeof(designator));
    ui_read_line("Weather data id: ", weather_id, sizeof(weather_id));

    snprintf(command, sizeof(command), "ADD_WEATHER;%s;%s", designator, weather_id);
    if (remote_tcp_exchange(session, command, response, sizeof(response)) != 0) {
        printf("Connection error.\n");
        return;
    }
    printf("%s\n", response);
}

static int read_local_file(const char *path, char *buf, size_t cap) {
    FILE *f = fopen(path, "r");
    size_t n = 0;
    int c;

    if (f == NULL) {
        return -1;
    }
    while ((c = fgetc(f)) != EOF) {
        if (n + 1 >= cap) {
            fclose(f);
            return -1;
        }
        buf[n++] = (char) c;
    }
    buf[n] = '\0';
    fclose(f);
    return (int) n;
}

static void do_import_flight_plan(RemoteTcpSession *session) {
    char path[INPUT_BUF];
    char file_buf[FILE_BUF];
    char response[LINE_BUF];
    char *line_start;
    char *line_end;

    if (!g_logged_in) {
        ui_print_auth_required();
        return;
    }

    ui_read_line(".flight file path: ", path, sizeof(path));
    if (read_local_file(path, file_buf, sizeof(file_buf)) < 0) {
        printf("Unable to read file: %s\n", path);
        return;
    }

    if (remote_tcp_send_line(session, "IMPORT_FLIGHT_PLAN") != 0) {
        printf("Connection error.\n");
        return;
    }

    line_start = file_buf;
    while (line_start != NULL && *line_start != '\0') {
        line_end = strchr(line_start, '\n');
        if (line_end != NULL) {
            *line_end = '\0';
        }
        if (remote_tcp_send_line(session, line_start) != 0) {
            printf("Connection error while sending plan.\n");
            return;
        }
        if (line_end == NULL) {
            break;
        }
        line_start = line_end + 1;
    }

    if (remote_tcp_exchange(session, "IMPORT_FLIGHT_PLAN_END", response, sizeof(response)) != 0) {
        printf("Connection error.\n");
        return;
    }
    printf("%s\n", response);
}

static void do_validate_flight_plan(RemoteTcpSession *session) {
    char designator[INPUT_BUF];
    char command[LINE_BUF];
    char response[LINE_BUF];

    if (!g_logged_in) {
        ui_print_auth_required();
        return;
    }

    ui_read_line("Flight designator: ", designator, sizeof(designator));
    snprintf(command, sizeof(command), "VALIDATE;%s", designator);
    if (remote_tcp_exchange(session, command, response, sizeof(response)) != 0) {
        printf("Connection error.\n");
        return;
    }
    printf("%s\n", response);
}

static void do_register_flight_plan(RemoteTcpSession *session) {
    char route[INPUT_BUF];
    char designator[INPUT_BUF];
    char aircraft[INPUT_BUF];
    char departure[INPUT_BUF];
    char fuel[INPUT_BUF];
    char pilot[INPUT_BUF];
    char command[LINE_BUF];
    char response[LINE_BUF];

    if (!g_logged_in) {
        ui_print_auth_required();
        return;
    }

    ui_read_line("Route name: ", route, sizeof(route));
    ui_read_line("Flight designator: ", designator, sizeof(designator));
    ui_read_line("Aircraft registration: ", aircraft, sizeof(aircraft));
    ui_read_line("Departure (yyyy-MM-ddTHH:mm): ", departure, sizeof(departure));
    ui_read_line("Fuel load (kg): ", fuel, sizeof(fuel));
    ui_read_line("Assigned pilot email: ", pilot, sizeof(pilot));

    snprintf(command, sizeof(command), "REGISTER_FLIGHT_PLAN;%s;%s;%s;%s;%s;%s",
             route, designator, aircraft, departure, fuel, pilot);
    if (remote_tcp_exchange(session, command, response, sizeof(response)) != 0) {
        printf("Connection error.\n");
        return;
    }
    printf("%s\n", response);
}

static void do_list_command(RemoteTcpSession *session, const char *command) {
    char response[LINE_BUF];

    if (!g_logged_in) {
        ui_print_auth_required();
        return;
    }

    if (remote_tcp_exchange(session, command, response, sizeof(response)) != 0) {
        printf("Connection error.\n");
        return;
    }
    printf("%s\n", response);
}

static void do_consult_weather(RemoteTcpSession *session) {
    char area[INPUT_BUF];
    char day[INPUT_BUF];
    char command[LINE_BUF];
    char response[LINE_BUF];

    if (!g_logged_in) {
        ui_print_auth_required();
        return;
    }

    ui_read_line("Area code: ", area, sizeof(area));
    ui_read_line("Day (yyyy-MM-dd): ", day, sizeof(day));

    snprintf(command, sizeof(command), "CONSULT_WEATHER;%s;%s", area, day);
    if (remote_tcp_exchange(session, command, response, sizeof(response)) != 0) {
        printf("Connection error.\n");
        return;
    }
    printf("%s\n", response);
}

static void do_logout(RemoteTcpSession *session) {
    char response[LINE_BUF];
    if (remote_tcp_exchange(session, "LOGOUT", response, sizeof(response)) == 0) {
        printf("%s\n", response);
    }
    g_logged_in = 0;
}

int main(int argc, char **argv) {
    const char *host = argc > 1 ? argv[1] : "127.0.0.1";
    const char *port = argc > 2 ? argv[2] : "9000";
    RemoteTcpSession session;
    char option[INPUT_BUF];

    if (remote_tcp_open(&session, host, port) != 0) {
        return 1;
    }

    for (;;) {
        printf("\n=== Pilot (US086) ===\n");
        printf("1 Login\n");
        printf("2 Add weather to my flight plan\n");
        printf("3 Import flight plan (.flight)\n");
        printf("4 Validate flight plan\n");
        printf("5 Register flight plan\n");
        printf("6 List registered flight plans\n");
        printf("7 List imported flight plans\n");
        printf("8 Consult weather data\n");
        printf("9 Logout\n");
        printf("0 Exit\n");
        ui_read_line("Option: ", option, sizeof(option));

        if (strcmp(option, "1") == 0) {
            do_login(&session);
        } else if (strcmp(option, "2") == 0) {
            do_add_weather(&session);
        } else if (strcmp(option, "3") == 0) {
            do_import_flight_plan(&session);
        } else if (strcmp(option, "4") == 0) {
            do_validate_flight_plan(&session);
        } else if (strcmp(option, "5") == 0) {
            do_register_flight_plan(&session);
        } else if (strcmp(option, "6") == 0) {
            do_list_command(&session, "LIST_REGISTERED");
        } else if (strcmp(option, "7") == 0) {
            do_list_command(&session, "LIST_IMPORTED");
        } else if (strcmp(option, "8") == 0) {
            do_consult_weather(&session);
        } else if (strcmp(option, "9") == 0) {
            do_logout(&session);
        } else if (strcmp(option, "0") == 0) {
            break;
        } else {
            printf("Invalid option.\n");
        }
    }

    remote_tcp_close(&session);
    return 0;
}
