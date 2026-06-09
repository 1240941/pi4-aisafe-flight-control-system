# SCOMP - Simulador de voos (Sprint 2)

Executável POSIX em C11: `./simulator` (`Makefile`). Compilar e correr em **Linux, macOS ou WSL** (não é binário Windows nativo).

```bash
cd SCOMP
make clean && make
./simulator flight_plan.json
./simulator flight_plan.json flight_plan_2.json
./simulator tests/plans/fleet_sep_01.json tests/plans/fleet_sep_02.json
```

---

## Funcionamento do programa

1. **`sim_main.c`** - Recebe 1 a `MAX_FLIGHTS` (8) caminhos JSON; `load_flight_plan_json` preenche `FlightPlan`; chama `run_simulation(plans, n, STEPS_PER_SEGMENT)` (`STEPS_PER_SEGMENT` = 10 em `flight_simulator.h`).

2. **`run_simulation` (pai, `sim_run.c`)** - Por cada plano: `pipe()` de **dados** e de **sync**, `fork()`, filho executa `sim_child_run`, pai guarda PID e fecha extremos que não usa. Instala `SIGINT` (`sim_signal.c`).

3. **Filho (`sim_child.c`)** - Por cada passo do segmento: **bloqueia** até o pai escrever `SIM_SYNC_TICK_BYTE` no pipe sync; calcula um passo em `flight_physics.c`; escreve uma struct `FlightSimulation` no pipe de dados. Responde a `SIGUSR1` (aviso) e `SIGTERM` (`sim_child_signal.c`).

4. **Ciclo global (US103)** - O pai itera o índice de passo `s` de `0` até ao máximo de registos esperados entre voos. Em cada `s`: envia tick a todos os voos ainda activos → lê um `FlightSimulation` de cada → corre **segurança** (US101/US102) sobre pares no mesmo passo.

5. **Segurança (US101/US102)** - `sim_safety_on_position_update` compara distância horizontal (Haversine, metros) e vertical com `SAFETY_*` em `sim_config.h`. Em violação: alerta em **stderr**, evento estruturado em memória, `SIGUSR1` aos dois filhos. Se o total de eventos ≥ `SAFETY_VIOLATION_TERMINATE_THRESHOLD` (10), o pai termina todos os processos.

6. **Fim** - `waitpid`, resumo de segurança em stderr, tabelas em **stdout** (`sim_ui.c`), ficheiro **`simulation_report.txt`** com PASS/FAIL (`sim_report.c`, US109). Código de saída 0 só se `run_simulation` concluir sem erro fatal.

| Saída                                     | Destino                 |
|-------------------------------------------|-------------------------|
| Progresso `[live]` e alertas de segurança | stderr                  |
| Tabelas por voo                           | stdout                  |
| Relatório final validado                  | `simulation_report.txt` |

---

## Decisões técnicas

| Decisão                                                                                   | Motivo                                                                                                                   |
|-------------------------------------------------------------------------------------------|--------------------------------------------------------------------------------------------------------------------------|
| **Um processo filho por plano JSON**                                                      | Isola falhas e cumpre o modelo multi-processo (US100); o pai concentra a frota.                                          |
| **Dois pipes por voo** (dados + sync)                                                     | Dados transportam estado; sync implementa barreira explícita por passo (US103), evitando leituras desalinhadas no tempo. |
| **Structs binárias no pipe** (`sim_read_all` / `sim_write_all`)                           | Simplicidade e desempenho; sem protocolo texto entre processos.                                                          |
| **Segurança só no pai**                                                                   | Uma vista global da frota no mesmo índice `s`; filhos não precisam de conhecer outros voos.                              |
| **Comparação com o registo do outro voo mais próximo no tempo** (`closest_index_by_time`) | Voos com durações diferentes ainda podem ser comparados dentro de `SAFETY_MAX_TIME_ALIGN_S` (120 s).                     |
| **Handlers mínimos** (`sigaction`, flags)                                                 | `SIGUSR1`/`SIGINT` não fazem I/O pesado no handler; avisos impressos fora do handler (padrão das aulas).                 |
| **Limiares centralizados em `sim_config.h`**                                              | Ajuste único de separação, horizonte de previsão, limiar de paragem e nome do relatório.                                 |
| **Relatório PASS/FAIL no fim**                                                            | Validação agregada (registos completos, zero eventos, saídas limpas) sem depender só da consola.                         |

---

## Limitações conhecidas

