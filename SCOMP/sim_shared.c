#include "sim_shared.h"

#include <errno.h>
#include <fcntl.h>
#include <stdio.h>
#include <string.h>
#include <sys/mman.h>
#include <sys/stat.h>
#include <unistd.h>

#define SIM_SHM_NAME_PREFIX "/scomp_sim_"
#define SIM_SEM_MODE 0644

static int sem_wait_retry(sem_t *sem) {
    while (sem_wait(sem) == -1) {
        if (errno == EINTR) {
            continue;
        }
        return -1;
    }
    return 0;
}

static int sem_post_retry(sem_t *sem) {
    while (sem_post(sem) == -1) {
        if (errno == EINTR) {
            continue;
        }
        return -1;
    }
    return 0;
}

static void sim_sem_format_name(char *buf, size_t buf_size, pid_t owner_pid, int flight_index, const char *kind) {
    (void)snprintf(buf, buf_size, "/scomp_%d_%s_%d", (int)owner_pid, kind, flight_index);
}

static int sim_sem_unlink_name(const char *name) {
    if (name == NULL || name[0] == '\0') {
        return 0;
    }
    if (sem_unlink(name) == -1 && errno != ENOENT) {
        perror("sem_unlink");
        return -1;
    }
    return 0;
}

static int sim_sem_create_named(const char *name, sem_t **out_sem) {
    sem_t *sem;

    (void)sim_sem_unlink_name(name);

    sem = sem_open(name, O_CREAT | O_EXCL, SIM_SEM_MODE, 0);
    if (sem == SEM_FAILED) {
        perror("sem_open");
        return -1;
    }
    *out_sem = sem;
    return 0;
}

static int sim_sem_open_existing(const char *name, sem_t **out_sem) {
    sem_t *sem = sem_open(name, 0);
    if (sem == SEM_FAILED) {
        perror("sem_open");
        return -1;
    }
    *out_sem = sem;
    return 0;
}

static void sim_env_close_sems(SimSharedEnv *env) {
    int i;

    if (env == NULL) {
        return;
    }
    for (i = 0; i < env->flight_count; i++) {
        if (env->tick_sem[i] != NULL && env->tick_sem[i] != SEM_FAILED) {
            (void)sem_close(env->tick_sem[i]);
            env->tick_sem[i] = NULL;
        }
        if (env->done_sem[i] != NULL && env->done_sem[i] != SEM_FAILED) {
            (void)sem_close(env->done_sem[i]);
            env->done_sem[i] = NULL;
        }
    }
}

static int sim_env_unlink_sems(pid_t owner_pid, int flight_count) {
    char name[64];
    int i;

    for (i = 0; i < flight_count; i++) {
        sim_sem_format_name(name, sizeof(name), owner_pid, i, "tick");
        if (sim_sem_unlink_name(name) != 0) {
            return -1;
        }
        sim_sem_format_name(name, sizeof(name), owner_pid, i, "done");
        if (sim_sem_unlink_name(name) != 0) {
            return -1;
        }
    }
    return 0;
}

size_t sim_shared_region_size(void) {
    return sizeof(SimSharedRegion);
}

