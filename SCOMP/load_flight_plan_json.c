#include "flight_simulator.h"

#include <ctype.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>

static char *read_entire_file(const char *filename) {
    FILE *f = fopen(filename, "rb");
    if (f == NULL) {
        return NULL;
    }
    if (fseek(f, 0, SEEK_END) != 0) {
        fclose(f);
        return NULL;
    }
    long sz = ftell(f);
    if (sz < 0 || sz > 1024 * 1024) {
        fclose(f);
        return NULL;
    }
    rewind(f);
    char *buf = (char *)malloc((size_t)sz + 1);
    if (buf == NULL) {
        fclose(f);
        return NULL;
    }
    if (fread(buf, 1, (size_t)sz, f) != (size_t)sz) {
        free(buf);
        fclose(f);
        return NULL;
    }
    fclose(f);
    buf[sz] = '\0';
    return buf;
}

static const char *skip_ws(const char *p) {
    while (*p && isspace((unsigned char)*p)) {
        p++;
    }
    return p;
}

static int read_quoted_string(const char *from, char *out, size_t outsz) {
    const char *p = strchr(from, '"');
    if (p == NULL) {
        return -1;
    }
    p++;
    const char *e = strchr(p, '"');
    if (e == NULL) {
        return -1;
    }
    size_t n = (size_t)(e - p);
    if (n >= outsz) {
        n = outsz - 1;
    }
    memcpy(out, p, n);
    out[n] = '\0';
    return 0;
}

static int read_double_after_key(const char *buf, const char *key, double *out) {
    const char *p = strstr(buf, key);
    if (p == NULL) {
        return -1;
    }
    p = strchr(p + strlen(key), ':');
    if (p == NULL) {
        return -1;
    }
    p = skip_ws(p + 1);
    *out = strtod(p, NULL);
    return 0;
}

static int read_int_after_key(const char *buf, const char *key, int *out) {
    const char *p = strstr(buf, key);
    if (p == NULL) {
        return -1;
    }
    p = strchr(p + strlen(key), ':');
    if (p == NULL) {
        return -1;
    }
    p = skip_ws(p + 1);
    *out = (int)strtol(p, NULL, 10);
    return 0;
}

static int parse_coordinate_block(const char *start_block, Coordinate *c) {
    const char *p = start_block;
    if (read_double_after_key(p, "\"Latitude\"", &c->latitude) != 0) {
        return -1;
    }
    if (read_double_after_key(p, "\"Longitude\"", &c->longitude) != 0) {
        return -1;
    }
    const char *alt = strstr(p, "\"Altitude\"");
    if (alt == NULL) {
        return -1;
    }
    if (read_double_after_key(alt, "\"Quantity\"", &c->altitude) != 0) {
        return -1;
    }
    return 0;
}

static int parse_profile(const char *buf, FlightProfile *prof) {
    const char *climb = strstr(buf, "\"Climb\"");
    if (climb == NULL) {
        return -1;
    }
    const char *climb_arr = strchr(climb, '[');
    const char *climb_end = strchr(climb_arr, ']');
    if (climb_arr == NULL || climb_end == NULL) {
        return -1;
    }
    prof->climb_count = 0;
    const char *q = climb_arr;
    while (q < climb_end && prof->climb_count < MAX_POINTS) {
        q = strstr(q, "\"Altitude\"");
        if (q == NULL || q > climb_end) {
            break;
        }
        Point *pt = &prof->climb[prof->climb_count];
        if (read_double_after_key(q, "\"Value\"", &pt->altitude) != 0) {
            return -1;
        }
        const char *sp = strstr(q, "\"Speed\"");
        if (sp == NULL || sp > climb_end) {
            return -1;
        }
        if (read_double_after_key(sp, "\"Value\"", &pt->speed_knots) != 0) {
            return -1;
        }
        const char *rc = strstr(q, "\"RateClimb\"");
        if (rc == NULL) {
            rc = strstr(q, "\"RateDescent\"");
        }
        if (rc == NULL || rc > climb_end) {
            return -1;
        }
        if (read_double_after_key(rc, "\"Value\"", &pt->vertical_rate_mps) != 0) {
            return -1;
        }
        prof->climb_count++;
        q = strstr(q + 1, "\"Altitude\"");
    }

    const char *desc = strstr(buf, "\"Descend\"");
    if (desc == NULL) {
        return -1;
    }
    const char *desc_arr = strchr(desc, '[');
    const char *desc_end = strchr(desc_arr, ']');
    if (desc_arr == NULL || desc_end == NULL) {
        return -1;
    }
    prof->descend_count = 0;
    q = desc_arr;
    while (q < desc_end && prof->descend_count < MAX_POINTS) {
        q = strstr(q, "\"Altitude\"");
        if (q == NULL || q > desc_end) {
            break;
        }
        Point *pt = &prof->descend[prof->descend_count];
        if (read_double_after_key(q, "\"Value\"", &pt->altitude) != 0) {
            return -1;
        }
        const char *sp = strstr(q, "\"Speed\"");
        if (sp == NULL || sp > desc_end) {
            return -1;
        }
        if (read_double_after_key(sp, "\"Value\"", &pt->speed_knots) != 0) {
            return -1;
        }
        const char *rd = strstr(q, "\"RateDescent\"");
        if (rd == NULL || rd > desc_end) {
            return -1;
        }
        if (read_double_after_key(rd, "\"Value\"", &pt->vertical_rate_mps) != 0) {
            return -1;
        }
        prof->descend_count++;
        q = strstr(q + 1, "\"Altitude\"");
    }

    const char *cruise = strstr(buf, "\"Cruise\"");
    if (cruise == NULL) {
        return -1;
    }
    const char *cs = strstr(cruise, "\"Speed\"");
    if (cs == NULL) {
        return -1;
    }
    if (read_double_after_key(cs, "\"Value\"", &prof->cruise_speed_knots) != 0) {
        return -1;
    }
    return 0;
}

