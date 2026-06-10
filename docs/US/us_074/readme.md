# US 074

## 1. Context

US074 allows an **Air Transport Company Collaborator** to **deactivate a flight route from a given date onwards**. The route remains available for flights scheduled **before** that date; new regular or charter flights on the route must not be created from the deactivation date onwards. The feature is available through the **Air Transport Company App** over **TCP** (no direct database access from the client).

### 1.1 List of issues

Analysis:

- Keep **FlightRoute** as a pure domain aggregate and model deactivation scheduling without coupling domain behavior to JPA annotations.
- Define **DeactivationEffectiveDate** and how scheduled deactivation differs from **SUSPENDED**.
- Determine how to detect **planned flights** after the given date on the **Flight** aggregate (**RouteName**, **DepartureDateTime**).
- Confirm company scoping: only routes owned by the authenticated collaborator’s **Air Transport Company**.
- Separate storage concerns by repository contracts so the same use case works with both in-memory and deployed persistence modes.

Design:

- Specify ATCC-facing **controller → service → repositories** flow (as in US070 / US075).
- Model **AuthorizationService** (role + active clearance) and **RemoteAccessAuditLog** for remote requests.
- Define **FlightPlanRepository.existsRegisteredDepartureStrictlyAfter** for cross-aggregate validation (registered plans from **US080**).
- Use **InMemoryRepositoryFactory** for local development/tests (in-memory Java collections, no file-based H2 for domain data).
- Use **JpaRepositoryFactory** for deployment with PostgreSQL + Hibernate + `persistence.xml`.
- Persist through **`*DTO` + `*Mapper`** components so domain classes stay persistence-agnostic.

Implement:

- Extend **FlightRoute** with scheduled deactivation and application service.
- Add repository contracts and H2 (or configured) persistence.
- Wire Air Transport Company App (TCP) to the controller; log remote deactivation requests.

Test:

- Service tests for happy path, missing clearance, unknown route, wrong company, planned-flight conflict, invalid date.
- Controller tests for ATCC authorization, session, remote audit log, default constructor wiring.
- Domain tests for `scheduleDeactivation`, `isAvailableForDepartureOn`, and `RouteStatus.DEACTIVATION_SCHEDULED`.
- Persistence tests: `DeactivateFlightRouteIntegrationTest` (InMemory), `InMemoryRegisteredFlightPlanRepositoryTest`, `JpaRegisteredFlightPlanRepositoryTest`, `FlightRouteMapperTest`.
- **US074.4** also covered in `RegisterFlightPlanServiceTest` (departure on/after deactivation date).

## 2. Requirements

**US074** As an **Air Transport Company Collaborator**, I want to **deactivate a flight route from a given date onwards**.

Additional clarifications:

- Deactivation is **scheduled** from a **future** calendar date; it does not delete the route or existing flights.
- **FlightRoute** does not own **Flight** instances (US010); conflict checks read the **Flight** aggregate via a repository.
- **AC4** is enforced in US074 when scheduling deactivation and must also be enforced when **creating** new flights (future use case).
- Remote access uses the **Air Transport Company App** and **TCP** only; the client must not access the database directly.

**Acceptance Criteria:**

- US074.1 Only users with the role **Air Transport Company Collaborator** may deactivate a route; the user must be authenticated with **active security clearance** and may only deactivate routes belonging to **their** air transport company.
- US074.2 The system must allow specifying a **future** deactivation date that is a **valid calendar** value.
- US074.3 If **planned flights** exist on the route **after** the deactivation date, deactivation must be **blocked** with a meaningful error message.
- US074.4 After scheduling deactivation, **no new** regular or charter flights may be created on that route from the deactivation date onwards; flights **before** that date remain allowed.
- US074.5 On success, **FlightRoute** status (e.g. **RouteStatus**) and related state must reflect scheduled deactivation; relationships with **AirTransportCompany** and existing **Flight** instances stay consistent with the domain model.
- US074.6 The functionality must be available remotely via the **Air Transport Company App** over **TCP**; remote deactivation requests must be **logged**.
- US074.7 Deactivation state must be **persisted**; attempts on a non-existent route or a route not owned by the user’s company must fail with a validation error.

