# SCOMP - Simulador de voos (Sprint 2)

Executável POSIX em C11: `./simulator` (ver `Makefile`). Compilar em Linux, macOS ou WSL.

```bash
cd SCOMP
make clean && make
./simulator flight_plan.json
./simulator flight_plan.json flight_plan_2.json
```

---

## Diagrama de componentes

```
  [Disco]
  flight_plan.json ──read──> sim_main.c ──> run_simulation()
  flight_plan_2.json                              |
                                                  v
                        +-----------------------------------+
                        |         PROCESSO PAI              |
                        |  sim_run.c  (fork, waitpid)       |
                        |  sim_pipe.c sim_safety.c          |
                        |  sim_ui.c   sim_report.c          |
                        |  sim_signal.c (SIGINT)            |
                        +-----------------+-----------------+
                                          |
                                       fork()  (1 filho por plano JSON)
                          +---------------+---------------+
                          |               |               |
                          v               v               v
                   +------------+  +------------+  +------------+
                   | Filho voo 1|  | Filho voo 2|  | Filho voo N|
                   | sim_child.c|  | sim_child.c|  | sim_child.c|
                   | child_signal| | child_signal| | child_signal|
                   | flight_phys|  | flight_phys|  | flight_phys|
                   +------+-----+  +------+-----+  +------+-----+
                          |               |               |
                          +-------+-------+-------+-------+
                                  |               |
                    pipe dados <==+  FlightSimulation  +==> (filho escreve, pai le)
                    pipe sync  <==+  tick 1 byte/passo +==> (pai envia, filho espera)
                    SIGUSR1    <==+  aviso violacao     +==> (pai -> filhos)
                    SIGTERM/KILL<==+  paragem           +==> (pai -> filhos)

  sim_report.c  --->  simulation_report.txt  
  sim_ui.c      --->  stderr [live], stdout (tabela final)
```

| Ligação                   | Sentido          | Conteúdo                                   |
|---------------------------|------------------|--------------------------------------------|
| Pipe **dados**            | filho → pai      | struct `FlightSimulation` por passo        |
| Pipe **sync**             | pai → filho      | byte `SIM_SYNC_TICK_BYTE` (barreira US103) |
| **SIGUSR1**               | pai → filhos     | aviso de violação (US102)                  |
| **SIGTERM** / **SIGKILL** | pai → filhos     | paragem por limiar ou erro                 |
| **SIGINT**                | utilizador → pai | paragem pedida (`sim_signal.c`)            |
| **Ficheiro**              | programa → disco | `simulation_report.txt` (US109)            |

**Por voo:** dois pipes - **dados** (filho escreve struct `FlightSimulation`, pai lê) e **sync** (pai envia um byte por passo de tempo; filho só avança após receber o tick).

---

## Estrutura do código

| Ficheiro                                 | Função                                                              |
|------------------------------------------|---------------------------------------------------------------------|
| `sim_main.c`                             | Entrada; carrega planos JSON e chama `run_simulation`               |
| `sim_run.c`                              | `fork`, ciclo sincronizado, segurança, `waitpid`, relatórios finais |
| `sim_child.c`                            | Loop de simulação no filho                                          |
| `sim_child_signal.c`                     | Handlers `SIGUSR1` (aviso) e `SIGTERM` (paragem)                    |
| `sim_pipe.c`                             | Leitura/escrita integral em pipes                                   |
| `sim_signal.c`                           | Flag de paragem (`SIGINT`) e `SIGTERM` aos filhos                   |
| `sim_safety.c` / `sim_safety.h`          | Deteção de perda de separação e conflito previsto                   |
| `sim_ui.c` / `sim_ui.h`                  | Logs `[live]` e tabela em stdout                                    |
| `sim_report.c` / `sim_report.h`          | Relatório ficheiro + validação PASS/FAIL                            |
| `sim_config.h`                           | Limiares de segurança, nome do relatório, passos                    |
| `flight_simulator.h`                     | Tipos `FlightPlan`, `FlightSimulation`, etc.                        |
| `load_flight_plan_json.c`                | Parser JSON → `FlightPlan`                                          |
| `flight_physics.c`                       | Passo de voo, Haversine, extrapolação                               |
| `flight_plan.json`, `flight_plan_2.json` | Planos de exemplo                                                   |

