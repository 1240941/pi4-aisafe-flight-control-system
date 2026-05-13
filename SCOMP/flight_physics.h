#ifndef FLIGHT_PHYSICS_H
#define FLIGHT_PHYSICS_H

#include "flight_simulator.h"

typedef struct {
    double mass_kg;
    double fuel_kg;
    double cumulative_distance_m;
    double cumulative_altitude_m;
    double flight_time_s;
    Coordinate prev_position;
    int first_point;
    int step_in_segment;
} PhysicsState;

void physics_state_init(PhysicsState *state, const FlightLeg *leg);

void physics_apply_step(FlightSimulation *simulation, const FlightLeg *leg,
                        const FlightSegment *segment, PhysicsState *state,
                        double step_dt_s);

#endif
