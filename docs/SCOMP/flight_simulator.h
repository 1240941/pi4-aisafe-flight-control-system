#ifndef FLIGHT_SIMULATOR_H
#define FLIGHT_SIMULATOR_H

#define MAX_POINTS 32 // numero maximo de pontos para o climb e descend do flight plan
#define MAX_ROUTE_SEGMENTS 8 // numero maximo de segmentos para o route
#define MAX_FLIGHT_LEGS 8 // ex: OPO -> MAD -> FCO tem 2 legs (opo->mad e mad->fco)
#define MAX_PHASE_NAME_LEN 8 // climb, cruise, descend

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
    double vertical_rate;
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

int load_flight_plan_json(const char *filename, FlightPlan *out); // ler o ficheiro json do flight plan e carregar na respetiva struct FlightPlan

#endif