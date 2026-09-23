/* US090 — UDP remote-access audit logging (stdout + file).
 * US091 — HTTP visualization (pages + JSON APIs) in the same process.
 */
#define _POSIX_C_SOURCE 200809L

#include <arpa/inet.h>
#include <errno.h>
#include <netinet/in.h>
#include <signal.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <sys/select.h>
#include <sys/socket.h>
#include <unistd.h>

#define DEFAULT_UDP_PORT 5000
#define DEFAULT_HTTP_PORT 8080
#define DEFAULT_LOG_FILE "remote_access.log"
#define MAX_DATAGRAM 2048
#define MAX_EVENTS 50
#define MAX_USERS 100
#define HTTP_REQ_BUF 2048
#define JSON_BUF 16384

static volatile sig_atomic_t g_running = 1;

typedef struct {
    char text[MAX_DATAGRAM];
} Event;

typedef struct {
    char username[128];
    char ip[64];
    char service[16];
    int port;
    int active;
} User;

static Event events[MAX_EVENTS];
static int event_count = 0;

static User users[MAX_USERS];
static int user_count = 0;

static void on_signal(int signo) {
    (void)signo;
    g_running = 0;
}

static int parse_port(const char *text) {
    char *end = NULL;
    const long value = strtol(text, &end, 10);

    if (end == text || *end != '\0' || value <= 0 || value > 65535) {
        return -1;
    }
    return (int)value;
}

static ssize_t send_all(const int fd, const char *buf, const size_t len) {
    size_t sent = 0;

    while (sent < len) {
        const ssize_t n = send(fd, buf + sent, len - sent, 0);
        if (n < 0) {
            if (errno == EINTR) {
                continue;
            }
            return -1;
        }
        if (n == 0) {
            break;
        }
        sent += (size_t)n;
    }
    return (ssize_t)sent;
}

static void trim_newline(char *text) {
    size_t len = strlen(text);
    while (len > 0 && (text[len - 1] == '\n' || text[len - 1] == '\r')) {
        text[--len] = '\0';
    }
}

static void add_event(const char *msg) {
    const int idx = event_count % MAX_EVENTS;
    snprintf(events[idx].text, sizeof(events[idx].text), "%s", msg);
    event_count++;
}

static void add_user(const char *username, const char *ip, const int port, const char *service) {
    for (int i = 0; i < user_count; i++) {
        if (strcmp(users[i].username, username) == 0) {
            users[i].active = 1;
            snprintf(users[i].ip, sizeof(users[i].ip), "%s", ip);
            users[i].port = port;
            snprintf(users[i].service, sizeof(users[i].service), "%s", service);
            return;
        }
    }

    if (user_count < MAX_USERS) {
        snprintf(users[user_count].username, sizeof(users[user_count].username), "%s", username);
        snprintf(users[user_count].ip, sizeof(users[user_count].ip), "%s", ip);
        users[user_count].port = port;
        snprintf(users[user_count].service, sizeof(users[user_count].service), "%s", service);
        users[user_count].active = 1;
        user_count++;
    }
}

static void remove_user(const char *username) {
    for (int i = 0; i < user_count; i++) {
        if (strcmp(users[i].username, username) == 0) {
            users[i].active = 0;
        }
    }
}

static int copy_field(const char **cursor, char *dest, size_t cap) {
    size_t i = 0;
    const char *p = *cursor;

    while (*p != '\0' && *p != ';' && i + 1 < cap) {
        dest[i++] = *p++;
    }
    dest[i] = '\0';
    if (*p != ';') {
        return 0;
    }
    *cursor = p + 1;
    return 1;
}