int sim_shared_create(SimSharedEnv *env, int flight_count) { // cria a SHM, faz shm_open, ftruncate, mmap.
    int fd = -1;
    SimSharedRegion *region = NULL;
    size_t region_size;
    pid_t owner;
    int i;
    char tick_name[64];
    char done_name[64];

    if (env == NULL || flight_count <= 0 || flight_count > MAX_FLIGHTS) {
        return -1;
    }

    memset(env, 0, sizeof(*env));
    env->flight_count = flight_count;
    owner = getpid();

    if (snprintf(env->shm_name, sizeof(env->shm_name), "%s%d", SIM_SHM_NAME_PREFIX, (int)owner) < 0) {
        return -1;
    }

    (void)shm_unlink(env->shm_name);
    (void)sim_env_unlink_sems(owner, flight_count);

    fd = shm_open(env->shm_name, O_CREAT | O_EXCL | O_RDWR, S_IRUSR | S_IWUSR); // abre a shm
    if (fd == -1) {
        perror("shm_open");
        return -1;
    }

    region_size = sim_shared_region_size();
    if (ftruncate(fd, (off_t)region_size) == -1) { // diz o tamanho da SHM
        perror("ftruncate");
        (void)close(fd);
        (void)shm_unlink(env->shm_name);
        return -1;
    }

    region = (SimSharedRegion *)mmap(NULL, region_size, PROT_READ | PROT_WRITE, MAP_SHARED, fd, 0); // mapeia a shm
    if (region == MAP_FAILED) {
        perror("mmap");
        (void)close(fd);
        (void)shm_unlink(env->shm_name);
        return -1;
    }

    memset(region, 0, region_size);
    region->flight_count = flight_count;
    region->owner_pid = owner;
    region->stop = 0;

    env->region = region;
    env->shm_fd = fd;

    for (i = 0; i < flight_count; i++) {
        sim_sem_format_name(tick_name, sizeof(tick_name), owner, i, "tick");
        sim_sem_format_name(done_name, sizeof(done_name), owner, i, "done");

        if (sim_sem_create_named(tick_name, &env->tick_sem[i]) != 0) {
            goto fail;
        }
        if (sim_sem_create_named(done_name, &env->done_sem[i]) != 0) {
            (void)sem_close(env->tick_sem[i]);
            env->tick_sem[i] = NULL;
            (void)sim_sem_unlink_name(tick_name);
            goto fail;
        }
    }

    return 0;

fail:
    sim_env_close_sems(env);
    (void)sim_env_unlink_sems(owner, flight_count);
    if (region != NULL && region != MAP_FAILED) {
        (void)munmap(region, region_size);
    }
    if (fd >= 0) {
        (void)close(fd);
    }
    (void)shm_unlink(env->shm_name);
    memset(env, 0, sizeof(*env));
    return -1;
}

int sim_shared_child_open_sems(pid_t owner_pid, int flight_index, sem_t **out_tick, sem_t **out_done) { // monta os nomes dos semaforos e abre os semaforos nos filhos
    char tick_name[64];
    char done_name[64];

    if (out_tick == NULL || out_done == NULL || flight_index < 0 || flight_index >= MAX_FLIGHTS) {
        return -1;
    }

    sim_sem_format_name(tick_name, sizeof(tick_name), owner_pid, flight_index, "tick");
    sim_sem_format_name(done_name, sizeof(done_name), owner_pid, flight_index, "done");

    if (sim_sem_open_existing(tick_name, out_tick) != 0) {
        return -1;
    }
    if (sim_sem_open_existing(done_name, out_done) != 0) {
        (void)sem_close(*out_tick);
        *out_tick = NULL;
        return -1;
    }
    return 0;
}

int sim_shared_child_close_sems(sem_t *tick, sem_t *done) { // fecha os semaforos nos filhos
    if (tick != NULL && tick != SEM_FAILED && sem_close(tick) == -1) {
        perror("sem_close tick");
        return -1;
    }
    if (done != NULL && done != SEM_FAILED && sem_close(done) == -1) {
        perror("sem_close done");
        return -1;
    }
    return 0;
}

int sim_shared_teardown(SimSharedEnv *env) { // unmap á SHM, liberta os semaforos, remove os nomes da memoria
    size_t region_size = sim_shared_region_size();
    pid_t owner = 0;
    int flight_count = 0;

    if (env == NULL) {
        return -1;
    }

    if (env->region != NULL) {
        owner = env->region->owner_pid;
        flight_count = env->region->flight_count;
    } else {
        owner = getpid();
        flight_count = env->flight_count;
    }

    sim_env_close_sems(env);
    if (owner > 0 && flight_count > 0) {
        (void)sim_env_unlink_sems(owner, flight_count);
    }

    if (env->region != NULL && env->region != MAP_FAILED) {
        if (munmap(env->region, region_size) == -1) {
            perror("munmap");
            return -1;
        }
        env->region = NULL;
    }
    if (env->shm_fd >= 0) {
        if (close(env->shm_fd) == -1) {
            perror("close shm fd");
            return -1;
        }
        env->shm_fd = -1;
    }
    if (env->shm_name[0] != '\0') {
        if (shm_unlink(env->shm_name) == -1 && errno != ENOENT) {
            perror("shm_unlink");
            return -1;
        }
        env->shm_name[0] = '\0';
    }
    return 0;
}

int sim_shared_sem_wait(sem_t *sem) {
    return sem_wait_retry(sem);
}

int sim_shared_sem_post(sem_t *sem) {
    return sem_post_retry(sem);
}
