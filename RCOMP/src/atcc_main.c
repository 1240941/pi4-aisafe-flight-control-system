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

static int require_login(void) {
    if (!g_logged_in) {
        ui_print_auth_required();
        return 0;
    }
    return 1;
}

static void print_response(RemoteTcpSession *session, const char *command) {
    char response[LINE_BUF];
    if (remote_tcp_exchange(session, command, response, sizeof(response)) != 0) {
        printf("Connection error.\n");
        return;
    }
    printf("%s\n", response);
}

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
    if (!require_login()) {
        return;
    }
    print_response(session, "LIST_PILOT_ROSTER");
}

static void do_add_pilot(RemoteTcpSession *session) {
    char email[INPUT_BUF];
    char name[INPUT_BUF];
    char phone[INPUT_BUF];
    char security[INPUT_BUF];
    char skills[INPUT_BUF];
    char position[INPUT_BUF];
    char models[INPUT_BUF];
    char command[LINE_BUF];

    if (!require_login()) {
        return;
    }

    ui_read_line("Pilot email: ", email, sizeof(email));
    ui_read_line("Full name: ", name, sizeof(name));
    ui_read_line("Phone: ", phone, sizeof(phone));
    ui_read_line("Security clearance expiry (yyyy-MM-dd): ", security, sizeof(security));
    ui_read_line("Skills assessment date (yyyy-MM-dd): ", skills, sizeof(skills));
    ui_read_line("Position: ", position, sizeof(position));
    ui_read_line("Certified models (comma-separated): ", models, sizeof(models));

    snprintf(command, sizeof(command), "ADD_PILOT;%s;%s;%s;%s;%s;%s;%s",
             email, name, phone, security, skills, position, models);
    print_response(session, command);
}

static void do_deactivate_pilot(RemoteTcpSession *session) {
    char email[INPUT_BUF];
    char command[LINE_BUF];

    if (!require_login()) {
        return;
    }

    ui_read_line("Pilot email: ", email, sizeof(email));
    snprintf(command, sizeof(command), "DEACTIVATE_PILOT;%s", email);
    print_response(session, command);
}

static void do_list_fleet(RemoteTcpSession *session) {
    char option[INPUT_BUF];
    char value[INPUT_BUF];
    char command[LINE_BUF];

    if (!require_login()) {
        return;
    }

    printf("  1 Entire fleet\n");
    printf("  2 By model\n");
    printf("  3 By maker\n");
    printf("  4 By capacity\n");
    printf("  5 By age (years)\n");
    ui_read_line("Fleet list option: ", option, sizeof(option));

    if (strcmp(option, "1") == 0) {
        print_response(session, "LIST_FLEET");
    } else if (strcmp(option, "2") == 0) {
        ui_read_line("Model name: ", value, sizeof(value));
        snprintf(command, sizeof(command), "LIST_FLEET;model;%s", value);
        print_response(session, command);
    } else if (strcmp(option, "3") == 0) {
        ui_read_line("Manufacturer name: ", value, sizeof(value));
        snprintf(command, sizeof(command), "LIST_FLEET;maker;%s", value);
        print_response(session, command);
    } else if (strcmp(option, "4") == 0) {
        ui_read_line("Passenger capacity (exact): ", value, sizeof(value));
        snprintf(command, sizeof(command), "LIST_FLEET;capacity;%s", value);
        print_response(session, command);
    } else if (strcmp(option, "5") == 0) {
        ui_read_line("Aircraft age (whole years): ", value, sizeof(value));
        snprintf(command, sizeof(command), "LIST_FLEET;age;%s", value);
        print_response(session, command);
    } else {
        printf("Invalid option.\n");
    }
}

