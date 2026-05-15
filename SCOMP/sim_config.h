#ifndef SIM_CONFIG_H
#define SIM_CONFIG_H

/* Fallback dt (s) se TAS for invalido; passos normais usam distancia_percorrida / TAS. */
#define SIMULATION_STEP_DT_SECONDS 2.0
#define PHYSICS_MIN_STEP_DT_S 0.05
#define PHYSICS_MAX_STEP_DT_S 600.0

// Minimum separation (approximate en-route style, simplified); all thresholds in metres.
#define SAFETY_HORIZONTAL_SEP_M 9260.0 // horizontal separation (m)
#define SAFETY_VERTICAL_SEP_M   304.8  // minimum vertical separation (m)
// Only compare samples whose simulation times differ by at most this (seconds).
#define SAFETY_MAX_TIME_ALIGN_S 4.0
// Linear extrapolation horizon for “anticipate” warnings (seconds).
#define SAFETY_PREDICT_HORIZON_S 30.0
#define SAFETY_MAX_DETAIL_LINES 40

#endif