/* Wire format: timestamp;username;clientIp;clientPort;service;event (event may contain ';'). */
static int parse_wire_line(const char *line, char *username, size_t user_cap, char *ip, size_t ip_cap,
                           int *client_port, char *service, size_t svc_cap, char *event, size_t event_cap) {
    const char *p = line;
    char port_buf[16];
    char timestamp[64];

    username[0] = '\0';
    ip[0] = '\0';
    service[0] = '\0';
    event[0] = '\0';
    *client_port = 0;

    if (!copy_field(&p, timestamp, sizeof(timestamp))) {
        return 0; /* timestamp */
    }
    if (!copy_field(&p, username, user_cap)) {
        return 0;
    }
    if (!copy_field(&p, ip, ip_cap)) {
        return 0;
    }
    if (!copy_field(&p, port_buf, sizeof(port_buf))) {
        return 0;
    }
    *client_port = atoi(port_buf);
    if (!copy_field(&p, service, svc_cap)) {
        return 0;
    }

    snprintf(event, event_cap, "%s", p);
    return username[0] != '\0' && ip[0] != '\0' && service[0] != '\0' && event[0] != '\0';
}

static void process_log(const char *msg) {
    char username[128];
    char ip[64];
    char service[16];
    char event[MAX_DATAGRAM];
    int client_port = 0;

    if (!parse_wire_line(msg, username, sizeof(username), ip, sizeof(ip), &client_port,
                         service, sizeof(service), event, sizeof(event))) {
        return;
    }

    add_event(msg);

    if (strcmp(event, "LOGIN_SUCCESS") == 0) {
        add_user(username, ip, client_port, service);
    } else if (strcmp(event, "LOGOUT_SUCCESS") == 0 || strcmp(event, "DISCONNECT") == 0) {
        remove_user(username);
    }
}

static void log_datagram(FILE *log_fp, const char *payload, const struct sockaddr_in *sender) {
    char line[MAX_DATAGRAM + 128];
    char sender_ip[INET_ADDRSTRLEN];

    if (inet_ntop(AF_INET, &sender->sin_addr, sender_ip, sizeof(sender_ip)) == NULL) {
        snprintf(sender_ip, sizeof(sender_ip), "unknown");
    }

    snprintf(line, sizeof(line), "[%s:%u] %s\n", sender_ip, ntohs(sender->sin_port), payload);
    fputs(line, stdout);
    fflush(stdout);

    if (log_fp != NULL) {
        fputs(line, log_fp);
        fflush(log_fp);
    }

    process_log(payload);
}

static void json_escape(const char *src, char *dest, size_t cap) {
    size_t j = 0;

    for (size_t i = 0; src[i] != '\0' && j + 2 < cap; i++) {
        const char c = src[i];
        if (c == '"' || c == '\\') {
            if (j + 2 >= cap) {
                break;
            }
            dest[j++] = '\\';
            dest[j++] = c;
        } else if (c == '\n' || c == '\r') {
            dest[j++] = ' ';
        } else {
            dest[j++] = c;
        }
    }
    dest[j] = '\0';
}

static void build_events_json(char *out, const size_t cap) {
    size_t pos = 0;
    const int start = event_count > MAX_EVENTS ? event_count - MAX_EVENTS : 0;

    pos += (size_t)snprintf(out + pos, cap - pos, "[");

    for (int i = start; i < event_count; i++) {
        const int idx = i % MAX_EVENTS;
        char escaped[MAX_DATAGRAM * 2];

        json_escape(events[idx].text, escaped, sizeof(escaped));
        if (i > start) {
            pos += (size_t)snprintf(out + pos, cap - pos, ",");
        }
        pos += (size_t)snprintf(out + pos, cap - pos, "\"%s\"", escaped);
        if (pos >= cap - 2) {
            break;
        }
    }

    snprintf(out + pos, cap - pos, "]");
}

static void build_active_users_json(char *out, const size_t cap) {
    size_t pos = 0;
    int first = 1;

    pos += (size_t)snprintf(out + pos, cap - pos, "[");

    for (int i = 0; i < user_count; i++) {
        char user_esc[256];
        char ip_esc[128];
        char svc_esc[32];

        if (!users[i].active) {
            continue;
        }

        json_escape(users[i].username, user_esc, sizeof(user_esc));
        json_escape(users[i].ip, ip_esc, sizeof(ip_esc));
        json_escape(users[i].service, svc_esc, sizeof(svc_esc));

        if (!first) {
            pos += (size_t)snprintf(out + pos, cap - pos, ",");
        }
        pos += (size_t)snprintf(out + pos, cap - pos,
                                "{\"user\":\"%s\",\"ip\":\"%s\",\"port\":%d,\"service\":\"%s\"}",
                                user_esc, ip_esc, users[i].port, svc_esc);
        first = 0;
        if (pos >= cap - 4) {
            break;
        }
    }

    snprintf(out + pos, cap - pos, "]");
}

