#define _POSIX_C_SOURCE 200809L

#include "client_ui.h"
#include "protocol.h"
#include "remote_tcp.h"

#include <stdio.h>
#include <stdlib.h>
#include <string.h>

#define LINE_BUF 8192
#define INPUT_BUF 512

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

static void do_list_pilot_roster(RemoteTcpSession *session) {
    char response[LINE_BUF];

    if (!g_logged_in) {
        ui_print_auth_required();
        return;
    }

    if (remote_tcp_exchange(session, "LIST_PILOT_ROSTER", response, sizeof(response)) != 0) {
        printf("Connection error.\n");
        return;
    }
    printf("%s\n", response);
}

static void do_deactivate_route(RemoteTcpSession *session) {
    char route_name[INPUT_BUF];
    char effective_date[INPUT_BUF];
    char command[LINE_BUF];
    char response[LINE_BUF];

    if (!g_logged_in) {
        ui_print_auth_required();
        return;
    }

    ui_read_line("Route name: ", route_name, sizeof(route_name));
    ui_read_line("Effective date (yyyy-MM-dd): ", effective_date, sizeof(effective_date));

    snprintf(command, sizeof(command), "DEACTIVATE_ROUTE;%s;%s", route_name, effective_date);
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
        printf("\n=== ATCC (US078) ===\n");
        printf("1 Login\n");
        printf("2 List pilot roster\n");
        printf("3 Deactivate route\n");
        printf("5 Logout\n");
        printf("0 Exit\n");
        ui_read_line("Option: ", option, sizeof(option));

        if (strcmp(option, "1") == 0) {
            do_login(&session);
        } else if (strcmp(option, "2") == 0) {
            do_list_pilot_roster(&session);
        } else if (strcmp(option, "3") == 0) {
            do_deactivate_route(&session);
        } else if (strcmp(option, "5") == 0) {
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
