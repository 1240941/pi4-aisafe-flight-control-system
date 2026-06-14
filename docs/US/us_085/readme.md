# US085 — Test/validate flight plan

## 1. Context

US085 introduces the validation/test execution of an already created flight plan from the pilot perspective.
The use case combines:

- authorization and remote execution constraints (Pilot role on backoffice console);
- Core Flight DSL validation pipeline (lexical, syntactic, semantic);
- operational safety checks (fuel, altitude, weather);
- C physics simulation via `ProcessBuilder` (AC3);
- domain status/reporting after execution.

The codebase reuses flight-plan import and DSL validation from `flightplanmanagement` and `lprog-core-flight-dsl`. US085 adds the `flightplanvalidation` package, physics adapter, and plan status transitions (`VALIDATED` / `TESTED`).

### 1.1 List of issues

Analysis:

- define the aggregate/application boundary for "test execution result" (domain object vs read model);
- define if validation is all-or-nothing with a single final report or supports partial sections;
- define the stale-result policy when weather data changes (AC5);
- define the exact ownership rule in AC7 ("assigned pilot OR same company");
- define how to bridge Java application services with the C component (process, FFI, or service wrapper);
- define required airport/area lookup path for destination minimum fuel requirements.

Design:

- `ValidateFlightPlanController` + `ValidateFlightPlanService` in `flightplanvalidation.application`.
- DSL validation via `pt.isep.sem4pi.coreflightdsl.FlightPlanImportService.importFromPath` (US081/US083).
- Physics/safety via `CPhysicsValidationAdapter` → `ProcessFlightSimulatorAdapter` (SCOMP `simulator` binary).
- Repository access through existing `*RepositoryProvider` classes and `PersistenceContext` factory configuration.
- Domain aggregates stay persistence-agnostic; deploy uses `*DTO` + `*Mapper`.

Implement:

- done — `ValidateFlightPlanController` / `ValidateFlightPlanService`; backoffice UI and remote TCP (`VALIDATE` via US086).
- `simulator.enabled=true` in default `application.properties`; path points to `SCOMP/Sprint2/simulator`.

Test:

- done (`ValidateFlightPlanServiceTest`, `ValidateFlightPlanControllerTest`, `SimulationReportParserTest`, `FlightPlanValidationReportTest`, repository tests for `findRegisteredByFlightDesignator`).

## 2. Requirements

**US085** As Pilot, I want to test/validate a flight I have made.

### Acceptance criteria (provided)

- **AC1** Role-Based Access Control and Remote Access.
- **AC2** Integrated DSL Validation (lexical/syntactic/semantic, meaningful errors).
- **AC3** Core test component implemented in C (drag/lift mechanics).
- **AC4** Fuel and altitude safety verification (destination area minimum fuel and route altitude constraints).
- **AC5** Environmental/weather integration, with invalidation of previous test results when weather context changes.
- **AC6** Status management and report generation (success => `VALIDATED`; failure => detailed violations).
- **AC7** Data consistency with aircraft model characteristics and pilot/company authorization scope.

### Dependencies/References

- Core Flight DSL pipeline (`lprog-core-flight-dsl`);
- Registered flight plan (US080) and imported DSL summary (US121) in `flightplanmanagement`;
- Aircraft model characteristics (US055);
- Air control area minimum fuel (US050);
- Weather data (US041/US042, US082);
- SCOMP simulator (`SCOMP/sim_main.c`, `simulation_report.txt`).

## 3. Analysis

### 3.1 Scope and actor

Primary actor: **Pilot**.

Goal: execute a technical and semantic validation for an existing **registered** flight plan (by **flight designator**) and obtain a deterministic report with pass/fail and violations.

Preconditions:

- authenticated user has `PILOT` role (AC1);
- registered flight plan exists;
- pilot is assigned to the plan **or** belongs to the route company (AC7);
- imported DSL plan linked to the same designator with `sourcePath`;
- server can access route, fleet aircraft, model, airport, area, and weather data.

Postconditions:

- full success: `PlanStatus.VALIDATED` and `PlanTestStatus.TESTED` (AC6);
- physics failure: `PlanTestStatus.TESTED`, status unchanged;
- earlier gate failure: plan status unchanged, structured failure report (AC6).

### 3.2 Validation pipeline (implemented order)

1. **Load registered plan** — `FlightPlanRepository.findRegisteredByFlightDesignator`.
2. **Route exists** — `FlightRouteRepository.findByRouteName`.
3. **Actor is pilot** — `DomainUserRepository.findPilotByEmail`.
4. **Ownership** — assigned pilot email **or** same company as route (AC7).
5. **DSL gate** — reload `.lprog` via `FlightPlanImportService.importFromPath` (AC2).
6. **Fleet aircraft + model** — registration in company fleet; model lookup (AC7).
7. **Fuel + certification** — fuel ≤ model capacity; pilot certified for model (AC4, AC7).
8. **Destination fuel + altitude** — fuel ≥ area `minFuelAtArrival`; `serviceCeiling > 0`; simulator profile max altitude ≤ service ceiling (AC4).
9. **Weather** — data exists for destination area on departure day; stale check vs `weatherDataIds` on `VALIDATED` plans (AC5); snapshot id recorded and linked on success.
10. **Physics** — `CPhysicsValidationAdapter` runs SCOMP simulator on generated JSON (AC3).
11. **Decision** — `VALIDATED`+`TESTED` on full pass; `TESTED` only if physics fails after earlier gates passed.

### 3.3 Error reporting model

