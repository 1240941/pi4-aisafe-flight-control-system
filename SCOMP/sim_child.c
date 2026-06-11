#include "sim_child.h"

#include "flight_physics.h"
#include "sim_child_signal.h"
#include "sim_config.h"
#include "sim_shared.h"

#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <unistd.h>

void sim_child_run(int flight_index, const FlightPlan *plan, SimSharedRegion *shared, int total_steps_per_segment) {
    sem_t *tick_sem = NULL;
    sem_t *done_sem = NULL;

    if (plan == NULL || shared == NULL || flight_index < 0 || flight_index >= shared->flight_count) {
        _exit(1);
    }

    if (sim_shared_child_open_sems(shared->owner_pid, flight_index, &tick_sem, &done_sem) != 0) {
        _exit(1);
    }

    sim_child_signals_install(flight_index);

    {
        PhysicsState st;
        int li;
        const FlightLeg *leg0 = &plan->legs[0];
        physics_state_init(&st, leg0);

        for (li = 0; li < plan->leg_count && !sim_child_should_terminate() && !shared->stop; li++) {
            const FlightLeg *leg = &plan->legs[li];
            int si;
            for (si = 0; si < leg->segment_count && !sim_child_should_terminate() && !shared->stop; si++) {
                const FlightSegment *seg = &leg->segments[si];
                int step;
                st.step_in_segment = 0;
                st.prev_position = seg->start;
                st.first_point = 1;
                for (step = 0; step < total_steps_per_segment && !sim_child_should_terminate() && !shared->stop; step++) {
                    FlightSimulation rec;

                    // US108: bloquear ate o pai autorizar este passo (barreira global)
                    if (sim_shared_sem_wait(tick_sem) != 0) {
                        if (sim_child_should_terminate() || shared->stop) {
                            break;
                        }
                        perror("child sem_wait tick");
                        break;
                    }

                    if (sim_child_should_terminate() || shared->stop) {
                        break;
                    }

                    sim_child_signals_poll_notices(flight_index);

                    memset(&rec, 0, sizeof(rec));
                    rec.plan_id = plan->id;
                    rec.leg_index = li;
                    rec.segment_index = si;
                    rec.step = step;
                    physics_apply_step(&rec, leg, seg, &st, SIMULATION_STEP_DT_SECONDS, &shared->environment);
                    shared->latest[flight_index] = rec;

                    // US108: sinalizar ao pai que o passo terminou
                    if (sim_shared_sem_post(done_sem) != 0) {
                        perror("child sem_post done");
                        break;
                    }
                }
            }
        }
    }

    sim_child_signals_poll_notices(flight_index);
    (void)sim_shared_child_close_sems(tick_sem, done_sem);
    _exit(sim_child_should_terminate() || shared->stop ? 1 : 0);
}
