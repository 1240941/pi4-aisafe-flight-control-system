#ifndef FLIGHT_PHYSICS_COPIA_H
#define FLIGHT_PHYSICS_COPIA_H

#include "flight_simulator_copia.h"

typedef struct {
    double mass_kg; // massa do voo, baixa com o consumo
    double fuel_kg; // combustivel restante
    double cumulative_distance_m; // distancia percorrida ao longo do voo
    double cumulative_altitude_m; // soma das variacoes de altitude
    double flight_time_s; // tempo de voo total
    Coordinate prev_position; // util para a parte da fisica (haversine)
    int first_point;
} PhysicsState; // variaveis que atualizam durante a simulacao / memoria do voo entre instantes

void physics_state_init(PhysicsState *state, const FlightLeg *leg); // preenche o PhysicsState

void physics_apply_step(FlightSimulation *simulation, const FlightLeg *leg, const FlightSegment *segment, PhysicsState *state, double step_dt_s);
// chama-se a cada passo da simulacao
#endif