static void send_http_response(const int client, const char *body, const char *content_type) {
    char header[256];

    snprintf(header, sizeof(header),
             "HTTP/1.1 200 OK\r\n"
             "Content-Type: %s\r\n"
             "Connection: close\r\n"
             "\r\n",
             content_type);
    send_all(client, header, strlen(header));
    if (body != NULL) {
        send_all(client, body, strlen(body));
    }
}

static const char *route_path(const char *request) {
    if (strncmp(request, "GET ", 4) != 0) {
        return NULL;
    }
    const char *start = request + 4;
    const char *end = strchr(start, ' ');
    static char path[256];
    size_t len;

    if (end == NULL) {
        return NULL;
    }
    len = (size_t)(end - start);
    if (len >= sizeof(path)) {
        len = sizeof(path) - 1;
    }
    memcpy(path, start, len);
    path[len] = '\0';
    return path;
}

static void handle_http_client(const int client) {
    char request[HTTP_REQ_BUF];
    ssize_t received = 0;
    char body[JSON_BUF];
    const char *path;

    received = recv(client, request, sizeof(request) - 1, 0);
    if (received <= 0) {
        close(client);
        return;
    }
    request[received] = '\0';

    path = route_path(request);
    if (path == NULL) {
        send_http_response(client, "Unsupported request", "text/plain");
        close(client);
        return;
    }

    if (strcmp(path, "/api/events") == 0) {
        build_events_json(body, sizeof(body));
        send_http_response(client, body, "application/json");
    } else if (strcmp(path, "/api/active-users") == 0) {
        build_active_users_json(body, sizeof(body));
        send_http_response(client, body, "application/json");
    } else if (strcmp(path, "/events") == 0) {
        const char *html =
            "<!DOCTYPE html><html><head><title>Remote access events</title>"
            "<script>"
            "async function load(){"
            "const r=await fetch('/api/events');"
            "const rows=await r.json();"
            "document.getElementById('list').innerHTML=rows.map(e=>'<div>'+e+'</div>').join('');"
            "}"
            "setInterval(load,3000);"
            "</script></head><body onload='load()'>"
            "<h1>Latest remote access events</h1>"
            "<p><a href='/'>Home</a> | <a href='/active-users'>Active users</a></p>"
            "<div id='list'></div></body></html>";
        send_http_response(client, html, "text/html");
    } else if (strcmp(path, "/active-users") == 0) {
        const char *html =
            "<!DOCTYPE html><html><head><title>Active remote users</title>"
            "<script>"
            "async function load(){"
            "const r=await fetch('/api/active-users');"
            "const rows=await r.json();"
            "document.getElementById('list').innerHTML=rows.map(u=>"
            "'<div>'+u.user+' ('+u.service+') @ '+u.ip+':'+u.port+'</div>').join('');"
            "}"
            "setInterval(load,3000);"
            "</script></head><body onload='load()'>"
            "<h1>Active remote users</h1>"
            "<p><a href='/'>Home</a> | <a href='/events'>Events</a></p>"
            "<div id='list'></div></body></html>";
        send_http_response(client, html, "text/html");
    } else {
        const char *html =
            "<!DOCTYPE html><html><head><title>Remote access logging</title></head><body>"
            "<h1>Remote access logging server</h1>"
            "<ul>"
            "<li><a href='/events'>Latest events</a></li>"
            "<li><a href='/active-users'>Active users</a></li>"
            "</ul>"
            "</body></html>";
        send_http_response(client, html, "text/html");
    }

    close(client);
}

