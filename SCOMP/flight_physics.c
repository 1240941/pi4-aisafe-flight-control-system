#include "flight_physics.h"

#include <math.h>
#include <stdio.h>
#include <string.h>
#include <unistd.h>

static const double PI = 3.14159265358979323846;
static const double EARTH_RADIUS_M = 6371000.0;
static const double KNOT_TO_MPS = 0.514444;

static double profile_avg_speed_knots(const Point *pts, int n, double fallback) {
    int i;
    double sum;
    if (pts == NULL || n <= 0) {
        return fallback;
    }
    sum = 0.0;
    for (i = 0; i < n; i++) {
        sum += pts[i].speed_knots;
    }
    return sum / (double)n;
}

static double profile_avg_vertical_rate_mps(const Point *pts, int n) {
    int i;
    double sum;
    if (pts == NULL || n <= 0) {
        return 0.0;
    }
    sum = 0.0;
    for (i = 0; i < n; i++) {
        sum += pts[i].vertical_rate_mps;
    }
    return sum / (double)n;
}

// Consumo de combustivel (kg/s) coerente com a fase e TAS (modelo simples para simulacao)
static double fuel_burn_kg_s(const char *mode, double tas_knots) {
    const double tas_ref = 460.0;
    double base = 0.10 + 0.20 * (tas_knots / tas_ref);
    if (strcmp(mode, "climb") == 0) { // gasta mais durante a subida do que na descida
        return base * 1.65;
    }
    if (strcmp(mode, "descend") == 0) {
        return base * 1.35;
    }
    return base;
}

static double approx_speed_of_sound_mps(double altitude_m) {
    // Aproximacao ISA simplificada para Mach indicativo
    return 331.3 + 0.6 * (altitude_m / 1000.0);
}

static double deg2rad(double d) { return d * (PI / 180.0); }

static double haversine_m(double lat1, double lon1, double lat2, double lon2) {
    const double dlat = deg2rad(lat2 - lat1);
    const double dlon = deg2rad(lon2 - lon1);
    const double a =
        sin(dlat / 2) * sin(dlat / 2) +
        cos(deg2rad(lat1)) * cos(deg2rad(lat2)) * sin(dlon / 2) * sin(dlon / 2);
    const double c = 2 * atan2(sqrt(a), sqrt(1.0 - a));
    return EARTH_RADIUS_M * c;
}

void physics_state_init(PhysicsState *state, const FlightLeg *leg) {
    memset(state, 0, sizeof(*state));
    if (leg == NULL) {
        return;
    }
    state->fuel_kg = (double)leg->fuel_quantity_kg;
    state->mass_kg = 42000.0 + state->fuel_kg;
    state->first_point = 1;
    state->step_in_segment = 0;
    if (leg->segment_count > 0) {
        state->prev_position = leg->segments[0].start;
    }
}

void physics_apply_step(FlightSimulation *simulation, const FlightLeg *leg,
                        const FlightSegment *segment, PhysicsState *state,
                        double step_dt_s) {
    if (simulation == NULL || leg == NULL || segment == NULL || state == NULL) {
        return;
    }

    const int n = STEPS_PER_SEGMENT;
    const int step_idx = state->step_in_segment;
    const double t = (step_idx + 1.0) / (double)n;
    const Coordinate *a = &segment->start;
    const Coordinate *b = &segment->end;

    Coordinate pos;
    pos.latitude = a->latitude + t * (b->latitude - a->latitude);
    pos.longitude = a->longitude + t * (b->longitude - a->longitude);
    pos.altitude = a->altitude + t * (b->altitude - a->altitude);

    const double step_dist_horiz_m =
        haversine_m(state->prev_position.latitude, state->prev_position.longitude,
                    pos.latitude, pos.longitude);
    const double dalt_m = fabs(pos.altitude - state->prev_position.altitude);
    const double step_path_m = hypot(step_dist_horiz_m, dalt_m);

    if (!state->first_point) {
        state->cumulative_distance_m += step_path_m;
        state->cumulative_altitude_m += dalt_m;
    }
    state->first_point = 0;
    state->prev_position = pos;
    state->flight_time_s += step_dt_s;

    {
        double tas_knots = leg->profile.cruise_speed_knots;
        double dh_dt = 0.0;
        if (strcmp(segment->mode, "climb") == 0) {
            tas_knots = profile_avg_speed_knots(leg->profile.climb, leg->profile.climb_count, tas_knots);
            dh_dt = profile_avg_vertical_rate_mps(leg->profile.climb, leg->profile.climb_count);
        } else if (strcmp(segment->mode, "descend") == 0) {
            tas_knots =
                profile_avg_speed_knots(leg->profile.descend, leg->profile.descend_count, tas_knots);
            dh_dt = profile_avg_vertical_rate_mps(leg->profile.descend, leg->profile.descend_count);
        }
        {
            const double burn = fuel_burn_kg_s(segment->mode, tas_knots);
            state->fuel_kg = fmax(0.0, state->fuel_kg - burn * step_dt_s);
        }
        state->mass_kg = 42000.0 + state->fuel_kg;

        simulation->step = step_idx;
        simulation->pid = getpid();
        snprintf(simulation->phase, sizeof(simulation->phase), "%s", segment->mode);
        simulation->position = pos;
        simulation->mass_kg = state->mass_kg;
        simulation->remaining_fuel_kg = state->fuel_kg;
        simulation->cumulative_distance_m = state->cumulative_distance_m;
        simulation->cumulative_altitude_m = state->cumulative_altitude_m;
        simulation->flight_time_s = state->flight_time_s;
        simulation->tas_knots = tas_knots;
        simulation->tas_mps = tas_knots * KNOT_TO_MPS;
        simulation->dh_dt_mps = dh_dt;
        {
            const double a_mps = approx_speed_of_sound_mps(pos.altitude);
            simulation->mach = (a_mps > 1.0) ? (simulation->tas_mps / a_mps) : 0.0;
        }
    }

    state->step_in_segment++;
}
