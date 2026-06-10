# US 080

## 1. Context

US080 introduces **interactive flight-plan registration** by a **Pilot** for an existing **flight route**.
The pilot supplies operational data (aircraft, departure schedule, fuel load, assigned pilot) while the
system creates a new **`FlightPlan`** in **`DRAFT`** status. A **multi-step validation** process
(lexical/syntactic/semantic, physics, weather, company scope) is **out of scope** for this story and
belongs to **US085** (and related LPROG/US120–US121 work).

The use case sits between catalog/route management (US010 / route stories) and plan lifecycle stories
(US085 validate, US121 import from DSL file).

### 1.1 List of issues

Analysis:
- Clarify the difference between **US080 (register / create)** and **US121 (import from file)**.
- Identify mandatory inputs vs global DM attributes (`FlightPlan`, `FlightRoute`, `Pilot`, `Aircraft`).
- Define **company-consistency** rules: route company, aircraft company, assigned pilot company.
- Fix initial lifecycle values: **`PlanStatus.DRAFT`**, **`PlanTestStatus.NOT_TESTED`**.
- Distinguish **US080 registered `FlightPlan`** from **US121 `ImportedFlightPlan`** (separate persistence tables).

Design:
- `RegisterFlightPlanController` + `RegisterFlightPlanService` in `flightplanmanagement.application`.
- Domain aggregate **`FlightPlan`** (registered plan) with route, aircraft, schedule, fuel, pilot — plain POJO, no JPA annotations.
- Repositories: `FlightPlanRepository.saveRegistered` / `existsByFlightDesignator`, plus `FlightRouteRepository`, `FleetAircraftRepository`, `DomainUserRepository`.
- **`FlightPlanRepositoryProvider`** resolves repository from configured `RepositoryFactory`.
- Persistence: **`InMemoryRepositoryFactory`** (dev/tests) or **`JpaRepositoryFactory`** (deploy) via **`RegisteredFlightPlanDTO`** + **`RegisteredFlightPlanMapper`**.
- Console UI under **Flight Plans >** for `PILOT`.

Implement:
- Persist draft plans; reject invalid references and cross-company assignments.
- Do **not** transition to `VALIDATED` in US080 (US085 only).
- Reuse framework auth (`ensureAuthenticatedUserHasAnyOf(PILOT)`).

Test:
- Service tests for happy path, unknown route, wrong-company pilot/aircraft, invalid fuel.
- Controller tests for authorization.
- Persistence tests: `InMemoryRegisteredFlightPlanRepositoryTest`, `JpaRegisteredFlightPlanRepositoryTest`, `RegisteredFlightPlanMapperTest`.

## 2. Requirements

**US080** As a Pilot, I want to register a flight plan for a route. I must add the aircraft, departure date/time, fuel quantity, and pilot. The pilot must be of the route’s company. Flight plan status is set to **draft** when created and must undergo a multi-step validation process.

Additional clarifications:

- Multi-step validation is **not** part of US080; it is handled by **US085** (after the plan exists in **draft**).
- Creating a plan from a **DSL file** is **US121** (Core Flight DSL / LPROG), not this interactive registration flow.
- Domain shape and correlations follow the global DM and **US010** (`FlightPlan`, `FlightRoute`, `Flight`, `Pilot`, `Aircraft`).

**Acceptance Criteria:**

- US080.1 Only `PILOT` is authorized to register a flight plan.
- US080.2 Registration targets an existing `FlightRoute`.
- US080.3 The route must be `ACTIVE` (not suspended).
- US080.4 The user must supply aircraft registration; the aircraft must belong to the same air transport company as the route.
- US080.5 The user must supply departure date/time; invalid values are rejected.
- US080.6 The user must supply fuel quantity (strictly positive).
- US080.7 The user must supply assigned pilot email; that pilot must be active and belong to the route’s company.
- US080.8 On success, `PlanStatus` is `DRAFT` and `PlanTestStatus` is `NOT_TESTED`.
- US080.9 Registration does not run the multi-step validation pipeline (US085).
- US080.10 Duplicate plan identity (e.g. flight designator already registered) is rejected.
- US080.11 Clear errors for unknown route, unknown aircraft, unknown pilot, or company mismatch.

## 3. Analysis

US080 is a **write** use case: a **`Pilot`** registers a **`FlightPlan`** for an existing **`FlightRoute`**
by supplying aircraft, departure schedule, fuel load, and assigned pilot. The plan is persisted in
**`PlanStatus.DRAFT`** with **`PlanTestStatus.NOT_TESTED`**. Multi-step validation belongs to **US085**;
file-based creation belongs to **US121**.

Main analysis decisions:

