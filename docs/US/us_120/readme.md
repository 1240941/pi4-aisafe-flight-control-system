# US 120

## 1. Context

US120 delivers the **Core Flight DSL** for AIControl: informal lexical/syntactic specification, formal ANTLR grammar,
and a validation pipeline (lexical → syntactic → listener/visitor → semantic) that produces an internal
representation (`FlightPlanModel`) or clear diagnostics.

The language and validation components live in the standalone Maven module **`lprog-core-flight-dsl`** (LPROG).
**US121** reuses this pipeline through `FlightPlanImportService` for file import and EAPLI integration;
US121 does not define a separate grammar.

### 1.1 List of issues

Analysis:

- Define informal lexical and syntactic rules for `.flight` files.
- Choose ANTLR as the parser generator; enable listeners and visitors.
- Separate DSL concerns from EAPLI domain modules.
- Produce a domain-oriented internal model (`FlightPlanModel`) rather than exposing the parse tree.

Design:

- `CoreFlightDSL.g4` — formal grammar with case-insensitive keywords.
- `DslErrorCollector` — captures lexical/syntactic errors with line/column.
- `SegmentStructureListener` — listener cross-check on segment counts per leg.
- `FlightPlanBuilderVisitor` — visitor that builds `FlightPlanModel` from the parse tree.
- `SemanticValidator` — business rules on the internal model.
- `ImportIssue` / `ImportPhase` — structured diagnostics (`LEXICAL`, `SYNTACTIC`, `SEMANTIC`).

Implement:

- ANTLR Maven plugin generates lexer, parser, listener, and visitor under `gen`.
- Validation exercised via `FlightPlanImportService` (orchestrates the US120 pipeline; also used by US121).
- Optional CLI: `CoreFlightDslCli` for standalone validation.

Test:

- `FlightPlanImportServiceTest` — valid input, lexical/syntactic/semantic failures, duplicate flight id.
- Sample files under `lprog-core-flight-dsl/src/test/resources/`.

## 2. Requirements

**US120** As a Project Manager, I want the team to specify and implement the Flight Description DSL, so that flight plans can be formally defined and validated.

**Acceptance Criteria:**

- US120.1 The informal lexical and syntactic specification of the DSL is documented.
- US120.2 A formal grammar is defined using ANTLR.
- US120.3 The system performs lexical, syntactic, and semantic analysis.
- US120.4 Listeners and visitors are used in the pipeline.
- US120.5 An internal representation (domain objects) is produced on success.
- US120.6 Invalid inputs generate clear and informative error messages (phase, optional line/column, message).

**Dependencies:**

- `US003` (project structure and ANTLR module base).

**Downstream:**

- `US121` (import flight plan from `.flight` file — reuses this validation pipeline).

## 3. Analysis

US120 is the **language owner** for the Core Flight DSL. The module provides:

1. **Informal specification** — keywords, tokens, and EBNF-style syntax (see [US120 LPROG doc](../../../lprog-core-flight-dsl/docs/US120.md) §1–2).
2. **Formal grammar** — `CoreFlightDSL.g4` with lexer rules, parser rules, line comments, and case-insensitive keywords.
3. **Validation components** — `DslErrorCollector`, `SegmentStructureListener`, `FlightPlanBuilderVisitor`, `SemanticValidator`.
4. **Internal model** — `FlightPlanModel` and related value objects (`LegModel`, `SegmentModel`, `RouteModel`, `FuelModel`, …).

The full pipeline is orchestrated by `FlightPlanImportService` (shared with US121; US121 adds file import and EAPLI persistence on top).

Sources:

- [Informal + formal spec (LPROG)](../../../lprog-core-flight-dsl/docs/US120.md)
- [US121 import (downstream)](../../../lprog-core-flight-dsl/docs/US121.md)

## 4. Design

### 4.1 Validation pipeline

```
CharStream / .flight file
    → FlightPlanImportService
        → CoreFlightDSLLexer + DslErrorCollector (LEXICAL)
        → CoreFlightDSLParser + DslErrorCollector (SYNTACTIC)
        → SegmentStructureListener (listener)
        → FlightPlanBuilderVisitor (visitor) → FlightPlanModel
        → SemanticValidator
    → FlightPlanImportResult (ok + plan, or issues)
```

| Component | Role |
|-----------|------|
| `CoreFlightDSL.g4` | Formal ANTLR grammar |
| `DslErrorCollector` | Lexical/syntactic diagnostics with positions |
| `SegmentStructureListener` | Counts segments per leg on the parse tree |
| `FlightPlanBuilderVisitor` | Builds `FlightPlanModel` from the parse tree |
| `SemanticValidator` | Business rules on the model |
| `ImportIssue` / `ImportPhase` | Structured error reporting |

### 4.2 CLI

```bash
cd lprog-core-flight-dsl
mvn clean package
mvn exec:java "-Dexec.mainClass=pt.isep.sem4pi.coreflightdsl.CoreFlightDslCli" "-Dexec.args=src/test/resources/valid.flight"
```

Sample files:

| File | Expected |
|------|----------|
| `valid.flight` | Success |
| `invalid-syntax.flight` | `[SYNTACTIC]` (or `[LEXICAL]`) with line/column |
| `invalid-lexical.flight` | `[LEXICAL]` with line/column |
| `invalid-semantic-airports.flight` | `[SEMANTIC]` messages |

## 5. Implementation

Module: `lprog-core-flight-dsl`

| Layer | Classes |
|-------|---------|
| Grammar | `src/main/antlr4/CoreFlightDSL.g4` |
| Lexical/syntactic | `DslErrorCollector`, `ImportIssue` |
| Parse tree | `SegmentStructureListener`, `FlightPlanBuilderVisitor` |
| Domain model | `domain.FlightPlanModel`, `LegModel`, `SegmentModel`, `SemanticValidator`, … |
| Orchestration | `FlightPlanImportService` (also used by US121) |

## 6. Tests

```bash
cd lprog-core-flight-dsl && mvn -B test
```

Evidence: `FlightPlanImportServiceTest` (same pipeline exercised for validation).

## 7. LPROG evaluation mapping

| Rubric column | Evidence |
|---------------|----------|
| Informal spec | [US120.md](../../../lprog-core-flight-dsl/docs/US120.md) §1–2 |
| ANTLR grammar | `CoreFlightDSL.g4` |
| Lexer / parser | `CoreFlightDSLLexer`, `CoreFlightDSLParser` |
| Lexical errors | `DslErrorCollector(LEXICAL)`; `invalid-lexical.flight` |
| Syntax errors | `DslErrorCollector(SYNTACTIC)`; `invalid-syntax.flight` |
| Listener + visitor | `SegmentStructureListener` + `FlightPlanBuilderVisitor` |
| Semantic validation | `SemanticValidator` |
| Internal model | `FlightPlanModel` |
| Error messages | `ImportIssue` with `ImportPhase`, line, column |
