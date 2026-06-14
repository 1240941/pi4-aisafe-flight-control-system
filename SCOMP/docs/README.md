# SCOMP - Simulador de voos (Sprint 3)

Executável POSIX em C11: `./simulator` (`Makefile` na raiz de `SCOMP/`). Compilar e correr em **Linux, macOS ou WSL** (não é binário Windows nativo).

```bash
cd SCOMP
make clean && make
./simulator flight_plan.json
./simulator tests/plans/fleet_sep_01.json tests/plans/fleet_sep_02.json
```

Documentação por US: [us_105](us_105/readme.md) · [us_106](us_106/readme.md) · [us_107](us_107/readme.md) · [us_108](us_108/readme.md) · [us_109](us_109/readme.md) · [us_110](us_110/readme.md) · [us_100](us_100/readme.md) · [us_101](us_101/readme.md) · [us_102](us_102/readme.md) · [us_103](us_103/readme.md)

---

## Funcionamento do programa

1. **`sim_main.c`** - Recebe 1 a `MAX_FLIGHTS` (8) caminhos JSON; `load_flight_plan_json` preenche `FlightPlan`; chama `run_simulation(plans, n, STEPS_PER_SEGMENT)`.

2. **`run_simulation` (pai, `sim_run.c`)** - Cria **memória partilhada** e **semáforos nomeados** (`sim_shared.c`), `fork()` por plano, filho executa `sim_child_run`, pai arranca **quatro threads** (`sim_parent_threads.c`, US106/US110). Instala `SIGINT` (`sim_signal.c`).

3. **Filho (`sim_child.c`, US108)** - Por cada passo: `sem_wait(tick_sem)`; lê vento em `shared->environment` (US110); calcula passo em `flight_physics.c`; escreve `FlightSimulation` em `shared->latest[i]`; `sem_post(done_sem)`. Responde a `SIGUSR1` e `SIGTERM` (`sim_child_signal.c`).

4. **Ciclo global (US103 + US108 + US106)** - A thread **sync** itera o índice `s`. Por passo: pede ambiente à thread **environment** (US110) → `sem_post` em todos os voos activos → `sem_wait` em todos os `done` → copia SHM → thread **safety** (US107) compara pares → thread **report** regista violações em tempo real.

5. **Segurança (US101/US102)** - `sim_safety_check_shared_step` compara distância horizontal (Haversine) e vertical com `SAFETY_*` em `sim_config.h`. Em violação: alerta em **stderr**, evento estruturado, `SIGUSR1` aos dois filhos. Se eventos ≥ `SAFETY_VIOLATION_TERMINATE_THRESHOLD` (10), o pai termina todos os processos.

6. **Fim** - `waitpid`, resumo em stderr, tabelas em **stdout** (`sim_ui.c`), ficheiro **`simulation_report.txt`** com PASS/FAIL (`sim_report.c`, US109). Código de saída 0 só sem erro fatal.

| Saída                                     | Destino                 |
|-------------------------------------------|-------------------------|
| Progresso `[live]` e alertas              | stderr                  |
| Tabelas por voo                           | stdout                  |
| Violações em tempo real + relatório final | `simulation_report.txt` |

---

## Diagrama de componentes

```text
  [Disco]                         [Rede - opcional US110]
  *.json ──read──> sim_main.c      Remote TCP :9000 (Java backoffice)
       |                                ^
       v                                | LOGIN + CONSULT
  run_simulation()                      |
       |                                |
       v                                |
  +----------------------------------------------------------+
  |                    PROCESSO PAI                          |
  |  sim_run.c (fork, waitpid)                               |
  |  sim_parent_threads.c - 4 pthreads (US106):              |
  |    [environment] [sync] [safety] [report]                |
  |  sim_environment.c + sim_weather_service.c (US110)       |
  |  sim_safety.c  sim_ui.c  sim_report.c  sim_signal.c      |
  +------------------------+----------------+----------------+
                           |                |
                        fork()         pthread + mutex/cond
              +------------+------------+
              |            |            |
              v            v            v
       +------------+ +------------+ +------------+
       | Filho voo 1| | Filho voo 2| | Filho voo N|
       | sim_child  | | sim_child  | | sim_child  |
       | flight_phys| | flight_phys| | flight_phys|
       +------+-----+ +------+-----+ +------+-----+
              |              |              |
              +------+-------+------+-------+
                     |              |
         SHM SimSharedRegion (latest[], environment, stop)
         tick_sem / done_sem  (US108 - barreira por passo)
         SIGUSR1 / SIGTERM     (US102 - aviso e paragem)
                     |
         simulation_report.txt  (US109 - PASS/FAIL + eventos)
```