int main(int argc, char *argv[]) {
    int udp_port = DEFAULT_UDP_PORT;
    int http_port = DEFAULT_HTTP_PORT;
    const char *log_path = DEFAULT_LOG_FILE;
    FILE *log_fp = NULL;
    int udp_sock = -1;
    int http_sock = -1;
    int reuse = 1;
    struct sockaddr_in udp_addr;
    struct sockaddr_in http_addr;

    if (argc >= 2) {
        udp_port = parse_port(argv[1]);
        if (udp_port < 0) {
            fprintf(stderr, "Invalid UDP port: %s\n", argv[1]);
            return 1;
        }
    }
    if (argc >= 3) {
        log_path = argv[2];
    }
    if (argc >= 4) {
        http_port = parse_port(argv[3]);
        if (http_port < 0) {
            fprintf(stderr, "Invalid HTTP port: %s\n", argv[3]);
            return 1;
        }
    }

    signal(SIGINT, on_signal);
    signal(SIGTERM, on_signal);

    log_fp = fopen(log_path, "a");
    if (log_fp == NULL) {
        perror("fopen");
        return 1;
    }

    udp_sock = socket(AF_INET, SOCK_DGRAM, 0);
    if (udp_sock < 0) {
        perror("socket udp");
        fclose(log_fp);
        return 1;
    }

    http_sock = socket(AF_INET, SOCK_STREAM, 0);
    if (http_sock < 0) {
        perror("socket http");
        close(udp_sock);
        fclose(log_fp);
        return 1;
    }

    setsockopt(http_sock, SOL_SOCKET, SO_REUSEADDR, &reuse, sizeof(reuse));

    memset(&udp_addr, 0, sizeof(udp_addr));
    udp_addr.sin_family = AF_INET;
    udp_addr.sin_addr.s_addr = htonl(INADDR_ANY);
    udp_addr.sin_port = htons((uint16_t)udp_port);

    memset(&http_addr, 0, sizeof(http_addr));
    http_addr.sin_family = AF_INET;
    http_addr.sin_addr.s_addr = htonl(INADDR_ANY);
    http_addr.sin_port = htons((uint16_t)http_port);

    if (bind(udp_sock, (struct sockaddr *)&udp_addr, sizeof(udp_addr)) < 0) {
        perror("bind udp");
        close(http_sock);
        close(udp_sock);
        fclose(log_fp);
        return 1;
    }

    if (bind(http_sock, (struct sockaddr *)&http_addr, sizeof(http_addr)) < 0) {
        perror("bind http");
        close(http_sock);
        close(udp_sock);
        fclose(log_fp);
        return 1;
    }

    if (listen(http_sock, 16) < 0) {
        perror("listen");
        close(http_sock);
        close(udp_sock);
        fclose(log_fp);
        return 1;
    }

    printf("US090 logging_server listening on UDP %d (log file: %s)\n", udp_port, log_path);
    printf("US091 HTTP UI: http://localhost:%d\n", http_port);
    printf("Wire format: timestamp;username;clientIp;clientPort;service;event\n");
    fflush(stdout);

    while (g_running) {
        fd_set readfds;
        int max_fd;

        FD_ZERO(&readfds);
        FD_SET(udp_sock, &readfds);
        FD_SET(http_sock, &readfds);
        max_fd = udp_sock > http_sock ? udp_sock : http_sock;

        if (select(max_fd + 1, &readfds, NULL, NULL, NULL) < 0) {
            if (errno == EINTR) {
                continue;
            }
            perror("select");
            break;
        }

        if (FD_ISSET(udp_sock, &readfds)) {
            char buffer[MAX_DATAGRAM];
            struct sockaddr_in sender;
            socklen_t sender_len = sizeof(sender);
            ssize_t received = recvfrom(udp_sock, buffer, sizeof(buffer) - 1, 0,
                                        (struct sockaddr *)&sender, &sender_len);

            if (received < 0) {
                if (errno == EINTR) {
                    continue;
                }
                perror("recvfrom");
                break;
            }

            buffer[received] = '\0';
            trim_newline(buffer);
            log_datagram(log_fp, buffer, &sender);
        }

        if (FD_ISSET(http_sock, &readfds)) {
            const int client = accept(http_sock, NULL, NULL);
            if (client >= 0) {
                handle_http_client(client);
            } else if (errno != EINTR) {
                perror("accept");
            }
        }
    }

    close(http_sock);
    close(udp_sock);
    fclose(log_fp);
    printf("logging_server stopped.\n");
    return 0;
}