- **Plataforma:** requer APIs POSIX (`fork`, `pipe`, `waitpid`, sinais); em Windows usar WSL na pasta `SCOMP/`.
- **Parser JSON:** `load_flight_plan_json.c` é intencionalmente simples; planos fora do formato esperado falham na carga.
- **Física:** modelo educativo por segmento (climb/cruise/descend), não simulação ATM completa nem vento/tráfego dinâmico.
- **Eventos de segurança:** o mesmo par pode gerar **vários** alertas em passos consecutivos (sem deduplicação); o limiar conta o total de eventos reais + previstos.
- **Capacidade fixa:** máx. 8 voos; buffers estáticos (`SAFETY_MAX_DETAIL_LINES`, `SAFETY_MAX_STORED_EVENTS`); eventos/linhas extra são contados como suprimidos.
- **Sincronização:** o ciclo global usa o **maior** número de passos entre voos; voos mais curtos deixam de receber ticks quando completam, mas o índice `s` continua até ao máximo da frota.
- **Velocidades no relatório:** estimativa por deltas de posição com conversão lon/lat simplificada (cos latitude fixo ~40°), não vetor velocidade do modelo físico.
- **Critério PASS:** exige todos os registos esperados, saída normal dos filhos e **zero** perdas de separação e **zero** conflitos previstos - cenários de teste com sobreposição intencional falham por desenho.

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

| Ligação | Sentido | Conteúdo |
|---------|---------|----------|
| Pipe **dados** | filho → pai | struct `FlightSimulation` por passo |
| Pipe **sync** | pai → filho | byte `SIM_SYNC_TICK_BYTE` (barreira US103) |
| **SIGUSR1** | pai → filhos | aviso de violação (US102) |
| **SIGTERM** / **SIGKILL** | pai → filhos | paragem por limiar ou erro |
| **SIGINT** | utilizador → pai | paragem pedida (`sim_signal.c`) |
| **Ficheiro** | programa → disco | `simulation_report.txt` (US109) |

---

## Estrutura do código

| Ficheiro | Função |
|----------|--------|
| `sim_main.c` | Entrada; carrega planos JSON e chama `run_simulation` |
| `sim_run.c` | `fork`, ciclo sincronizado, segurança, `waitpid`, relatórios finais |
| `sim_child.c` | Loop de simulação no filho |
| `sim_child_signal.c` | Handlers `SIGUSR1` (aviso) e `SIGTERM` (paragem) |
| `sim_pipe.c` | Leitura/escrita integral em pipes |
| `sim_signal.c` | Flag de paragem (`SIGINT`) e `SIGTERM` aos filhos |
| `sim_safety.c` / `sim_safety.h` | Deteção de perda de separação e conflito previsto |
| `sim_ui.c` / `sim_ui.h` | Logs `[live]` e tabela em stdout |
| `sim_report.c` / `sim_report.h` | Relatório ficheiro + validação PASS/FAIL |
| `sim_config.h` | Limiares de segurança, nome do relatório, passos |
| `flight_simulator.h` | Tipos `FlightPlan`, `FlightSimulation`, etc. |
| `load_flight_plan_json.c` | Parser JSON → `FlightPlan` |
| `flight_physics.c` | Passo de voo, Haversine, extrapolação |
| `flight_plan.json`, `flight_plan_2.json` | Planos de exemplo |
| `tests/plans/` | JSON para testes manuais (ver `tests/plans/README.md`) |

---

## Abordagem por user story (resumo)

| US | Ideia central |
|----|----------------|
| **US100** | `fork` + pipes + `SIGINT` + carga JSON |
| **US101** | Pai compara pares após cada passo sync; stderr + buffer |
| **US102** | `SIGUSR1` em evento; paragem global ao 10.º evento |
| **US103** | Tick no pipe sync antes de cada passo de física |
| **US106** | Três threads no pai: sync + safety + report (`sim_parent_threads.c`) |
| **US107** | Safety lê SHM; report em tempo real via cond vars |
| **US109** | `simulation_report.txt` com PASS/FAIL após `waitpid` |

Detalhe por US: [docs/us_100/readme.md](docs/us_100/readme.md) … [docs/us_109/readme.md](docs/us_109/readme.md), [docs/us_107/readme.md](docs/us_107/readme.md) · índice: [docs/readme.md](docs/readme.md)

---

## O que foi / não foi implementado

| US | Estado | Notas |
|----|--------|-------|
| US100 | **OK** | Multi-processo, pipes, SIGINT, JSON |
| US101 | **OK** | Haversine + previsto; alertas repetidos por par |
| US102 | **OK** | SIGUSR1, limiar, paragem; sem deduplicação |
| US103 | **OK** | Sync por semáforos + SHM (fluxo principal) |
| US106 | **OK** | `sim_parent_threads.c`: sync + safety + report |
| US107 | **OK** | SHM na safety thread; report em tempo real |
| US109 | **OK** | `simulation_report.txt`, PASS/FAIL |

---

## Auto-avaliação da contribuição do grupo

| Elemento | Nº aluno | Contribuição (%) |
|----------|----------|------------------|
| Maria Pinto | 1240892 | *17* |
| Francisco Vasconcelos | 1240934 | *24.5* |
| Gabriel Inácio | 1240935 | *17* |
| Gonçalo Azevedo | 1240936 | *24.5* |
| Paulo Ferreira | 1240941 | *17* |
| **Total** | | **100** |
