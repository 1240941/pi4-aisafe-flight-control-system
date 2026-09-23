# POSIX build (Linux / macOS / WSL). On Windows use WSL in this directory.
CC = gcc
CFLAGS = -Wall -Wextra -std=c11 -O2 -D_POSIX_C_SOURCE=200809L

TARGET = simulator

OBJS = sim_main.o sim_run.o sim_child.o sim_child_signal.o sim_ui.o sim_pipe.o sim_signal.o \
	sim_safety.o sim_report.o flight_physics.o load_flight_plan_json.o

all: $(TARGET)

$(TARGET): $(OBJS)
	$(CC) $(CFLAGS) -o $(TARGET) $(OBJS) -lm

sim_main.o: sim_main.c flight_simulator.h
sim_run.o: sim_run.c sim_report.h sim_safety.h sim_config.h flight_simulator.h
sim_safety.o: sim_safety.c sim_safety.h sim_config.h flight_simulator.h
sim_report.o: sim_report.c sim_report.h sim_config.h sim_safety.h flight_simulator.h
sim_child.o: sim_child.c sim_child.h sim_child_signal.h flight_simulator.h flight_physics.h sim_config.h sim_pipe.h
sim_child_signal.o: sim_child_signal.c sim_child_signal.h
sim_ui.o: sim_ui.c sim_ui.h sim_config.h flight_simulator.h
sim_pipe.o: sim_pipe.c sim_pipe.h
sim_signal.o: sim_signal.c sim_signal.h
flight_physics.o: flight_physics.c flight_physics.h sim_config.h flight_simulator.h
load_flight_plan_json.o: load_flight_plan_json.c flight_simulator.h

clean:
	rm -f $(OBJS) $(TARGET)

.PHONY: all clean
