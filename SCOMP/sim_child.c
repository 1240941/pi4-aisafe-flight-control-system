#include "sim_child.h"

#include "flight_physics.h"
#include "sim_config.h"
#include "sim_pipe.h"

#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <unistd.h>

// codigo que corre so no processo-filho depois do fork
void sim_child_run(int flight_index, const FlightPlan *plan, int pipe_write_fd,
                   int all_pipes[MAX_FLIGHTS][2], int flight_count, int total_steps_per_segment) {
    int j;
    for (j = 0; j < flight_count; j++) {
        if (j != flight_index) {
            // fechar pipes de outros indices; cada filho so precisa do seu par
            sim_close_pipe_pair(all_pipes[j]);
        }
    }
    // no nosso pipe o pai le [0] e nos escrevemos [1], entao fechamos [0] aqui
    if (close(all_pipes[flight_index][0]) == -1) {
        perror("child close read end");
        _exit(1);
    }

    {
        PhysicsState st;
        int li;
        const FlightLeg *leg0 = &plan->legs[0];
        physics_state_init(&st, leg0); // fuel inicial, posicao anterior, etc.

        for (li = 0; li < plan->leg_count; li++) {
            const FlightLeg *leg = &plan->legs[li];
            int si;
            for (si = 0; si < leg->segment_count; si++) {
                const FlightSegment *seg = &leg->segments[si];
                int step;
                st.step_in_segment = 0;
                st.prev_position = seg->start; // recomecar segmento no start
                st.first_point = 1; // nao contar distancia no primeiro ponto do segmento
                for (step = 0; step < total_steps_per_segment; step++) {
                    FlightSimulation rec;
                    memset(&rec, 0, sizeof(rec));
                    rec.plan_id = plan->id;
                    rec.leg_index = li;
                    rec.segment_index = si;
                    physics_apply_step(&rec, leg, seg, &st, SIMULATION_STEP_DT_SECONDS); // fallback dt
                    // mandar um struct completo pelo pipe; o pai faz read do mesmo sizeof
                    if (sim_write_all(pipe_write_fd, &rec, sizeof(rec)) != 0) {
                        perror("child write");
                        _exit(1);
                    }
                }
            }
        }
    }

    if (close(pipe_write_fd) == -1) { // avisar o pai que nao ha mais dados
        perror("child close write");
    }
    _exit(0); // filho nao deve chegar ao return do main
}
