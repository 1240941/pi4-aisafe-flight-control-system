# Testes manuais — planos de voo

Correr **na VM Linux**, a partir da pasta **`SCOMP`** (pai desta pasta).

## Compilar (uma vez)

```bash
cd SCOMP
gcc -Wall -Wextra -std=c99 -O2 -D_POSIX_C_SOURCE=200809L -o sim \
  sim_main.c sim_run.c sim_report.c sim_ui.c sim_safety.c \
  sim_child.c sim_child_signal.c sim_signal.c sim_pipe.c \
  load_flight_plan_json.c flight_physics.c -lm
```

Depois de cada teste, verificar o terminal, **`simulation_report.txt`** (`FINAL VALIDATION RESULT: PASS` ou `FAIL`) e `echo $?`.

---

## Teste 1 — Fluxo normal (1 avião)

```bash
./sim tests/plans/normal_single.json
```

Esperado: exit `0`, relatório **PASS**.

---

## Teste 2 — Fluxo normal (2 aviões separados)

```bash
./sim tests/plans/normal_west.json tests/plans/normal_east.json
```

Esperado: exit `0`, **PASS**, `too-close-now: 0` no relatório.

---

## Teste 3 — Violações de separação (2 aviões na mesma rota)

```bash
./sim tests/plans/conflict_a.json tests/plans/conflict_b.json
```

Esperado: exit **≠ 0**, relatório **FAIL**, eventos **Too-close-now**.

---

## Teste 4 — Muitos aviões / fluxo normal (8 aviões)

```bash
./sim tests/plans/fleet_sep_01.json tests/plans/fleet_sep_02.json \
     tests/plans/fleet_sep_03.json tests/plans/fleet_sep_04.json \
     tests/plans/fleet_sep_05.json tests/plans/fleet_sep_06.json \
     tests/plans/fleet_sep_07.json tests/plans/fleet_sep_08.json
```

Esperado: **Total flights: 8**, **PASS**, `COMPLETED OK`.

---

## Teste 5 — Muitos aviões + violações (8 aviões, mesma rota)

```bash
./sim tests/plans/fleet_overlap_01.json tests/plans/fleet_overlap_02.json \
     tests/plans/fleet_overlap_03.json tests/plans/fleet_overlap_04.json \
     tests/plans/fleet_overlap_05.json tests/plans/fleet_overlap_06.json \
     tests/plans/fleet_overlap_07.json tests/plans/fleet_overlap_08.json
```

Esperado: **FAIL**, `Safety violation threshold termination: yes`, muitos `too-close-now`.

---

## Teste 6 — Terminação de processos (Ctrl+C) (enviar SIGINT)

Correr o **Teste 4** e pressionar **Ctrl+C** a meio.

Esperado: paragem; exit **≠ 0**.

---

## Teste 7 — Entrada inválida

```bash
./sim tests/plans/ficheiro_que_nao_existe.json
./sim
```

Esperado: erro / `Usage: ...`; exit `1`.

---

## Ficheiros nesta pasta

| Ficheiros | Uso |
|-----------|-----|
| `normal_single.json`, `normal_west.json`, `normal_east.json` | Fluxo normal |
| `conflict_a.json`, `conflict_b.json` | Violação (rotas iguais) |
| `fleet_sep_01.json` … `08` | 8 voos separados |
| `fleet_overlap_01.json` … `08` | 8 voos na mesma rota |