## 3. Analysis

The **FlightRoute** aggregate root (US010 / US073) composes **RouteName**, **AirTransportCompanyName**, airport identifiers, and **RouteStatus**. US074 adds **DeactivationEffectiveDate** (`LocalDate`) and extends **RouteStatus** with **DEACTIVATION_SCHEDULED** when a future deactivation is recorded. **ACTIVE** and **SUSPENDED** from US010 remain; **SUSPENDED** is for operational suspension unrelated to this user story.

**Flight** is a separate aggregate: it references **RouteName** and holds **DepartureSlot** / **DepartureDateTime**. US074 does not modify existing flights; the application layer queries whether any planned departure on the route occurs **strictly after** the requested deactivation date (**US074.3**). Company scope is resolved from the authenticated ATCC (same pattern as **US070**): compare **FlightRoute** company name with the collaborator’s company.

Given the deployment strategy, analysis separates business logic from storage technology:

- Domain/application depend on repository interfaces only.
- Local development and tests run with **InMemoryRepositoryFactory** using in-memory collections.
- Deployment uses **JpaRepositoryFactory** with PostgreSQL, Hibernate and `persistence.xml`.
- JPA persistence is mediated by **`*DTO` and `*Mapper`** artifacts, not by mapping domain classes directly as JPA entities.

Main analysis decisions:

- Enforce **US074.3** via `FlightPlanRepository.existsRegisteredDepartureStrictlyAfter(routeName, effectiveFrom)` before mutating the route (same persistence as **US080** registered plans).
- Implement **US074.4** in the domain with `FlightRoute.isAvailableForDepartureOn(date)` and in future **CreateFlight** services (`departureDate >= effectiveFrom` ⇒ reject when **DEACTIVATION_SCHEDULED**).
- Require **effectiveFrom** strictly after the current date at command time (**US074.2**).
- Fail if route is missing or `companyName` does not match the collaborator (**US074.1**, **US074.7**).
- Log remote requests at the controller/application boundary (**US074.6**), not inside signal handlers or domain entities.

![Domain Model](svg\DM.svg)

Sources:

- [Domain model](./analysis/DM.puml)
- [Class diagram source](./design/class-diagram.puml)
- [Sequence diagram source](./design/sequence-diagram.puml)

*(Optional: add rendered SVGs under `./svg/` and embed them here, following the US070 pattern.)*

## 4. Design

The use case is realized with clear layering:

- `DeactivateFlightRouteController`: ATCC entry point (Air Transport Company App / TCP); enforces authentication and clearance; logs remote request (**US074.6**).
- `DeactivateFlightRouteService`: resolves collaborator company, validates date (**US074.2**), loads route, checks ownership (**US074.1**, **US074.7**), checks planned flights (**US074.3**), calls `FlightRoute.scheduleDeactivation`, persists (**US074.5**, **US074.7**).
- `FlightRouteRepository`: `findByRouteName`, `save`.
- `FlightPlanRepository`: `existsRegisteredDepartureStrictlyAfter` for **US074.3** (registered `FlightPlan` departures from **US080**).
- `AirTransportCompanyCollaboratorRepository` (or `DomainUserRepository`): company scope for the authenticated ATCC.
- `RemoteAccessAuditLog`: audit port for remote deactivation.
- `RepositoryFactory` strategy:
  - **InMemoryRepositoryFactory** for local dev/tests.
  - **JpaRepositoryFactory** for deployment.
- Deployment persistence stack:
  - PostgreSQL + Hibernate + `persistence.xml`
  - `FlightRouteDTO` + `FlightRouteMapper`; registered plans use `RegisteredFlightPlanDTO` + `RegisteredFlightPlanMapper` (**US080**).

### 4.1 Realization

![Class Diagram](svg\class-diagram.svg)
![Sequence Diagram](svg\sequence-diagram.svg)

Sources:

- [Class diagram source](./design/class-diagram.puml)
- [Sequence diagram source](./design/sequence-diagram.puml)

### 4.2 Acceptance Tests (business rules)

The tests below document **business rules** exercised in the **application service** and **domain** layers. Controller tests (auth/session/audit) and persistence integration tests are listed separately in §5.

**Test 1:** Schedule deactivation for an own-company route when clearance is valid and no registered departure exists strictly after the date.

**Refers to Acceptance Criteria:** US074.1, US074.2, US074.5, US074.7

```java
@Test
void schedulesDeactivationForOwnCompanyRoute() {
    final FlightRoute route = new FlightRoute(ROUTE, COMPANY, "OPO", "LPPR", "VSE", "LPVZ");
    when(userRepo.hasValidSecurityClearanceForUserEmail(EMAIL)).thenReturn(true);
    when(userRepo.airTransportCompanyNameForUserEmail(EMAIL)).thenReturn(Optional.of(COMPANY));
    when(routeRepo.findByRouteName(ROUTE)).thenReturn(Optional.of(route));
    when(flightPlanRepo.existsRegisteredDepartureStrictlyAfter(ROUTE, LocalDate.of(2026, 9, 1))).thenReturn(false);
    when(routeRepo.save(any(FlightRoute.class))).thenAnswer(inv -> inv.getArgument(0));

    final FlightRoute result = service.deactivateRouteForMyCompany(ROUTE, LocalDate.of(2026, 9, 1), EMAIL);

    assertEquals(RouteStatus.DEACTIVATION_SCHEDULED, result.status());
    assertEquals(LocalDate.of(2026, 9, 1), result.deactivationEffectiveDate().orElseThrow());
}
```

**Source:** `eapli.base/aicontrol.core/src/test/java/eapli/aicontrol/flightroutemanagement/application/DeactivateFlightRouteServiceTest.java`

**Test 2:** Block deactivation when a registered flight plan (US080) departs strictly after the requested date.

**Refers to Acceptance Criteria:** US074.3

```java
@Test
void rejectsWhenPlannedFlightsExistAfterDate() {
    final FlightRoute route = new FlightRoute(ROUTE, COMPANY, "OPO", "LPPR", "VSE", "LPVZ");
    when(userRepo.hasValidSecurityClearanceForUserEmail(EMAIL)).thenReturn(true);
    when(userRepo.airTransportCompanyNameForUserEmail(EMAIL)).thenReturn(Optional.of(COMPANY));
    when(routeRepo.findByRouteName(ROUTE)).thenReturn(Optional.of(route));
    when(flightPlanRepo.existsRegisteredDepartureStrictlyAfter(ROUTE, LocalDate.of(2026, 9, 1))).thenReturn(true);

    assertThrows(IllegalArgumentException.class,
            () -> service.deactivateRouteForMyCompany(ROUTE, LocalDate.of(2026, 9, 1), EMAIL));
    verify(routeRepo, never()).save(any());
}
```

**Source:** `eapli.base/aicontrol.core/src/test/java/eapli/aicontrol/flightroutemanagement/application/DeactivateFlightRouteServiceTest.java`

**Test 3:** Reject deactivation without active security clearance.

**Refers to Acceptance Criteria:** US074.1

```java
@Test
void rejectsWithoutSecurityClearance() {
    when(userRepo.hasValidSecurityClearanceForUserEmail(EMAIL)).thenReturn(false);
    assertThrows(IllegalArgumentException.class,
            () -> service.deactivateRouteForMyCompany(ROUTE, LocalDate.of(2026, 9, 1), EMAIL));
    verify(routeRepo, never()).save(any());
}
```

**Source:** `eapli.base/aicontrol.core/src/test/java/eapli/aicontrol/flightroutemanagement/application/DeactivateFlightRouteServiceTest.java`

**Test 4:** Domain — future deactivation date required; only **ACTIVE** routes can be scheduled.

**Refers to Acceptance Criteria:** US074.2, US074.5