- Only **`PILOT`** may register; enforce `ensureAuthenticatedUserHasAnyOf(AiControlRoles.PILOT)` before persistence.
- Use **only** concepts from the main DM in domain diagrams (same rule as US043).
- Anchor registration on an existing **`FlightRoute`** with **`RouteStatus.ACTIVE`**; **`FlightRoute` does not aggregate `FlightPlan`** (US010 **FR4**).
- Compose on **`FlightPlan`**: **`RouteName`**, **`FuelLoad`**, **`PilotEmail`**, **`FlightDesignator`** (when used); set **`PlanStatus.DRAFT`** and **`PlanTestStatus.NOT_TESTED`** on create.
- Reference **`Aircraft`** by **`AircraftRegistration`**; **`AirTransportCompanyName`** on aircraft and route must match.
- Capture departure via **`Flight`** / **`DepartureSlot`** / **`DepartureDateTime`**, not as extra attributes on **`FlightPlan`** (US010 **F5**).
- Assigned **`Pilot`** (via **`PilotEmail`**) must be **`PilotStatus.ACTIVE`** and belong to the route’s **`AirTransportCompany`** (US010 **P2**, **F5**).
- Reject unknown route, aircraft, or pilot; reject company mismatch and duplicate plan identity.
- Do **not** run US085 validation or set **`PlanStatus.VALIDATED`** in this use case.
- **US080** persists **`FlightPlan`** in **`REGISTERED_FLIGHT_PLAN`**; **US121** persists **`ImportedFlightPlan`** in **`FLIGHT_PLAN`** (same `FlightPlanRepository` interface, different methods).
- Repository contracts depend only on interfaces; storage is selected by **`RepositoryFactory`** configuration.

Sources:

- [Domain model (analysis)](./analysis/DM.puml)
- [Global domain model](../../global-artifacts/puml/DM.puml)
- [US010 domain rules](../us_010/readme.md) (§3.11–3.13)
- [US085 validation design](../us_085/design/puml/US085-CD.puml) (downstream)
- [US121 import (LPROG)](../../../lprog-core-flight-dsl/docs/US121.md) (alternate creation path)

## 4. Design

The use case is realized with standard layering:

- `RegisterFlightPlanUI`: collects route, flight designator, aircraft registration, departure date/time, fuel quantity, and assigned pilot email.
- `RegisterFlightPlanController`: enforces `PILOT` role, then delegates to the service.
- `RegisterFlightPlanService`: validates route, aircraft, assigned pilot, fuel, and uniqueness; creates `FlightPlan` with `DRAFT` / `NOT_TESTED`; persists via `FlightPlanRepository.saveRegistered`.
- `FlightRouteRepository`: loads route and checks `RouteStatus.ACTIVE`.
- `FleetAircraftRepository`: confirms aircraft belongs to the route’s company (`findByRegistrationAndCompany`).
- `DomainUserRepository`: loads assigned `Pilot` and checks `PilotStatus` and company alignment.
- `FlightPlanRepositoryProvider` → `PersistenceContext.repositories().flightPlans()` (**`InMemoryFlightPlanRepository`** or **`JpaFlightPlanRepository`**).
- Deploy persistence: **`RegisteredFlightPlanDTO`** + **`RegisteredFlightPlanMapper`** + Hibernate + **`persistence.xml`** (PostgreSQL).

Departure schedule is stored on the registered plan as **`departureDateTime`** (application-level validation; US010 **F5** alignment for future `Flight` linkage).

### 4.1 Realization

![Class Diagram](svg/class-diagram.svg)
![Sequence Diagram](svg/sequence-diagram.svg)

Sources:

- [Class diagram source](./design/class-diagram.puml)
- [Sequence diagram source](./design/sequence-diagram.puml)

### 4.2 Acceptance Tests

> To be completed after implementation.

## 5. Implementation

Application (`aicontrol.core`):

- `RegisterFlightPlanController`, `RegisterFlightPlanService`, `FlightPlanRepositoryProvider`
- `FlightPlan` domain (no `@Entity`)

Persistence (`aicontrol.persistence.impl`):

- `InMemoryFlightPlanRepository` / `JpaFlightPlanRepository` — `saveRegistered`, `existsByFlightDesignator`
- `RegisteredFlightPlanDTO`, `RegisteredFlightPlanMapper` — table **`REGISTERED_FLIGHT_PLAN`**

Presentation:

- `RegisterFlightPlanUI` (pilot menu)

## 6. Integration / Demonstration

Run from `eapli.base`:

```bash
mvn -B -pl aicontrol.app.backoffice.console -am verify
```

Pilot bootstrap example: `pilot.demo@aisafe.com` / `Password1` (see project bootstrap).

## 7. Observations

- US080 is the **authoring** story; US085 is the **certification** story. Keeping them separate avoids
  duplicating LPROG/physics adapters in the register flow.
- Diagrams reflect **InMemory** dev + **JPA/PostgreSQL** deploy; legacy JDBC `H2*Repository` and `~/eapliaicontrol` are removed.
- US080 and US121 share **`FlightPlanRepository`** but use **different tables** and domain types (`FlightPlan` vs `ImportedFlightPlan`).
- Open decisions for design:
  - business identifier: `flightId` vs `flightDesignator` vs route-derived id;
  - whether departure must match an existing **`Flight`** / **`DepartureSlot`** on the route;
  - fuel unit in UI vs **`FuelLoad`** in the DM;
  - whether the assigned pilot must be certified on the aircraft model (US075);
  - coexistence of US080 form registration and US121 file import on the same plan identity.