| Ligação               | Sentido                     | Conteúdo                                               |
|-----------------------|-----------------------------|--------------------------------------------------------|
| **SHM** `latest[]`    | filho → pai                 | `FlightSimulation` do passo corrente                   |
| **SHM** `environment` | thread environment → filhos | vento (US110)                                          |
| **`tick_sem`**        | pai → filho                 | liberta passo de simulação (US108)                     |
| **`done_sem`**        | filho → pai                 | confirma passo concluído (US108)                       |
| **mutex + cond**      | entre threads pai           | `step_ready`, `safety_done`, `violation` (US106/US107) |
| **SIGUSR1**           | pai → filhos                | aviso de violação (US102)                              |
| **SIGTERM/SIGKILL**   | pai → filhos                | limiar de segurança ou shutdown                        |
| **SIGINT**            | utilizador → pai            | paragem pedida (`sim_signal.c`)                        |
| **TCP**               | environment → servidor      | meteorologia US044 (porta 9000)                        |
| **Ficheiro**          | programa → disco            | `simulation_report.txt` (US109)                        |

---

## Estrutura do código

| Ficheiro                       | Função                                                       |
|--------------------------------|--------------------------------------------------------------|
| `sim_main.c`                   | Entrada; carrega JSON e chama `run_simulation`               |
| `sim_run.c`                    | `fork`, SHM/sems, threads do pai, `waitpid`, relatório final |
| `sim_shared.c` / `.h`          | SHM + semáforos nomeados (US108)                             |
| `sim_parent_threads.c` / `.h`  | Quatro threads do pai + `ParentSimCtrl` (US106, US107)       |
| `sim_environment.c` / `.h`     | Thread meteorologia + defaults (US110)                       |
| `sim_weather_service.c` / `.h` | Cliente TCP `LOGIN` / `CONSULT` (US110)                      |
| `sim_child.c`                  | Loop de simulação no filho                                   |
| `sim_child_signal.c`           | Handlers `SIGUSR1` / `SIGTERM`                               |
| `sim_signal.c`                 | `SIGINT` e paragem global                                    |
| `sim_safety.c` / `.h`          | Perda de separação e conflito previsto (US101/US102)         |
| `sim_ui.c` / `.h`              | Logs `[live]` e tabela stdout                                |
| `sim_report.c` / `.h`          | Relatório ficheiro + validação PASS/FAIL (US109)             |
| `sim_config.h`                 | Limiares, passos, defaults de vento                          |
| `flight_simulator.h`           | Tipos `FlightPlan`, `FlightSimulation`, …                    |
| `load_flight_plan_json.c`      | Parser JSON → `FlightPlan`                                   |
| `flight_physics.c`             | Passo de voo, Haversine, vento (US110)                       |
| `tests/plans/`                 | JSON para testes manuais                                     |
| `Sprint2/`                     | Código da Sprint 2 (arquivo; não usar em entrega)            |

---

## Abordagem por user story

