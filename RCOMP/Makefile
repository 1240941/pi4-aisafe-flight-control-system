# RCOMP Sprint 3 — C TCP/UDP clients (Berkeley sockets).
# US044 weather_client + US078 atcc_client + US086 pilot_client + US090 logging_server implemented; US091 TODO.

CC = gcc
CFLAGS = -Wall -Wextra -std=c11 -O2 -D_POSIX_C_SOURCE=200809L -Iinclude

COMMON_SRC = src/net_line.c src/remote_tcp.c src/protocol.c src/client_ui.c

all: weather_client pilot_client logging_server

weather_client: src/main.c $(COMMON_SRC)
	$(CC) $(CFLAGS) -o $@ src/main.c $(COMMON_SRC)

pilot_client: src/pilot_main.c $(COMMON_SRC)
	$(CC) $(CFLAGS) -o $@ src/pilot_main.c $(COMMON_SRC)

atcc_client: src/atcc_main.c $(COMMON_SRC)
	$(CC) $(CFLAGS) -o $@ src/atcc_main.c $(COMMON_SRC)

logging_server: src/logging_server.c
	$(CC) $(CFLAGS) -o $@ src/logging_server.c

clean:
	rm -f weather_client atcc_client pilot_client logging_server src/*.o

.PHONY: all clean atcc_client pilot_client logging_server
