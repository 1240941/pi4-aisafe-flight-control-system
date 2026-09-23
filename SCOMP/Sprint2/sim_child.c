#include "sim_child.h"

#include "flight_physics.h"
#include "sim_child_signal.h"
#include "sim_config.h"
#include "sim_pipe.h"

#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <unistd.h>

void sim_child_run(int flight_index, const FlightPlan *plan, int pipe_write_fd, int sync_read_fd, int all_pipes[MAX_FLIGHTS][2], int flight_count, int total_steps_per_segment) {
    unsigned char tick;
    int j;

    // US102: SIGUSR1 (aviso) e SIGTERM (parar simulacao) no filho
    sim_child_signals_install(flight_index);

    for (j = 0; j < flight_count; j++) {
        if (j != flight_index) {
            sim_close_pipe_pair(all_pipes[j]);
        }
    }
    if (close(all_pipes[flight_index][0]) == -1) {
        perror("child close read end");
        _exit(1);
    }

    {
        PhysicsState st;
        int li;
        const FlightLeg *leg0 = &plan->legs[0];
        physics_state_init(&st, leg0);

        for (li = 0; li < plan->leg_count && !sim_child_should_terminate(); li++) {
            const FlightLeg *leg = &plan->legs[li];
            int si;
            for (si = 0; si < leg->segment_count && !sim_child_should_terminate(); si++) {
                const FlightSegment *seg = &leg->segments[si];
                int step;
                st.step_in_segment = 0;
                st.prev_position = seg->start;
                st.first_point = 1;
                for (step = 0; step < total_steps_per_segment && !sim_child_should_terminate(); step++) {
                    FlightSimulation rec;

                    // US103: bloquear ate o pai autorizar este passo (barreira global)
                    if (sim_read_all(sync_read_fd, &tick, 1) != 0) {
                        if (sim_child_should_terminate()) {
                            _exit(1); // SIGTERM durante paragem por limiar
                        }
                        perror("child sync read");
                        _exit(1);
                    }

                    // US102: imprimir aviso de SIGUSR1 fora do handler (padrao TP4)
                    sim_child_signals_poll_notices(flight_index);

                    memset(&rec, 0, sizeof(rec));
                    rec.plan_id = plan->id;
                    rec.leg_index = li;
                    rec.segment_index = si;
                    rec.step = step; // indice do passo dentro do segmento (US103)
                    physics_apply_step(&rec, leg, seg, &st, SIMULATION_STEP_DT_SECONDS);
                    if (sim_write_all(pipe_write_fd, &rec, sizeof(rec)) != 0) {
                        perror("child write");
                        if (close(pipe_write_fd) == -1) {
                            perror("child close write on error");
                        }
                        _exit(1);
                    }
                }
            }
        }
    }

    sim_child_signals_poll_notices(flight_index);

    if (close(sync_read_fd) == -1) {
        perror("child close sync read");
    }
    if (close(pipe_write_fd) == -1) {
        perror("child close write");
    }
    _exit(sim_child_should_terminate() ? 1 : 0);
}
