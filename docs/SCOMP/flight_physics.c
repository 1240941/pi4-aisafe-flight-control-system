#include "flight_physics_copia.h"

static const double PI = 3.1415;
// valores retirados do simulador
static const double GRAVITY = 9.81;
static const double GAS_R = 287.0;
static const double GAMMA_AIR = 1.4;
static const double RHO0 = 1.225;
static const double ISA_T0_K = 288.2;
static const double ISA_P0_PA = 101325.0;
static const double ISA_LAPSE_K_PER_M = 0.0065;
static const double ISA_H_TROPAUSE_M = 11000.0;
static const double ISA_T_STRATOSPHERE_K = 216.7;
static const double EARTH_RADIUS_M = 637000000;
static const double KNOT_TO_MPS = 0.514444;

void physics_state_init(PhysicsState *state, const FlightLeg *leg) {
    return 0;
}

void physics_apply_step(FlightSimulation *simulation, const FlightLeg *leg, const FlightSegment *segment, PhysicsState *state, double step_dt_s) {
    return 0;
}

// TO DO!!!!!!!!!!