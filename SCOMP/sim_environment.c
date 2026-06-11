#include "sim_environment.h"

#include "sim_config.h"
#include "sim_weather_service.h"

#include <stdio.h>
#include <stdlib.h>
#include <string.h>

void sim_environment_configure(ParentSimCtrl *ctrl) {
    const char *area;
    const char *day;

    if (ctrl == NULL) {
        return;
    }

    area = getenv("WEATHER_AREA");
    if (area == NULL || area[0] == '\0') {
        area = WEATHER_AREA_DEFAULT;
    }
    strncpy(ctrl->weather_area, area, sizeof(ctrl->weather_area) - 1);
    ctrl->weather_area[sizeof(ctrl->weather_area) - 1] = '\0';

    day = getenv("WEATHER_CONSULT_DAY");
    if (day == NULL || day[0] == '\0') {
        day = WEATHER_CONSULT_DAY_DEFAULT;
    }
    strncpy(ctrl->weather_day, day, sizeof(ctrl->weather_day) - 1);
    ctrl->weather_day[sizeof(ctrl->weather_day) - 1] = '\0';
}

void sim_environment_apply_defaults(SimEnvironmentData *out, int step_index, const char *area_code) {
    if (out == NULL) {
        return;
    }
    memset(out, 0, sizeof(*out));
    out->step_index = step_index;
    out->wind_direction_deg = WEATHER_WIND_DIRECTION_DEFAULT_DEG + (double)(step_index % 8) * 5.0;
    if (out->wind_direction_deg >= 360.0) {
        out->wind_direction_deg -= 360.0;
    }
    out->wind_speed_mps = WEATHER_WIND_SPEED_DEFAULT_MPS + (double)(step_index % 4) * 0.5;
    if (area_code != NULL) {
        strncpy(out->area_code, area_code, sizeof(out->area_code) - 1);
        out->area_code[sizeof(out->area_code) - 1] = '\0';
    }
    out->valid = 1;
}

// US110: consulta servico meteorologico e escreve vento em SHM a cada passo
void *parent_environment_thread(void *arg) {
    ParentSimCtrl *ctrl = (ParentSimCtrl *)arg;
    SimWeatherSession weather;
    int weather_ok = 0;
    const char *host;
    const char *port;
    const char *email;
    const char *password;

    if (ctrl == NULL || ctrl->env == NULL || ctrl->env->region == NULL) {
        return NULL;
    }

    host = getenv("WEATHER_TCP_HOST");
    if (host == NULL || host[0] == '\0') {
        host = WEATHER_TCP_HOST_DEFAULT;
    }
    port = getenv("WEATHER_TCP_PORT");
    if (port == NULL || port[0] == '\0') {
        port = WEATHER_TCP_PORT_DEFAULT;
    }
    email = getenv("WEATHER_TCP_EMAIL");
    password = getenv("WEATHER_TCP_PASSWORD");

    if (sim_weather_session_open(&weather, host, port, email, password) == 0) {
        weather_ok = 1;
    } else {
        fprintf(stderr, "US110: weather service unavailable; using default wind profile.\n");
    }

    for (;;) {
        int s;
        SimSharedRegion *shared = ctrl->env->region;
        SimEnvironmentData env_data;

        pthread_mutex_lock(&ctrl->lock);
        while (ctrl->steps_env_requested <= ctrl->steps_env_updated && !ctrl->sync_finished) {
            pthread_cond_wait(&ctrl->env_step, &ctrl->lock);
        }
        if (ctrl->sync_finished && ctrl->steps_env_requested <= ctrl->steps_env_updated) {
            pthread_mutex_unlock(&ctrl->lock);
            break;
        }
        s = ctrl->steps_env_requested - 1;
        pthread_mutex_unlock(&ctrl->lock);

        memset(&env_data, 0, sizeof(env_data));
        if (!weather_ok || sim_weather_fetch_wind(&weather, ctrl->weather_area, ctrl->weather_day, s, &env_data) != 0) {
            sim_environment_apply_defaults(&env_data, s, ctrl->weather_area);
        }
        env_data.step_index = s;

        shared->environment = env_data;

        pthread_mutex_lock(&ctrl->lock);
        ctrl->steps_env_updated = ctrl->steps_env_requested;
        pthread_cond_signal(&ctrl->env_done);
        pthread_mutex_unlock(&ctrl->lock);
    }

    sim_weather_session_close(&weather);

    pthread_mutex_lock(&ctrl->lock);
    ctrl->environment_finished = 1;
    pthread_cond_broadcast(&ctrl->env_step);
    pthread_cond_broadcast(&ctrl->env_done);
    pthread_mutex_unlock(&ctrl->lock);
    return NULL;
}
