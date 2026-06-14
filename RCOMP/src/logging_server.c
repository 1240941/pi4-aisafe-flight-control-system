/* US090 — Remote Accesses Logging Server (UDP datagram receiver).
 * US091 HTTP UI is not implemented here; see docs/us_091/readme.md.
 */
#define _POSIX_C_SOURCE 200809L

#include <arpa/inet.h>
#include <errno.h>
#include <netinet/in.h>
#include <signal.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <sys/socket.h>
#include <unistd.h>

#define DEFAULT_PORT 5000
#define DEFAULT_LOG_FILE "remote_access.log"
#define MAX_DATAGRAM 2048

static volatile sig_atomic_t g_running = 1;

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

static void trim_trailing_newline(char *text) {
    const size_t len = strlen(text);
    if (len > 0 && text[len - 1] == '\n') {
        text[len - 1] = '\0';
    }
}

static void log_datagram(FILE *log_fp, const char *payload,
                         const struct sockaddr_in *sender) {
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
}

int main(int argc, char *argv[]) {
    int port = DEFAULT_PORT;
    const char *log_path = DEFAULT_LOG_FILE;
    FILE *log_fp = NULL;
    int sock = -1;
    struct sockaddr_in bind_addr;

    if (argc >= 2) {
        port = parse_port(argv[1]);
        if (port < 0) {
            fprintf(stderr, "Invalid UDP port: %s\n", argv[1]);
            return 1;
        }
    }
    if (argc >= 3) {
        log_path = argv[2];
    }

    signal(SIGINT, on_signal);
    signal(SIGTERM, on_signal);

    log_fp = fopen(log_path, "a");
    if (log_fp == NULL) {
        perror("fopen");
        return 1;
    }

    sock = socket(AF_INET, SOCK_DGRAM, 0);
    if (sock < 0) {
        perror("socket");
        fclose(log_fp);
        return 1;
    }

    memset(&bind_addr, 0, sizeof(bind_addr));
    bind_addr.sin_family = AF_INET;
    bind_addr.sin_addr.s_addr = htonl(INADDR_ANY);
    bind_addr.sin_port = htons((uint16_t)port);

    if (bind(sock, (struct sockaddr *)&bind_addr, sizeof(bind_addr)) < 0) {
        perror("bind");
        close(sock);
        fclose(log_fp);
        return 1;
    }

    printf("US090 logging_server listening on UDP %d (log file: %s)\n", port, log_path);
    printf("Wire format: timestamp;username;clientIp;clientPort;service;event\n");
    fflush(stdout);

    while (g_running) {
        char buffer[MAX_DATAGRAM];
        struct sockaddr_in sender;
        socklen_t sender_len = sizeof(sender);
        ssize_t received = recvfrom(sock, buffer, sizeof(buffer) - 1, 0,
                                    (struct sockaddr *)&sender, &sender_len);

        if (received < 0) {
            if (errno == EINTR) {
                continue;
            }
            perror("recvfrom");
            break;
        }

        buffer[received] = '\0';
        trim_trailing_newline(buffer);
        log_datagram(log_fp, buffer, &sender);
    }

    close(sock);
    fclose(log_fp);
    printf("logging_server stopped.\n");
    return 0;
}
