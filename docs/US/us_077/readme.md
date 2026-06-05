# US 077

## 1. Context

US077 allows an **Air Transport Company Collaborator (ATCC)** to mark a pilot as **inactive** in the
company's roster. A pilot with **registered flight plans** assigned (US080) cannot be deactivated.

The use case sits between pilot roster management (US075) and flight-plan lifecycle (US080/US085).
Roster status uses **`PilotStatus`** on the **`Pilot`** aggregate; global **`UserStatus`** is unchanged.

### 1.1 List of issues

Analysis:
- Confirm roster status uses **`PilotStatus`** (not global **`UserStatus`**).
- Confirm company scope from the authenticated ATCC profile.
- Confirm blocking rule: any row in **`REGISTERED_FLIGHT_PLAN`** with matching **`pilot_email`**.
- Distinguish **registered** plans (US080) from **imported** DSL summaries (US121).

Design:
- `DeactivatePilotController` + `DeactivatePilotService` in `pilotmanagement.application`.
- Domain behaviour **`Pilot.deactivate()`** sets **`PilotStatus.INACTIVE`**.
- **`PilotRepository.findByEmail`** / **`update`**; **`FlightPlanRepository.existsAssignedToPilotEmail`**.
- **`PilotRepositoryProvider`** and **`FlightPlanRepositoryProvider`** resolve repositories from **`RepositoryFactory`**.
- Persistence: **`InMemoryRepositoryFactory`** (dev/tests) or **`JpaRepositoryFactory`** (deploy) via **`PilotDTO`** + **`PilotMapper`** and **`RegisteredFlightPlanDTO`** (COUNT by `pilot_email`).
- Console UI under **Pilots >** for `AIR_TRANSPORT_COMPANY_COLLABORATOR`.

Implement:
- Reject unknown pilot, wrong company, already inactive pilot, or assigned registered plans.
- Persist inactive roster status via **`PilotRepository.update`**.
- Reuse framework auth (`ensureAuthenticatedUserHasAnyOf(AIR_TRANSPORT_COMPANY_COLLABORATOR)`).

Test:
- Service tests for happy path, not found, wrong company, already inactive, assigned plans, input validation.
- Controller tests for authorization and session email delegation.
- Integration test with in-memory repositories (`DeactivatePilotServiceIntegrationTest`).
- Persistence tests: `InMemoryPilotRepositoryTest`, `JpaPilotRepositoryTest`, `InMemoryRegisteredFlightPlanRepositoryTest`, `JpaRegisteredFlightPlanRepositoryTest` (`existsAssignedToPilotEmail`).

## 2. Requirements

**US077** As an Air Transport Company Collaborator, I want to make a pilot inactive in my company's roster. Cannot deactivate a pilot with flight plans assigned.

**Acceptance Criteria:**

- US077.1 Only **Air Transport Company Collaborators** may deactivate pilots.
- US077.2 Operation is scoped to the authenticated collaborator's company.
- US077.3 Pilot must exist in the company roster.
- US077.4 Pilot must currently be **`ACTIVE`** in roster (`PilotStatus`).
- US077.5 Cannot deactivate when any **registered** flight plan references the pilot email (US080).
- US077.6 On success, **`pilotStatus`** becomes **`INACTIVE`** and is persisted.

**Dependencies:**

- `US030` (authentication/authorization).
- `US075` (pilot registration).
- `US080` (registered flight plans with `pilotEmail`).

## 3. Analysis

US077 is a **write** use case: an **ATCC** deactivates a **`Pilot`** in the company roster by supplying
the pilot email. The system checks company scope, roster status, and cross-aggregate assignment rules
before calling **`Pilot.deactivate()`** and persisting via **`PilotRepository.update`**.

Main analysis decisions:

- Only **`AIR_TRANSPORT_COMPANY_COLLABORATOR`** may deactivate; enforce `ensureAuthenticatedUserHasAnyOf` before persistence.
- Company scope resolved from session email via **`DomainUserRepository.airTransportCompanyNameForUserEmail`**.
- **`Pilot`** roster lifecycle uses **`PilotStatus.ACTIVE`** / **`PilotStatus.INACTIVE`** (US075/US077).
- Blocking rule queries **`REGISTERED_FLIGHT_PLAN`** only; imported DSL plans (US121) do not block deactivation.
- Repository contracts depend only on interfaces; storage is selected by **`RepositoryFactory`** configuration.

Supporting artifacts:

- Domain model: `docs/US/us_077/analysis/puml/US077-DM.puml`
- Full domain model reference: `docs/US/us_010/puml/DM.puml`

## 4. Design

The use case is realized with standard layering:

- `DeactivatePilotUI`: collects pilot email; displays success or error message.
- `DeactivatePilotController`: enforces ATCC role, resolves session email, delegates to the service.
- `DeactivatePilotService`: validates company scope, pilot existence, roster status, and assigned plans; calls **`Pilot.deactivate()`**; persists via **`PilotRepository.update`**.
- `PilotRepository`: loads and updates roster **`Pilot`**.
- `FlightPlanRepository`: **`existsAssignedToPilotEmail`** on registered plans (US080 table).
- `DomainUserRepository`: resolves collaborator company scope.
- `PilotRepositoryProvider` / `FlightPlanRepositoryProvider` → `PersistenceContext.repositories()` (**InMemory** or **Jpa**).
- Deploy persistence: **`PilotDTO`** + **`PilotMapper`**; assignment check on **`RegisteredFlightPlanDTO`** + PostgreSQL.

### 4.1 Realization

![Class Diagram](./design/svg/US077-CD.svg)
![Sequence Diagram](./design/svg/US077-SD.svg)

Direct links:
- [Domain model SVG](./analysis/svg/US077-DM.svg)
- [Class diagram SVG](./design/svg/US077-CD.svg)
- [Sequence diagram SVG](./design/svg/US077-SD.svg)

PlantUML sources:
- [Domain model source](./analysis/puml/US077-DM.puml)
- [Class diagram source](./design/puml/US077-CD.puml)
- [Sequence diagram source](./design/puml/US077-SD.puml)

### 4.2 Acceptance Tests

**Test 1:** Deactivates active pilot with no assigned flight plans.  
**Refers to:** US077.4, US077.5, US077.6

```java
@Test
void deactivatePilotSuccessfully() {
    when(domainUsers.airTransportCompanyNameForUserEmail("atcc@alsafe.com"))
            .thenReturn(Optional.of("ALSafe"));
    when(pilotRepository.findByEmail(new UserEmail("pilot@alsafe.com")))
            .thenReturn(Optional.of(activePilot));
    when(flightPlanRepository.existsAssignedToPilotEmail("pilot@alsafe.com")).thenReturn(false);
    when(pilotRepository.update(any())).thenAnswer(inv -> inv.getArgument(0));

    final Pilot result = service.deactivatePilot("pilot@alsafe.com", "atcc@alsafe.com");
    assertEquals(PilotStatus.INACTIVE, result.pilotStatus());
}
```

**Test 2:** Rejects when registered flight plans are assigned.  
**Refers to:** US077.5

```java
@Test
void deactivateRejectsWhenFlightPlansAreAssigned() {
    when(domainUsers.airTransportCompanyNameForUserEmail("atcc@alsafe.com"))
            .thenReturn(Optional.of("ALSafe"));
    when(pilotRepository.findByEmail(new UserEmail("pilot@alsafe.com")))
            .thenReturn(Optional.of(activePilot));
    when(flightPlanRepository.existsAssignedToPilotEmail("pilot@alsafe.com")).thenReturn(true);

    assertThrows(IllegalArgumentException.class,
            () -> service.deactivatePilot("pilot@alsafe.com", "atcc@alsafe.com"));
    verify(pilotRepository, never()).update(any());
}
```

**Test 3:** Rejects pilot from another company.  
**Refers to:** US077.2, US077.3

```java
@Test
void deactivateRejectsWhenPilotBelongsToAnotherCompany() {
    final Pilot activePilot = activePilot("pilot@alsafe.com", "OtherAirline");
    when(domainUsers.airTransportCompanyNameForUserEmail("atcc@alsafe.com"))
            .thenReturn(Optional.of("ALSafe"));
    when(pilotRepository.findByEmail(new UserEmail("pilot@alsafe.com")))
            .thenReturn(Optional.of(activePilot));

    assertThrows(IllegalArgumentException.class,
            () -> service.deactivatePilot("pilot@alsafe.com", "atcc@alsafe.com"));
    verify(pilotRepository, never()).update(any());
}
```

**Test 4:** Rejects already inactive pilot.  
**Refers to:** US077.4

```java
@Test
void deactivateRejectsWhenPilotAlreadyInactive() {
    final Pilot inactivePilot = activePilot("pilot@alsafe.com", "ALSafe");
    inactivePilot.deactivate();
    when(domainUsers.airTransportCompanyNameForUserEmail("atcc@alsafe.com"))
            .thenReturn(Optional.of("ALSafe"));
    when(pilotRepository.findByEmail(new UserEmail("pilot@alsafe.com")))
            .thenReturn(Optional.of(inactivePilot));

    assertThrows(IllegalArgumentException.class,
            () -> service.deactivatePilot("pilot@alsafe.com", "atcc@alsafe.com"));
    verify(pilotRepository, never()).update(any());
}
```

**Test 5:** Controller enforces ATCC authorization and delegates session email.  
**Refers to:** US077.1

