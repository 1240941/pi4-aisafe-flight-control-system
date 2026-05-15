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

// step_dt_fallback_s: usado so se nao der para calcular dt = path_m / TAS.
void physics_apply_step(FlightSimulation *simulation, const FlightLeg *leg,
                        const FlightSegment *segment, PhysicsState *state,
                        double step_dt_fallback_s);

// Geometria partilhada com sim_safety (distancias em metros)
double haversine_m(double lat1, double lon1, double lat2, double lon2);

// pos = curr + (curr - prev) * scale; scale tipico SAFETY_PREDICT_HORIZON_S / dt (s)
void physics_coordinate_extrapolate(const Coordinate *prev, const Coordinate *curr, double scale,
                                    Coordinate *out);

#endif