static void do_add_aircraft(RemoteTcpSession *session) {
    char registration[INPUT_BUF];
    char model[INPUT_BUF];
    char maker[INPUT_BUF];
    char manufacture[INPUT_BUF];
    char status[INPUT_BUF];
    char country[INPUT_BUF];
    char engine_model[INPUT_BUF];
    char engine_maker[INPUT_BUF];
    char economy[INPUT_BUF];
    char business[INPUT_BUF];
    char first[INPUT_BUF];
    char command[LINE_BUF];

    if (!require_login()) {
        return;
    }

    ui_read_line("Registration: ", registration, sizeof(registration));
    ui_read_line("Model name: ", model, sizeof(model));
    ui_read_line("Manufacturer: ", maker, sizeof(maker));
    ui_read_line("Manufacture date (yyyy-MM-dd): ", manufacture, sizeof(manufacture));
    ui_read_line("Operational status (ACTIVE/MAINTENANCE/RETIRED): ", status, sizeof(status));
    ui_read_line("Country ISO (2 letters): ", country, sizeof(country));
    ui_read_line("Engine model: ", engine_model, sizeof(engine_model));
    ui_read_line("Engine manufacturer: ", engine_maker, sizeof(engine_maker));
    ui_read_line("Economy seats: ", economy, sizeof(economy));
    ui_read_line("Business seats: ", business, sizeof(business));
    ui_read_line("First class seats: ", first, sizeof(first));

    snprintf(command, sizeof(command),
             "ADD_AIRCRAFT;%s;%s;%s;%s;%s;%s;%s;%s;%s;%s;%s",
             registration, model, maker, manufacture, status, country,
             engine_model, engine_maker, economy, business, first);
    print_response(session, command);
}

static void do_decommission_aircraft(RemoteTcpSession *session) {
    char registration[INPUT_BUF];
    char command[LINE_BUF];

    if (!require_login()) {
        return;
    }

    ui_read_line("Registration: ", registration, sizeof(registration));
    snprintf(command, sizeof(command), "DECOMMISSION_AIRCRAFT;%s", registration);
    print_response(session, command);
}

static void do_create_route(RemoteTcpSession *session) {
    char route_name[INPUT_BUF];
    char dep_iata[INPUT_BUF];
    char dep_icao[INPUT_BUF];
    char arr_iata[INPUT_BUF];
    char arr_icao[INPUT_BUF];
    char command[LINE_BUF];

    if (!require_login()) {
        return;
    }

    ui_read_line("Route name: ", route_name, sizeof(route_name));
    ui_read_line("Departure IATA: ", dep_iata, sizeof(dep_iata));
    ui_read_line("Departure ICAO: ", dep_icao, sizeof(dep_icao));
    ui_read_line("Arrival IATA: ", arr_iata, sizeof(arr_iata));
    ui_read_line("Arrival ICAO: ", arr_icao, sizeof(arr_icao));

    snprintf(command, sizeof(command), "CREATE_ROUTE;%s;%s;%s;%s;%s",
             route_name, dep_iata, dep_icao, arr_iata, arr_icao);
    print_response(session, command);
}

static void do_deactivate_route(RemoteTcpSession *session) {
    char route_name[INPUT_BUF];
    char effective_date[INPUT_BUF];
    char command[LINE_BUF];

    if (!require_login()) {
        return;
    }

    ui_read_line("Route name: ", route_name, sizeof(route_name));
    ui_read_line("Effective date (yyyy-MM-dd): ", effective_date, sizeof(effective_date));

    snprintf(command, sizeof(command), "DEACTIVATE_ROUTE;%s;%s", route_name, effective_date);
    print_response(session, command);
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
        printf("3 Add pilot\n");
        printf("4 Deactivate pilot\n");
        printf("5 List fleet\n");
        printf("6 Add aircraft\n");
        printf("7 Decommission aircraft\n");
        printf("8 Create route\n");
        printf("9 Deactivate route\n");
        printf("10 Logout\n");
        printf("0 Exit\n");
        ui_read_line("Option: ", option, sizeof(option));

        if (strcmp(option, "1") == 0) {
            do_login(&session);
        } else if (strcmp(option, "2") == 0) {
            do_list_pilot_roster(&session);
        } else if (strcmp(option, "3") == 0) {
            do_add_pilot(&session);
        } else if (strcmp(option, "4") == 0) {
            do_deactivate_pilot(&session);
        } else if (strcmp(option, "5") == 0) {
            do_list_fleet(&session);
        } else if (strcmp(option, "6") == 0) {
            do_add_aircraft(&session);
        } else if (strcmp(option, "7") == 0) {
            do_decommission_aircraft(&session);
        } else if (strcmp(option, "8") == 0) {
            do_create_route(&session);
        } else if (strcmp(option, "9") == 0) {
            do_deactivate_route(&session);
        } else if (strcmp(option, "10") == 0) {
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
