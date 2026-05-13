#ifndef FLIGHT_SIMULATOR_H
#define FLIGHT_SIMULATOR_H

#include <sys/types.h>

#define MAX_FLIGHTS 8 // numero maximo de voos (filhos)
#define MAX_POINTS 32 // numero maximo de pontos para o climb e descend do flight plan
#define MAX_ROUTE_SEGMENTS 8 // numero maximo de segmentos para o route
#define MAX_FLIGHT_LEGS 8 // ex: OPO -> MAD -> FCO tem 2 legs (opo->mad e mad->fco)
#define MAX_PHASE_NAME_LEN 8 // climb, cruise, descend
#define STEPS_PER_SEGMENT 10 // n de vezes que avancamos na simulacao por segmento, quanto maior = mais dados sao passados no pipe

// INICIO DAS ESTRUTURAS RELACIONADAS COM O FLIGHT_PLAN.JSON -------------------------------------------------------

typedef struct {
    double latitude;
    double longitude;
    double altitude;
} Coordinate; // coorderada json do start/end do segmento

typedef struct {
    char mode[MAX_PHASE_NAME_LEN]; // climb, cruise, descend
    Coordinate start;
    Coordinate end;
} FlightSegment; // segments do flight_plan.json

typedef struct {
    double altitude;
    double speed_knots;
    double vertical_rate_mps;
} Point; //climb descent point no flight plan

typedef struct {
    Point climb[MAX_POINTS];
    Point descend[MAX_POINTS];
    int climb_count; // counter para dar track do numero de pontos no climb, para saber onde paramos (pode nao usar a estrutura do point inteira)
    int descend_count; // vice versa
    double cruise_speed_knots;
} FlightProfile; // FLightProfile como esta no flight_plan.json

typedef struct {
    char departure[8];
    char arrival[8];
    int fuel_quantity_kg;
    FlightProfile profile;
    FlightSegment segments[MAX_ROUTE_SEGMENTS];
    int segment_count;
} FlightLeg; // Leg do flight_plan.json

typedef struct {
    int id;
    char type[32];
    char route[32]; 
    char departure_time[6]; // formato HH/MM 
    FlightLeg legs[MAX_FLIGHT_LEGS];
    int leg_count;
} FlightPlan; // FlightPlan como esta no flight_plan.json

// FIM DA ESTRUTURAS RELACIONADAS COM O FLIGHT_PLAN.JSON --------------------------------------------------------------

// Estrutura relacionada com o ficheiro SIMULADOR

typedef struct {
    int plan_id;
    int leg_index;
    int segment_index;
    int step;
    pid_t pid;
    Coordinate position;
    char phase[MAX_PHASE_NAME_LEN];
    double mass_kg;
    double temperature_k;
    double pressure_pa;
    double air_density;
    double speed_of_sound_mps;
    double ias_knots;
    double mach;
    double tas_mps;
    double tas_knots;
    double lift_coef;
    double cdrag_0;
    double drag_coef;
    double drag_n;
    double thrust_n;
    double total_thrust_n;
    double dh_dt_mps;
    double climbing_angle_rad;
    double dW_dt_kgps;
    double distance_m;
    double new_mass_kg;
    double cumulative_distance_m;
    double cumulative_altitude_m;
    double flight_time_s;
    double remaining_fuel_kg;
} FlightSimulation;

// kgps -> kg/s , mps -> m/s ...
// Fim das estruturas relacionadas com o ficheiro SIMULADOR

int load_flight_plan_json(const char *filename, FlightPlan *out); // ler o ficheiro json do flight plan e carregar na respetiva struct FlightPlan (const para evitar alterar)
int run_simulation(const FlightPlan *plans, int flight_count, int total_steps_per_segment);

#endif