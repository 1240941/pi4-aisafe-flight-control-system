#ifndef SIM_WEATHER_SERVICE_H
#define SIM_WEATHER_SERVICE_H

#include "sim_shared.h"

typedef struct {
    int fd;
    int logged_in;
} SimWeatherSession;

int sim_weather_session_open(SimWeatherSession *session, const char *host, const char *port, const char *email, const char *password);
void sim_weather_session_close(SimWeatherSession *session);

// CONSULT area|yyyy-MM-dd; escolhe linha step_index % count; devolve 0 se OK
int sim_weather_fetch_wind(SimWeatherSession *session, const char *area_code, const char *day_yyyy_mm_dd, int step_index, SimEnvironmentData *out);

#endif
