#define _POSIX_C_SOURCE 200809L

#include <arpa/inet.h>
#include <netinet/in.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <sys/select.h>
#include <sys/socket.h>
#include <unistd.h>

#define UDP_PORT 5000
#define HTTP_PORT 8080

#define MAX_BUF 2048
#define MAX_EVENTS 50
#define MAX_USERS 100

// ======================
// DATA STRUCTURES
// ======================

typedef struct {
    char text[2048];
} Event;

typedef struct {
    char username[128];
    char ip[64];
    char service[16];
    int active;
} User;

static Event events[MAX_EVENTS];
static int event_count = 0;

static User users[MAX_USERS];
static int user_count = 0;

// ======================
// UTIL
// ======================

static void trim(char *s) {
    size_t n = strlen(s);
    while (n > 0 && (s[n-1] == '\n' || s[n-1] == '\r')) {
        s[--n] = 0;
    }
}

// ======================
// STATE UPDATE
// ======================

static void add_event(const char *msg) {
    int idx = event_count % MAX_EVENTS;
    snprintf(events[idx].text, sizeof(events[idx].text), "%s", msg);
    event_count++;
}

static void add_user(const char *u, const char *ip, const char *svc) {
    for (int i = 0; i < user_count; i++) {
        if (strcmp(users[i].username, u) == 0) {
            users[i].active = 1;
            snprintf(users[i].ip, sizeof(users[i].ip), "%s", ip);
            snprintf(users[i].service, sizeof(users[i].service), "%s", svc);
            return;
        }
    }

    if (user_count < MAX_USERS) {
        snprintf(users[user_count].username, sizeof(users[user_count].username), "%s", u);
        snprintf(users[user_count].ip, sizeof(users[user_count].ip), "%s", ip);
        snprintf(users[user_count].service, sizeof(users[user_count].service), "%s", svc);
        users[user_count].active = 1;
        user_count++;
    }
}

static void remove_user(const char *u) {
    for (int i = 0; i < user_count; i++) {
        if (strcmp(users[i].username, u) == 0) {
            users[i].active = 0;
        }
    }
}

// ======================
// PARSE LOG
// ======================
// timestamp;username;ip;port;service;event

static void process_log(char *msg) {
    char copy[MAX_BUF];
    snprintf(copy, sizeof(copy), "%s", msg);

    char *ts = strtok(copy, ";");
    char *user = strtok(NULL, ";");
    char *ip = strtok(NULL, ";");
    char *port = strtok(NULL, ";");
    char *svc = strtok(NULL, ";");
    char *event = strtok(NULL, ";");

    if (!user || !ip || !svc || !event) return;

    add_event(msg);

    if (strcmp(event, "LOGIN_SUCCESS") == 0) {
        add_user(user, ip, svc);
    }
    else if (strcmp(event, "LOGOUT_SUCCESS") == 0 ||
             strcmp(event, "DISCONNECT") == 0) {
        remove_user(user);
    }
}

// ======================
// HTTP RESPONSES
// ======================

static void send_http(int c, const char *body, const char *type) {
    char header[256];

    snprintf(header, sizeof(header),
        "HTTP/1.1 200 OK\r\n"
        "Content-Type: %s\r\n"
        "Connection: close\r\n"
        "\r\n",
        type
    );

    send(c, header, strlen(header), 0);
    send(c, body, strlen(body), 0);
}

static void build_events(char *out, size_t cap) {
    strcpy(out, "[");

    int start = (event_count > MAX_EVENTS) ? event_count - MAX_EVENTS : 0;

    for (int i = start; i < event_count; i++) {
        int idx = i % MAX_EVENTS;

        strncat(out, "\"", cap - strlen(out) - 1);
        strncat(out, events[idx].text, cap - strlen(out) - 1);
        strncat(out, "\"", cap - strlen(out) - 1);

        if (i < event_count - 1) strncat(out, ",", cap - strlen(out) - 1);
    }

    strncat(out, "]", cap - strlen(out) - 1);
}

