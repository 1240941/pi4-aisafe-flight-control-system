# POSIX build (Linux / macOS / WSL). On Windows use WSL in this directory.
CC = gcc
CFLAGS = -Wall -Wextra -std=c11 -O2 -D_POSIX_C_SOURCE=200809L -pthread
LDFLAGS = -pthread -lm -lrt

TARGET = simulator

OBJS = sim_main.o sim_run.o sim_child.o sim_child_signal.o sim_ui.o sim_signal.o sim_shared.o \
	sim_safety.o sim_report.o sim_parent_threads.o sim_environment.o sim_weather_service.o \
	flight_physics.o load_flight_plan_json.o

all: $(TARGET)

$(TARGET): $(OBJS)
	$(CC) $(CFLAGS) -o $(TARGET) $(OBJS) $(LDFLAGS)

sim_main.o: sim_main.c flight_simulator.h
sim_run.o: sim_run.c sim_report.h sim_safety.h sim_config.h sim_parent_threads.h sim_shared.h flight_simulator.h
sim_safety.o: sim_safety.c sim_safety.h sim_config.h sim_shared.h flight_simulator.h
sim_report.o: sim_report.c sim_report.h sim_config.h sim_safety.h flight_simulator.h
sim_parent_threads.o: sim_parent_threads.c sim_parent_threads.h sim_environment.h sim_config.h sim_safety.h sim_report.h sim_shared.h sim_signal.h sim_ui.h flight_simulator.h
sim_environment.o: sim_environment.c sim_environment.h sim_parent_threads.h sim_weather_service.h sim_config.h sim_shared.h
sim_weather_service.o: sim_weather_service.c sim_weather_service.h sim_config.h sim_shared.h
sim_shared.o: sim_shared.c sim_shared.h flight_simulator.h
sim_child.o: sim_child.c sim_child.h sim_child_signal.h flight_simulator.h flight_physics.h sim_config.h sim_shared.h
sim_child_signal.o: sim_child_signal.c sim_child_signal.h
sim_ui.o: sim_ui.c sim_ui.h sim_config.h flight_simulator.h
sim_signal.o: sim_signal.c sim_signal.h
flight_physics.o: flight_physics.c flight_physics.h sim_config.h sim_shared.h flight_simulator.h
load_flight_plan_json.o: load_flight_plan_json.c flight_simulator.h

clean:
	rm -f $(OBJS) $(TARGET) simulation_report.txt

.PHONY: all clean