---

## Abordagem por user story

### US100 - Processos, pipes e sinais

**Abordagem:** Um `fork()` por plano de voo; antes do fork criam-se `pipe()` de dados e de sync. O pai fecha extremos que não usa; o filho corre `sim_child_run` e termina com `_exit`. O pai trata `SIGINT` com `sigaction` (`sim_signal.c`), recolhe filhos com `waitpid` e classifica saída (`WIFEXITED` / `WIFSIGNALED`).

---

### US101 - Rastreio de posições e segurança

**Abordagem:** Cada mensagem no pipe é um `FlightSimulation` completo. O pai mantém histórico por voo em memória. Após cada passo sincronizado, `sim_safety_on_position_update` compara pares (Haversine horizontal + separação vertical em `sim_config.h`). Alertas imediatos em stderr; linhas também guardadas em buffer para repetir no fim.

---

### US102 - Segurança em tempo real e reacção

**Abordagem:** Durante o ciclo sync, após ler todos os voos do passo, corre a segurança; em evento envia `SIGUSR1` aos dois PIDs (`sim_run_notify_sigusr1`). Filhos registem aviso em `sim_child_signal.c`. Se o total de eventos ≥ `SAFETY_VIOLATION_TERMINATE_THRESHOLD` (10), o pai envia `SIGTERM`, fecha pipes e força paragem; filhos podem sair com código ≠ 0.

---

### US103 - Sincronização por passo de tempo

**Abordagem:** Barreira por passo: pai envia `SIM_SYNC_TICK_BYTE` em todos os sync pipes activos, só depois lê um registo de cada voo nesse passo, depois corre segurança. Garante alinhamento temporal entre voos no mesmo índice de passo.

---

### US109 - Relatório final em ficheiro

**Abordagem:** Após `waitpid`, o pai agrega contadores, estados de execução por voo, eventos estruturados (`SimSafetyEventRecord`: tempo, posição, velocidade aproximada) e trajetórias recebidas; grava `simulation_report.txt` com **PASS** ou **FAIL**.

---

## O que foi / não foi implementado (resumo)

| US    | Estado | Notas                                                      |
|-------|--------|------------------------------------------------------------|
| US100 | **OK** | Multi-processo, pipes, SIGINT, JSON                        |
| US101 | **OK** | Segurança Haversine + previsto; alertas duplicados por par |
| US102 | **OK** | SIGUSR1, limiar, paragem; sem deduplicação                 |
| US103 | **OK** | Sync pipe por passo (fluxo principal)                      |
| US109 | **OK** | `simulation_report.txt`, PASS/FAIL                         |

---

## Auto-avaliação da contribuição do grupo

| Elemento              | Nº aluno | Contribuição (%) |
|-----------------------|----------|------------------|
| Maria Pinto           | 1240892  | *17*             |
| Francisco Vasconcelos | 1240934  | *24.5*           |
| Gabriel Inácio        | 1240935  | *17*             |
| Gonçalo Azevedo       | 1240936  | *24.5*           |
| Paulo Ferreira        | 1240941  | *17*             |
| **Total**             |          | **100**          |

---

## Documentação por user story

| US    | Ficheiro                                       |
|-------|------------------------------------------------|
| US100 | [docs/us_100/readme.md](docs/us_100/readme.md) |
| US101 | [docs/us_101/readme.md](docs/us_101/readme.md) |
| US102 | [docs/us_102/readme.md](docs/us_102/readme.md) |
| US103 | [docs/us_103/readme.md](docs/us_103/readme.md) |
| US109 | [docs/us_109/readme.md](docs/us_109/readme.md) |