```java
@Test
void scheduleDeactivationRejectsPastOrTodayDate() {
    DomainClock.setClock(Clock.fixed(LocalDate.of(2026, 6, 1).atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC));
    try {
        final FlightRoute route = new FlightRoute("AI111", "AISafe", "OPO", "LPPR", "VSE", "LPVZ");
        assertThrows(IllegalArgumentException.class, () -> route.scheduleDeactivation(LocalDate.of(2026, 6, 1)));
        assertThrows(IllegalArgumentException.class, () -> route.scheduleDeactivation(LocalDate.of(2026, 5, 1)));
    } finally {
        DomainClock.reset();
    }
}
```

**Source:** `eapli.base/aicontrol.core/src/test/java/eapli/aicontrol/flightroutemanagement/domain/FlightRouteTest.java`

**Test 5:** Domain — `isAvailableForDepartureOn` allows departures before the effective date and blocks from that date onwards (**US074.4**).

**Refers to Acceptance Criteria:** US074.4, US074.5

```java
@Test
void isAvailableForDepartureOnHonoursDeactivationSchedule() {
    final FlightRoute route = new FlightRoute("AI110", "AISafe", "OPO", "LPPR", "VSE", "LPVZ",
            RouteStatus.DEACTIVATION_SCHEDULED, LocalDate.of(2026, 8, 1));
    assertTrue(route.isAvailableForDepartureOn(LocalDate.of(2026, 7, 31)));
    assertFalse(route.isAvailableForDepartureOn(LocalDate.of(2026, 8, 1)));
}
```

**Source:** `eapli.base/aicontrol.core/src/test/java/eapli/aicontrol/flightroutemanagement/domain/FlightRouteTest.java`

**Test 6:** **US074.4** enforced when registering a flight plan (**US080**) — reject departure on/after deactivation date; allow before.

**Refers to Acceptance Criteria:** US074.4

```java
@Test
void registerRejectsDepartureOnOrAfterDeactivationDate() {
    when(routeRepo.findByRouteName(ROUTE)).thenReturn(Optional.of(
            new FlightRoute(ROUTE, COMPANY, "OPO", "LPPR", "VSE", "LPVZ",
                    RouteStatus.DEACTIVATION_SCHEDULED, LocalDate.of(2026, 9, 1))));
    assertThrows(IllegalArgumentException.class, () ->
            service.registerFlightPlan(ROUTE, "AI0801", AIRCRAFT,
                    LocalDateTime.of(2026, 9, 1, 10, 0), 1000, "pilot@aisafe.com"));
}
```

**Source:** `eapli.base/aicontrol.core/src/test/java/eapli/aicontrol/flightplanmanagement/application/RegisterFlightPlanServiceTest.java`

**Test 7:** Controller — authorized ATCC request is audited and delegated to the service.

**Refers to Acceptance Criteria:** US074.1, US074.6

```java
@Test
void deactivateDelegatesWhenAuthorized() {
    // ... authz session with ATCC role ...
    final FlightRoute result = controller.deactivateRoute("AI101", LocalDate.of(2026, 9, 1));
    verify(auditLog).logRemoteRequest("atcc.aisafe@aisafe.com", "deactivateFlightRoute",
            "route=AI101, effectiveFrom=2026-09-01");
}
```

**Source:** `eapli.base/aicontrol.core/src/test/java/eapli/aicontrol/flightroutemanagement/application/DeactivateFlightRouteControllerTest.java`

## 5. Implementation

Main classes and paths in the repository:

| Layer | Files |
|--------|-------|
| UI (console) | `eapli.base/aicontrol.app.backoffice.console/.../flightroutemanagement/DeactivateFlightRouteUI.java` |
| Menu | `eapli.base/aicontrol.app.backoffice.console/.../presentation/MainMenu.java` (Flight Routes submenu) |
| Application | `DeactivateFlightRouteController.java`, `DeactivateFlightRouteService.java`, `FlightRouteRepositoryProvider.java`, `RemoteAccessAuditLog.java`, `LoggingRemoteAccessAuditLog.java` |
| Domain | `FlightRoute.java` (`scheduleDeactivation`, `isAvailableForDepartureOn`, `deactivationEffectiveDate`), `RouteStatus.DEACTIVATION_SCHEDULED` |
| Repository contracts | `FlightRouteRepository`, `FlightPlanRepository` (`existsRegisteredDepartureStrictlyAfter`), `DomainUserRepository` (`hasValidSecurityClearanceForUserEmail`) |
| Persistence (InMemory) | `InMemoryFlightRouteRepository`, `InMemoryFlightPlanRepository`, `InMemoryDomainUserRepository` via `InMemoryRepositoryFactory` |
| Persistence (JPA) | `JpaFlightRouteRepository`, `JpaFlightPlanRepository`, `JpaDomainUserRepository` via `JpaRepositoryFactory` |
| DTO / Mapper | `FlightRouteDTO` + `FlightRouteMapper` (`deactivationEffectiveDate`); `RegisteredFlightPlanDTO` + `RegisteredFlightPlanMapper` (**US080**) |
| **US074.4** (downstream) | `RegisterFlightPlanService` uses `FlightRoute.isAvailableForDepartureOn()` |

**Unit / integration tests:**

| Scope | Files |
|--------|-------|
| Service | `DeactivateFlightRouteServiceTest.java` |
| Controller | `DeactivateFlightRouteControllerTest.java`, `LoggingRemoteAccessAuditLogTest.java` |
| Domain | `FlightRouteTest.java`, `RouteStatusTest.java` |
| **US074.4** | `RegisterFlightPlanServiceTest.java` |
| InMemory integration | `DeactivateFlightRouteIntegrationTest.java` |
| Persistence | `InMemoryRegisteredFlightPlanRepositoryTest.java`, `JpaRegisteredFlightPlanRepositoryTest.java`, `FlightRouteMapperTest.java`, `InMemoryDomainUserRepositoryTest.java`, `JpaDomainUserRepositoryTest.java` |
| Test support | `PersistenceContextTestSupport.java`, `StubRepositoryFactory.java` |

**Design note:** implementation queries **registered flight plans** (**US080**) through `FlightPlanRepository`, not a separate `FlightRepository` facade. Class diagrams in `./design/` may still show the earlier `FlightRepository` abstraction.

## 6. Integration / Demonstration

Run from `eapli.base`:

```bash
mvn -B -pl aicontrol.app.backoffice.console -am verify
```

JaCoCo gate (domain + application ≥ 90%) is enforced on `aicontrol.core`; quick local check:

```bash
mvn -B -pl aicontrol.core -am verify -Dmaven.javadoc.skip=true
```

**Console demo (backoffice):**

1. Start the backoffice console application.
2. Authenticate as an **Air Transport Company Collaborator** with active security clearance (bootstrap example: see project bootstrap data).
3. Open **Flight Routes > Deactivate flight route**.
4. Enter route name (e.g. `AI201`) and a **future** deactivation date.
5. Confirm the route status becomes **DEACTIVATION_SCHEDULED** and that registering a plan (**US080**) on/after that date is rejected.

**Remote (TCP / Air Transport Company App):** `DeactivateFlightRouteController` is the use-case entry point; remote requests are logged via `RemoteAccessAuditLog` before delegation to the service.

## 7. Observations

- Diagrams reflect dual repository factory strategy (InMemory for local/test, JPA/PostgreSQL for deployment).
- Deployment persistence is Hibernate-based and mapped through `*DTO` + mapper classes; domain classes stay persistence-agnostic.
- **US074.3** reuses **US080** registered plans (`REGISTERED_FLIGHT_PLAN` table) via `FlightPlanRepository.existsRegisteredDepartureStrictlyAfter`.
- **US074.4** is enforced in `RegisterFlightPlanService` today; future **CreateFlight** use cases should call `FlightRoute.isAvailableForDepartureOn()`.
- Related: **US073** (create route), **US080** (registered plans / departure dates), **US075** (ATCC + TCP pattern), **US010** (aggregates).