static int parse_segments(const char *buf, FlightLeg *leg) {
    const char *seg = strstr(buf, "\"Segments\"");
    if (seg == NULL) {
        return -1;
    }
    const char *arr = strchr(seg, '[');
    if (arr == NULL) {
        return -1;
    }
    leg->segment_count = 0;
    const char *q = arr;
    while (leg->segment_count < MAX_ROUTE_SEGMENTS) {
        q = strstr(q, "\"Mode\"");
        if (q == NULL) {
            break;
        }
        const char *colon = strchr(q, ':');
        if (colon == NULL) {
            return -1;
        }
        colon = skip_ws(colon + 1);
        if (read_quoted_string(colon, leg->segments[leg->segment_count].mode,
                               sizeof(leg->segments[0].mode)) != 0) {
            return -1;
        }
        const char *st = strstr(q, "\"Start\"");
        const char *en = strstr(q, "\"End\"");
        if (st == NULL || en == NULL || en < st) {
            return -1;
        }
        if (parse_coordinate_block(st, &leg->segments[leg->segment_count].start) != 0) {
            return -1;
        }
        if (parse_coordinate_block(en, &leg->segments[leg->segment_count].end) != 0) {
            return -1;
        }
        leg->segment_count++;
        q = en + 1;
    }
    return leg->segment_count > 0 ? 0 : -1;
}

int load_flight_plan_json(const char *filename, FlightPlan *out) {
    char *buf = read_entire_file(filename);
    if (buf == NULL || out == NULL) {
        free(buf);
        return -1;
    }
    memset(out, 0, sizeof(*out));

    if (read_int_after_key(buf, "\"ID\"", &out->id) != 0) {
        free(buf);
        return -1;
    }
    const char *p = strstr(buf, "\"Type\"");
    if (p == NULL || read_quoted_string(strchr(p, ':'), out->type, sizeof(out->type)) != 0) {
        free(buf);
        return -1;
    }
    p = strstr(buf, "\"Route\"");
    if (p == NULL || read_quoted_string(strchr(p, ':'), out->route, sizeof(out->route)) != 0) {
        free(buf);
        return -1;
    }
    p = strstr(buf, "\"DepartureTime\"");
    if (p == NULL || read_quoted_string(strchr(p, ':'), out->departure_time, sizeof(out->departure_time)) != 0) {
        free(buf);
        return -1;
    }

    const char *leg = strstr(buf, "\"Leg\"");
    if (leg == NULL) {
        free(buf);
        return -1;
    }
    const char *leg_obj = strchr(leg, '{');
    if (leg_obj == NULL) {
        free(buf);
        return -1;
    }

    out->leg_count = 1;
    FlightLeg *L = &out->legs[0];

    p = strstr(leg_obj, "\"Departure\"");
    if (p == NULL) {
        free(buf);
        return -1;
    }
    p = strchr(p, ':');
    if (p == NULL || read_quoted_string(p, L->departure, sizeof(L->departure)) != 0) {
        free(buf);
        return -1;
    }
    p = strstr(leg_obj, "\"Arrival\"");
    if (p == NULL) {
        free(buf);
        return -1;
    }
    p = strchr(p, ':');
    if (p == NULL || read_quoted_string(p, L->arrival, sizeof(L->arrival)) != 0) {
        free(buf);
        return -1;
    }
    const char *fuel = strstr(leg_obj, "\"Fuel\"");
    if (fuel == NULL || read_int_after_key(fuel, "\"Quantity\"", &L->fuel_quantity_kg) != 0) {
        free(buf);
        return -1;
    }
    const char *fp = strstr(leg_obj, "\"Flight Profile\"");
    if (fp == NULL) {
        free(buf);
        return -1;
    }
    const char *fp_obj = strchr(fp, '{');
    if (fp_obj == NULL || parse_profile(fp_obj, &L->profile) != 0) {
        free(buf);
        return -1;
    }
    if (parse_segments(leg_obj, L) != 0) {
        free(buf);
        return -1;
    }

    free(buf);
    return 0;
}