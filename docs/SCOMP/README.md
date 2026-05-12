# SCOMP — Sprint 2

---

## Diagrama de componentes (US100)

- **Ficheiro:** o plano de voo lê-se de um ficheiro JSON no disco para uma `FlightPlan` em memória.
- **Pipe:** o filho envia registos ao pai; cada processo fecha os descritores que não usa.
- **Sinais:** configuração com `sigaction()`;
- **Sincronização de processos:** o pai usa `waitpid` (e `WIFEXITED` / `WEXITSTATUS` / `WIFSIGNALED`) até recolher o filho.

---

## Abordagem por US

### US100 — Simulador (fork, pipe, sinais)

| Fase        | Abordagem                                                                                                                                                                                                        |
|-------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Dados       | Espelhar o `flight_plan.json` em structs (`Coordinate`, `FlightSegment`, `FlightProfile`, `FlightLeg`, `FlightPlan`) no `flight_simulator.h`, e contadores (`climb_count`, `descend_count`, `segment_count`, …). |
| Entrada     | Implementar `load_flight_plan_json` para preencher `FlightPlan` a partir do caminho do ficheiro (ou dar hardcode? ou usar uma biblioteca? perguntar ao professor)                                                |
| Processos   | `fork()`                                                                                                                                                                                                         |
| Comunicação | `pipe()` **antes** do `fork`; após o fork, fechar no pai o lado de escrita e no filho o lado de leitura (ou o inverso, conforme escolhido). Passar os dados precisos pelo pipe                                   |
| Sinais      | `sigaction` para parar;                                                                                                                                                                                          |

*Outras US:* não há outros ficheiros US nesta pasta; quando existirem, acrescentar aqui uma linha por US.

---

## Estrutura principal do código (nesta pasta)

| Ficheiro             | Papel                                                   |
|----------------------|---------------------------------------------------------|
| `flight_simulator.h` | Tipos e protótipo `load_flight_plan_json`.              |
| `flight_plan.json`   | Exemplo válido do formato de plano                      |
| `US100.c`            | Ponto de entrada; **ainda por completar** (`// to do`). |

---

## Decisões técnicas relevantes

- **Segmentos vs perfil:** `FlightSegment` guarda geometria da rota (`Start`/`End`); `FlightProfile` guarda perfil vertical (Climb/Descend) e velocidade de cruzeiro — corresponde à separação já feita no JSON.

---

## Limitações conhecidas

- **`US100.c`:** não compõe ainda o fluxo real (sem simulação, sem pipe, sem filho).
- **`load_flight_plan_json`:** só declarado no header;

---

## O que foi / não foi implementado com sucesso *(nesta pasta)*

| Implementado                                            | Não implementado                                                                |
|---------------------------------------------------------|---------------------------------------------------------------------------------|
| Modelo de dados alinhado ao JSON (`flight_simulator.h`) | Corpo de `load_flight_plan_json`                                                |