Issue scopes include: `DSL_LEXICAL`, `DSL_SYNTACTIC`, `DSL_SEMANTIC`, `SAFETY_FUEL`, `SAFETY_ALTITUDE`, `PHYSICS_FEASIBILITY`, `AUTHORIZATION`, `OWNERSHIP_SCOPE`, `DATA_MISSING`, `WEATHER_STALE`, plus simulator codes (`SIMULATOR_DISABLED`, `SIMULATOR_TIMEOUT`, …).

### 3.4 Open points (not fully implemented)

- **AC5 on US082 path**: `AddWeatherDataToFlightPlanService` voids tests when weather is added; US085 blocks re-validation when `VALIDATED` plan `weatherDataIds` do not match the current snapshot.
- **JSON writer MVP**: `FlightPlanSimulatorJsonWriter` uses a fixed classpath template (aligned with `SCOMP/Sprint2/flight_plan.json`); only designator, time, fuel, dep/arr IATA come from the registered plan.
- **AC1 remote/TCP client**: `pilot_client` menu **4** Validate (`VALIDATE;designator`) and backoffice console.

## 4. Design

Adopted solution:

- `ValidateFlightPlanUI` (backoffice, pilot menu) → `ValidateFlightPlanController` → `ValidateFlightPlanService`.
- DSL re-validation from `ImportedFlightPlan.sourcePath` (US121), not from in-memory DSL text.
- Physics via `ProcessFlightSimulatorAdapter`: `ProcessBuilder` + `flight_plan.json` + `simulation_report.txt` parser; **SCOMP/Sprint2** binary; on Windows Java invokes `wsl bash -lc`.
- `simulator.enabled=true` with path to `SCOMP/Sprint2/simulator` (build with `make` in that folder).

### 4.1. Realization

![class diagram](./design/svg/US085-CD.svg "Class Diagram")
![sequence diagram](./design/svg/US085-SD.svg "Sequence Diagram")

Sources:

- [Domain model (analysis)](./analysis/DM.puml)
- [Class diagram source](./design/puml/US085-CD.puml)
- [Sequence diagram source](./design/puml/US085-SD.puml)

Regenerate design SVG (from repository root):

```bash
java -jar libs/plantuml.jar -tsvg -o "docs/US/us_085/design/svg" "docs/US/us_085/design/puml/US085-CD.puml" "docs/US/us_085/design/puml/US085-SD.puml"
```

### 4.2. Acceptance Tests

| ID | Scenario | AC | Automated test (representative) |
|----|----------|-----|--------------------------------|
| T1 | Non-pilot rejected | AC1 | `ValidateFlightPlanControllerTest.validateRequiresPilotRole` |
| T2 | Pilot outside ownership scope | AC7 | `ValidateFlightPlanServiceTest.rejectsPilotOutsideOwnershipScope` |
| T3 | DSL errors / missing import | AC2 | `failsWhenNoImportedDslPlanExists`, `failsWhenDslFileIsInvalid` |
| T4 | Physics adapter reports fail | AC3 | `marksPlanTestedWhenPhysicsFails` |
| T5 | Insufficient destination fuel | AC4 | `failsWhenFuelBelowDestinationMinimum` |
| T6 | Service ceiling not configured | AC4 | covered via model stubs |
| T7 | Full success → VALIDATED | AC6 | `validatesPlanWhenAllGatesPass` |
| T8 | Weather missing | AC5 | `failsWhenWeatherDataMissing` (staleness TBD) |

## 5. Implementation

Package `eapli.aicontrol.flightplanvalidation`:

| Layer | Components |
|-------|------------|
| Domain | `ValidationIssue`, `FlightPlanValidationReport` |
| Application | `ValidateFlightPlanController`, `ValidateFlightPlanService` |
| Ports | `CPhysicsValidationAdapter`, `PhysicsValidationInput`, `PhysicsValidationResult` |
| Infrastructure | `ProcessFlightSimulatorAdapter`, `SimulationReportParser`, `FlightPlanSimulatorJsonWriter` |
| Resources | `flightplanvalidation/simulator_plan_template.json`, test fixtures `simulation_report_*.txt` |

Persistence / cross-cutting:

- `FlightPlanRepository.findRegisteredByFlightDesignator`, `saveRegistered`
- `FlightPlan.withStatus(PlanStatus, PlanTestStatus)`
- `AppSettings`: `simulator.enabled`, `simulator.executable`, `simulator.timeoutSeconds`

Presentation:

- `ValidateFlightPlanUI` — backoffice menu **Flight Plans > Validate flight plan**

## 6. Integration / Demonstration

Build and tests (from `eapli.base`):

```bash
mvn -B -pl aicontrol.app.backoffice.console -am clean verify
```

Manual flow (pilot):

1. Import DSL plan (US121) and register plan (US080) with same designator.
2. Login as pilot with ownership (assigned or same company).
3. **Flight Plans > Validate flight plan** → enter designator.

Build Sprint2 simulator (WSL):

```bash
cd /mnt/c/Users/franc/Desktop/sem4pi2526-sem4pi2526_2de2/SCOMP/Sprint2
make
./simulator flight_plan.json
```

On **Windows**, the Java app can stay in PowerShell/IDE — `ProcessFlightSimulatorAdapter` calls `wsl` automatically. Ensure WSL is installed and the binary exists at the path in `application.properties`.

## 7. Observations

- Registered plans (US080) and imported DSL summaries (US121) are linked by **flight designator**.
- C integration is **file-based** (JSON in, `simulation_report.txt` out); Java does not embed physics logic.
- Diagrams reflect the implemented MVP. Remaining work: full DSL→JSON mapping for simulator input; complete AC5 staleness on all validation paths.