```java
@Test
void deactivateDelegatesWhenAuthorizedWithSession() {
    final AuthorizationService authz = mock(AuthorizationService.class);
    final DeactivatePilotService service = mock(DeactivatePilotService.class);
    final UserSession session = mock(UserSession.class);
    final var user = UserBuilderHelper.builder()
            .withEmail("atcc.alsafe@alsafe.com")
            .withRoles(AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR)
            .build();
    when(authz.session()).thenReturn(Optional.of(session));
    when(session.authenticatedUser()).thenReturn(user);
    doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(
            AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);

    final Pilot deactivated = pilot("pilot@alsafe.com", PilotStatus.INACTIVE);
    when(service.deactivatePilot("pilot@alsafe.com", "atcc.alsafe@alsafe.com"))
            .thenReturn(deactivated);

    final DeactivatePilotController controller = new DeactivatePilotController(authz, service);
    final Pilot result = controller.deactivatePilot("pilot@alsafe.com");

    assertSame(deactivated, result);
    verify(authz).ensureAuthenticatedUserHasAnyOf(
            AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
    verify(service).deactivatePilot("pilot@alsafe.com", "atcc.alsafe@alsafe.com");
}
```

**Test 6:** In-memory integration persists inactive status and blocks assigned plans.  
**Refers to:** US077.5, US077.6

```java
@Test
void deactivatePersistsInactiveStatusWhenNoAssignedPlans() {
    pilotRepository.save(activePilot());

    final Pilot result = service.deactivatePilot("pilot@alsafe.com", "atcc@alsafe.com");

    assertEquals(PilotStatus.INACTIVE, result.pilotStatus());
    assertEquals(PilotStatus.INACTIVE,
            pilotRepository.findByEmail(new UserEmail("pilot@alsafe.com"))
                    .orElseThrow().pilotStatus());
}

@Test
void deactivateRejectsWhenRegisteredFlightPlanAssigned() {
    pilotRepository.save(activePilot());
    flightPlanRepository.saveRegistered(new FlightPlan(
            "AI0771", "AI101", "CS-ALS01",
            LocalDateTime.of(2026, 6, 1, 14, 0), 3500,
            "pilot@alsafe.com", PlanStatus.DRAFT, PlanTestStatus.NOT_TESTED));

    assertThrows(IllegalArgumentException.class,
            () -> service.deactivatePilot("pilot@alsafe.com", "atcc@alsafe.com"));
    assertEquals(PilotStatus.ACTIVE,
            pilotRepository.findByEmail(new UserEmail("pilot@alsafe.com"))
                    .orElseThrow().pilotStatus());
}
```

## 5. Implementation

Application (`aicontrol.core`):

- `DeactivatePilotController`, `DeactivatePilotService`
- `Pilot.deactivate()` in `pilotmanagement.domain`
- `PilotRepository.update`, `FlightPlanRepository.existsAssignedToPilotEmail`

Persistence (`aicontrol.persistence.impl`):

- `InMemoryPilotRepository` / `JpaPilotRepository` — `update`
- `InMemoryFlightPlanRepository` / `JpaFlightPlanRepository` — `existsAssignedToPilotEmail` (registered plans)
- `PilotDTO`, `PilotMapper`; `RegisteredFlightPlanDTO` (COUNT by `pilot_email`)

Presentation:

- `DeactivatePilotUI` (Pilots menu)

## 6. Integration / Demonstration

Run from `eapli.base`:

```bash
mvn -B -pl aicontrol.app.backoffice.console -am verify
```

US077-focused tests:

```bash
mvn -B -pl aicontrol.core -am "-Dtest=eapli.aicontrol.pilotmanagement.application.DeactivatePilot*" test
mvn -B -pl aicontrol.persistence.impl -am "-Dtest=eapli.aicontrol.pilotmanagement.application.DeactivatePilotServiceIntegrationTest,eapli.aicontrol.persistence.impl.inmemory.InMemoryRegisteredFlightPlanRepositoryTest,eapli.aicontrol.persistence.impl.jpa.JpaRegisteredFlightPlanRepositoryTest,eapli.aicontrol.persistence.impl.inmemory.InMemoryPilotRepositoryTest,eapli.aicontrol.persistence.impl.jpa.JpaPilotRepositoryTest" test
```

Demo:

1. Login as ATCC (`atcc.alsafe@alsafe.com` / `Password1`).
2. **Pilots > Deactivate pilot**.
3. Enter pilot email without assigned registered plans → success (`INACTIVE`).
4. Enter pilot with a registered flight plan (US080) → error message.

## 7. Observations

- US077 changes **roster** status (`PilotStatus`); it does not deactivate the framework user account.
- Assignment blocking uses **US080 registered** plans only; **US121 imported** summaries are ignored for US077.5.
- Diagrams reflect **InMemory** dev + **JPA/PostgreSQL** deploy (same pattern as US073/US080); legacy JDBC `H2*Repository` adapters were removed.
- JaCoCo gate in `aicontrol.core` applies to `**/domain/**` and `**/application/**`; US077 tests target `DeactivatePilotService`, `DeactivatePilotController`, and `Pilot.deactivate()` for >90% line coverage on this use case.
