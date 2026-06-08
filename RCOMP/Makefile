# RCOMP US44 — Weather Person TCP client (C / Berkeley sockets).
# Build on Linux, macOS, or WSL (not native Windows without a POSIX socket layer).

CC = gcc
CFLAGS = -Wall -Wextra -std=c11 -O2 -D_POSIX_C_SOURCE=200809L -Iinclude

SRC = src/main.c src/net_line.c src/weather_tcp.c
OBJ = $(SRC:.c=.o)
TARGET = weather_client

all: $(TARGET)

$(TARGET): $(OBJ)
	$(CC) $(CFLAGS) -o $(TARGET) $(OBJ)

src/%.o: src/%.c
	$(CC) $(CFLAGS) -c -o $@ $<

clean:
	rm -f $(OBJ) $(TARGET)

.PHONY: all clean