| US        | Abordagem                                                                                                                                               |
|-----------|---------------------------------------------------------------------------------------------------------------------------------------------------------|
| **US100** | Um `fork()` por plano JSON; `waitpid`; `SIGINT`; carga de planos. Comunicação de posições evoluiu para SHM (Sprint 3); modelo multi-processo mantém-se. |
| **US101** | Thread **safety** compara pares no mesmo índice de passo `s`; Haversine + separação vertical; contadores e buffer de eventos.                           |
| **US102** | `SIGUSR1` ao par em conflito; paragem global ao 10.º evento (`SAFETY_VIOLATION_TERMINATE_THRESHOLD`).                                                   |
| **US103** | Índice global `s` na thread sync; barreira completa antes das verificações de segurança.                                                                |
| **US106** | Quatro **pthreads** no pai (`environment`, `sync`, `safety`, `report`) com mutex/condition variables.                                                   |
| **US107** | Safety lê `shared->latest[]`; report thread regista violações em tempo real no ficheiro (`sim_report_append_live_violation`).                           |
| **US108** | Semáforos POSIX nomeados `tick_sem` / `done_sem` por voo; lockstep pai↔filhos.                                                                          |
| **US109** | `simulation_report.txt` estruturado com PASS/FAIL, voos, eventos e critérios de validação.                                                              |
| **US110** | Thread **environment** consulta serviço meteorológico TCP (US044); vento em SHM; drift em `flight_physics.c`.                                           |

---

## O que foi / não foi implementado

| US    | Estado | Notas                                                                                                  |
|-------|--------|--------------------------------------------------------------------------------------------------------|
| US105 | **OK** | SHM + semáforos + fork; ver [us_105/readme.md](us_105/readme.md)                                       |
| US100 | **OK** | Multi-processo, sinais, JSON, `waitpid`                                                                |
| US101 | **OK** | Monitorização de separação em tempo (discreto)                                                         |
| US102 | **OK** | SIGUSR1, limiar, paragem; sem deduplicação de eventos                                                  |
| US103 | **OK** | Barreira por passo de tempo simulado                                                                   |
| US106 | **OK** | Modelo de threads no pai (`sim_parent_threads.c`)                                                      |
| US107 | **OK** | Handshake safety↔report; append em tempo real ao relatório                                             |
| US108 | **OK** | SHM + semáforos `tick`/`done`                                                                          |
| US109 | **OK** | `simulation_report.txt`, critério PASS/FAIL                                                            |
| US110 | **OK** | Integração TCP meteorologia; **fallback** para vento por defeito se servidor/credenciais indisponíveis |

**Fora do âmbito SCOMP / não implementado aqui:** US078, US086, US090, US091 (clientes/serviços em `RCOMP/` + Java); US111 (relatório FCO em Java a partir do mesmo `simulation_report.txt`).

**Limitações conhecidas**

- Requer POSIX (`fork`, `shm_open`, `sem_open`, `pthread`, sinais); em Windows usar WSL.
- Parser JSON minimalista (`load_flight_plan_json.c`).
- Máximo 8 voos; buffers estáticos para eventos de segurança.
- US110: sem servidor meteorológico activo usa perfil de vento default (mensagem em stderr).
- Planos de teste com sobreposição intencional falham validação US109 por desenho.

---

## Decisões técnicas (resumo)

| Decisão                                       | Motivo                                                                  |
|-----------------------------------------------|-------------------------------------------------------------------------|
| Filho por plano JSON                          | Isolamento de falhas; alinhado com US100                                |
| SHM + semáforos US108 em vez de pipes de sync | Barreira explícita por passo; estado partilhado para safety e vento     |
| Segurança só no pai (thread dedicada)         | Vista global da frota no mesmo `s`                                      |
| Threads separadas sync/safety/report          | US106/US107: paralelismo sem bloquear filhos nos handlers               |
| Serviço meteorológico opcional (US110)        | Simulador corre em DEI mesmo sem backoffice; vento default configurável |
| Relatório ficheiro US109                      | Artefacto consumido por US085 (Java) e US111 (FCO)                      |

---

## Auto-avaliação da contribuição do grupo

| Elemento              | Nº aluno | Contribuição (%) |
|-----------------------|----------|------------------|
| Maria Pinto           | 1240892  | 17               |
| Francisco Vasconcelos | 1240934  | 24.5             |
| Gabriel Inácio        | 1240935  | 17               |
| Gonçalo Azevedo       | 1240936  | 24.5             |
| Paulo Ferreira        | 1240941  | 17               |
| **Total**             |          | **100**          |
