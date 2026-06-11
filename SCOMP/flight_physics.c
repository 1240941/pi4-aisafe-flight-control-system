#include "flight_physics.h"
#include "sim_config.h"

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
    // Velocidade do som aproximada (m/s), ISA troposfera: a(h) ≈ a0 + L·h.
    // * 331.3 m/s = a0 ao nivel do mar; 0.6 (m/s)/km = gradiente L (h em km).
    return 331.3 + 0.6 * (altitude_m / 1000.0);
}

// Tempo do passo = comprimento do arco percorrido / TAS (s); combustivel escala com este dt.
static double physics_step_dt_s(double step_path_m, double tas_mps, double fallback_dt_s) {
    double dt;

    if (step_path_m <= 0.0) {
        return 0.0;
    }
    if (tas_mps < 1.0) {
        return fallback_dt_s;
    }
    dt = step_path_m / tas_mps;
    if (dt < PHYSICS_MIN_STEP_DT_S) {
        dt = PHYSICS_MIN_STEP_DT_S;
    }
    if (dt > PHYSICS_MAX_STEP_DT_S) {
        dt = PHYSICS_MAX_STEP_DT_S;
    }
    return dt;
}

static double deg2rad(double d) { return d * (PI / 180.0); }

// Distancia horizontal entre dois pontos lat/lon na superficie (m).
double haversine_m(double lat1, double lon1, double lat2, double lon2) {
    const double dlat = deg2rad(lat2 - lat1);
    const double dlon = deg2rad(lon2 - lon1);
    const double a = sin(dlat / 2) * sin(dlat / 2) + cos(deg2rad(lat1)) * cos(deg2rad(lat2)) * sin(dlon / 2) * sin(dlon / 2);
    const double c = 2 * atan2(sqrt(a), sqrt(1.0 - a));
    return EARTH_RADIUS_M * c;
}

void physics_coordinate_extrapolate(const Coordinate *prev, const Coordinate *curr, double scale, Coordinate *out) {
    if (prev == NULL || curr == NULL || out == NULL) {
        return;
    }
    out->latitude = curr->latitude + (curr->latitude - prev->latitude) * scale;
    out->longitude = curr->longitude + (curr->longitude - prev->longitude) * scale;
    out->altitude = curr->altitude + (curr->altitude - prev->altitude) * scale;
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

// US110: desvio horizontal pela componente de vento durante dt
static void physics_apply_wind_drift(Coordinate *pos, double step_dt_s, const SimEnvironmentData *environment) {
    double wind_to_deg;
    double wind_to_rad;
    double drift_n_m;
    double drift_e_m;
    double lat_rad;

    if (pos == NULL || environment == NULL || !environment->valid || step_dt_s <= 0.0) {
        return;
    }

    wind_to_deg = environment->wind_direction_deg + 180.0;
    if (wind_to_deg >= 360.0) {
        wind_to_deg -= 360.0;
    }
    wind_to_rad = deg2rad(wind_to_deg);
    drift_n_m = environment->wind_speed_mps * step_dt_s * cos(wind_to_rad);
    drift_e_m = environment->wind_speed_mps * step_dt_s * sin(wind_to_rad);
    lat_rad = deg2rad(pos->latitude);
    pos->latitude += (drift_n_m / EARTH_RADIUS_M) * (180.0 / PI);
    if (fabs(cos(lat_rad)) > 1e-6) {
        pos->longitude += (drift_e_m / (EARTH_RADIUS_M * cos(lat_rad))) * (180.0 / PI);
    }
}

void physics_apply_step(FlightSimulation *simulation, const FlightLeg *leg, const FlightSegment *segment,
                        PhysicsState *state, double step_dt_fallback_s, const SimEnvironmentData *environment) {
    double tas_knots;
    double tas_mps;
    double dh_dt;
    double step_dt_s;
    double burn;
    const int n = STEPS_PER_SEGMENT;
    const int step_idx = state->step_in_segment;
    const double t = (step_idx + 1.0) / (double)n;
    const Coordinate *a = &segment->start;
    const Coordinate *b = &segment->end;
    Coordinate pos;
    double step_dist_horiz_m;
    double dalt_m;
    double step_path_m;

    if (simulation == NULL || leg == NULL || segment == NULL || state == NULL) {
        return;
    }

    pos.latitude = a->latitude + t * (b->latitude - a->latitude);
    pos.longitude = a->longitude + t * (b->longitude - a->longitude);
    pos.altitude = a->altitude + t * (b->altitude - a->altitude);

    step_dist_horiz_m = haversine_m(state->prev_position.latitude, state->prev_position.longitude, pos.latitude, pos.longitude);
    dalt_m = fabs(pos.altitude - state->prev_position.altitude);
    step_path_m = hypot(step_dist_horiz_m, dalt_m);

    tas_knots = leg->profile.cruise_speed_knots;
    dh_dt = 0.0;
    if (strcmp(segment->mode, "climb") == 0) {
        tas_knots = profile_avg_speed_knots(leg->profile.climb, leg->profile.climb_count, tas_knots);
        dh_dt = profile_avg_vertical_rate_mps(leg->profile.climb, leg->profile.climb_count);
    } else if (strcmp(segment->mode, "descend") == 0) {
        tas_knots = profile_avg_speed_knots(leg->profile.descend, leg->profile.descend_count, tas_knots);
        dh_dt = profile_avg_vertical_rate_mps(leg->profile.descend, leg->profile.descend_count);
    }
    tas_mps = tas_knots * KNOT_TO_MPS;

    if (state->first_point) {
        step_dt_s = 0.0; // primeiro ponto do segmento: ainda sem arco para cronometrar
    } else {
        step_dt_s = physics_step_dt_s(step_path_m, tas_mps, step_dt_fallback_s);
        state->cumulative_distance_m += step_path_m;
        state->cumulative_altitude_m += dalt_m;
        state->flight_time_s += step_dt_s;
        burn = fuel_burn_kg_s(segment->mode, tas_knots);
        state->fuel_kg = fmax(0.0, state->fuel_kg - burn * step_dt_s);
        physics_apply_wind_drift(&pos, step_dt_s, environment);
    }

    state->first_point = 0;
    state->prev_position = pos;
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
    simulation->tas_mps = tas_mps;
    simulation->dh_dt_mps = dh_dt;
    simulation->distance_m = step_path_m;
    {
        const double sound_mps = approx_speed_of_sound_mps(pos.altitude);
        simulation->mach = (sound_mps > 1.0) ? (tas_mps / sound_mps) : 0.0;
    }

    state->step_in_segment++;
}