static void build_active(char *out, size_t cap) {
    strcpy(out, "[");

    int first = 1;

    for (int i = 0; i < user_count; i++) {
        if (!users[i].active) continue;

        char tmp[256];
        snprintf(tmp, sizeof(tmp),
            "{\"user\":\"%s\",\"service\":\"%s\"}",
            users[i].username,
            users[i].service
        );

        if (!first) strncat(out, ",", cap - strlen(out) - 1);
        strncat(out, tmp, cap - strlen(out) - 1);
        first = 0;
    }

    strncat(out, "]", cap - strlen(out) - 1);
}

// ======================
// HTTP HANDLER
// ======================

static void handle_http(int client) {
    char req[1024];
    recv(client, req, sizeof(req)-1, 0);

    char buf[8192];

    if (strstr(req, "GET /events")) {
        build_events(buf, sizeof(buf));
        send_http(client, buf, "application/json");
    }
    else if (strstr(req, "GET /active")) {
        build_active(buf, sizeof(buf));
        send_http(client, buf, "application/json");
    }
    else {
        const char *html =
        "<html><head>"
        "<script>"
        "async function load(){"
        "let e=await fetch('/events');"
        "document.getElementById('e').innerHTML=(await e.json()).join('<br>');"
        "let a=await fetch('/active');"
        "document.getElementById('a').innerHTML=(await a.json()).map(u=>u.user+' ('+u.service+')').join('<br>');"
        "}"
        "setInterval(load,2000);"
        "</script></head>"
        "<body onload='load()'>"
        "<h2>Events</h2><div id='e'></div>"
        "<h2>Active Users</h2><div id='a'></div>"
        "</body></html>";

        send_http(client, html, "text/html");
    }

    close(client);
}

// ======================
// MAIN (SELECT LOOP)
// ======================

int main() {
    int udp_sock = socket(AF_INET, SOCK_DGRAM, 0);
    int http_sock = socket(AF_INET, SOCK_STREAM, 0);

    int opt = 1;
    setsockopt(http_sock, SOL_SOCKET, SO_REUSEADDR, &opt, sizeof(opt));

    struct sockaddr_in uaddr = {
        .sin_family = AF_INET,
        .sin_addr.s_addr = INADDR_ANY,
        .sin_port = htons(UDP_PORT)
    };

    struct sockaddr_in haddr = {
        .sin_family = AF_INET,
        .sin_addr.s_addr = INADDR_ANY,
        .sin_port = htons(HTTP_PORT)
    };

    bind(udp_sock, (struct sockaddr*)&uaddr, sizeof(uaddr));
    bind(http_sock, (struct sockaddr*)&haddr, sizeof(haddr));
    listen(http_sock, 10);

    printf("US90+US91 server running\n");
    printf("HTTP: http://localhost:%d\n", HTTP_PORT);

    while (1) {
        fd_set fds;
        FD_ZERO(&fds);

        FD_SET(udp_sock, &fds);
        FD_SET(http_sock, &fds);

        int maxfd = (udp_sock > http_sock) ? udp_sock : http_sock;

        select(maxfd + 1, &fds, NULL, NULL, NULL);

        // UDP event
        if (FD_ISSET(udp_sock, &fds)) {
            char buf[MAX_BUF];
            struct sockaddr_in s;
            socklen_t slen = sizeof(s);

            int r = recvfrom(udp_sock, buf, sizeof(buf)-1, 0,
                             (struct sockaddr*)&s, &slen);

            if (r > 0) {
                buf[r] = 0;
                trim(buf);
                process_log(buf);
                printf("[UDP] %s\n", buf);
            }
        }

        // HTTP event
        if (FD_ISSET(http_sock, &fds)) {
            int c = accept(http_sock, NULL, NULL);
            if (c >= 0) handle_http(c);
        }
    }
}