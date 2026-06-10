# US 073

## 1. Context

US073 is part of Sprint 2 and introduces flight route registration by Air Transport Company Collaborators (ATCC).
A route connects two airports (departure and arrival) and belongs to the collaborator's company.
It depends on airport master data and authenticated ATCC profiles, and provides the base entity used by later flight scheduling and planning stories.

This implementation follows the same architectural style used in US055/US070:
- UI in `app.backoffice.console`,
- use case orchestration in `core.application`,
- business invariants in `core.domain`,
- and repository implementation in `persistence.impl` accessed through provider pattern.

### 1.1 List of issues

Analysis:
- Clarify route naming rule (2 company initials + up to 4 digits, globally unique).
- Confirm route is scoped to the authenticated collaborator's company (`AirTransportCompanyCollaborator`).
- Confirm departure and arrival airports must exist and must be different.
- Confirm initial route status (`ACTIVE`).

Design:
- Keep controller thin and enforce authorization in application boundary.
- Resolve company scope from ATCC profile via `DomainUserRepository`.
- Validate duplicate route name before persistence.
- Validate airport references through `AirportRepository.existsByIataCodeAndIcaoCode`.
- Reference `AirTransportCompanyCollaborator` in diagrams as the actor/profile source of company scope.

Implement:
- Add `CreateFlightRouteController`/`CreateFlightRouteService`.
- Add `FlightRoute` aggregate, `RouteStatus`, and `CompanyInitials`.
- Add H2 repository implementation and repository provider.
- Extend `AirportRepository` with combined IATA/ICAO lookup.
- Integrate with backoffice menu and bootstrap execution path.

Test:
- Validate successful creation with unique route name and valid airports.
- Validate duplicate route name and unknown airport scenarios.
- Validate domain invariants (name format, company initials, distinct airports).
- Validate ATCC authorization and controller delegation.
- Validate provider behavior.

## 2. Requirements

**US073** As an Air Transport Company Collaborator, I want to add a flight route for my company.

A route is between two airports (start and end) and has a name with 2 letters (my company's initials) and up to 4 numbers (e.g. TP123).
The route's name must be unique.

**Acceptance Criteria:**

- US073.1 Only Air Transport Company Collaborators can create flight routes.
- US073.2 The route is created for the authenticated collaborator's company (ATCC profile scope).
- US073.3 Route name is globally unique.
- US073.4 Route name format is 2 letters (company initials) + 1 to 4 digits.
- US073.5 Departure and arrival airports must exist (IATA + ICAO pair).
- US073.6 Departure and arrival airports must be different.
- US073.7 Route status is initialized as `ACTIVE` on creation.
- US073.8 Registration can be executed in bootstrap context.

**Dependencies/References:**

- `US030` (Authentication/authorization).
- `US031` / user registration (ATCC profile with `companyName`).
- Airport registration use cases (airports must exist before route creation).
- `docs/US/us_010/puml/DM.puml` (domain alignment).
- `docs/US/us_073/analysis/puml/US073-DM.puml`.

## 3. Analysis

US073 is an operational master-data use case with company-scoped authorization:

- **Actor:** `AirTransportCompanyCollaborator` (represented as ATCC in sequence diagrams).
- **Company scope:** resolved from the collaborator profile (`companyName`), not chosen freely in the UI.
- **Route identity:** business uniqueness by `routeName` (global).
- **Naming rule:** prefix must match company initials derived from company name; suffix is 1–4 digits.
- **Airport consistency:** both IATA and ICAO must match a single registered airport; departure ≠ arrival.
- **Authorization:** action is restricted to `AIR_TRANSPORT_COMPANY_COLLABORATOR`.

The use case validates airport references at creation time to avoid routes pointing to non-existent infrastructure.

Supporting artifacts:
- Domain model: `docs/US/us_073/analysis/puml/US073-DM.puml`
- Full domain model reference: `docs/US/us_010/puml/DM.puml`

## 4. Design

US073 realization was designed with clear boundaries:
- `CreateFlightRouteUI` handles console input/output.
- `CreateFlightRouteController` enforces authorization, reads session email, and delegates.
- `CreateFlightRouteService` performs business orchestration and validation.
- `FlightRouteRepository`/`AirportRepository`/`DomainUserRepository` via configured `RepositoryFactory` (**InMemory** dev/test, **JPA** deploy).
- `FlightRoute` aggregate enforces domain invariants; deploy writes via **`FlightRouteDTO`** + **`FlightRouteMapper`**.
- `AirTransportCompanyCollaborator` is the domain entity whose profile supplies company scope (via repository lookup).

### 4.1. Realization

![Class Diagram](./design/svg/US073-CD.svg)
![Sequence Diagram](./design/svg/US073-SD.svg)

Direct links:
- [Domain model SVG](./analysis/svg/US073-DM.svg)
- [Class diagram SVG](./design/svg/US073-CD.svg)
- [Sequence diagram SVG](./design/svg/US073-SD.svg)

PlantUML sources:
- [Domain model source](./analysis/puml/US073-DM.puml)
- [Class diagram source](./design/puml/US073-CD.puml)
- [Sequence diagram source](./design/puml/US073-SD.puml)

### 4.2. Acceptance Tests

**Test 1:** Verifies successful creation with unique route name, valid airports, and ATCC company scope.  
**Refers to Acceptance Criteria:** US073.2, US073.3, US073.4, US073.5, US073.7

```java
@Test
void createSavesWhenValid() {
    when(users.airTransportCompanyNameForUserEmail("atcc@aisafe.com")).thenReturn(Optional.of("AISafe"));
    when(routeRepo.existsByRouteName("AI101")).thenReturn(false);
    when(airportRepo.existsByIataCodeAndIcaoCode("OPO", "LPPR")).thenReturn(true);
    when(airportRepo.existsByIataCodeAndIcaoCode("VSE", "LPVZ")).thenReturn(true);
    when(routeRepo.save(any(FlightRoute.class))).thenAnswer(inv -> inv.getArgument(0));

    final FlightRoute saved = service.createFlightRoute("AI101", "OPO", "LPPR", "VSE", "LPVZ", "atcc@aisafe.com");

    assertEquals("AI101", saved.routeName());
    verify(routeRepo).save(any(FlightRoute.class));
}
```

**Test 2:** Verifies duplicate route name is rejected.  
**Refers to Acceptance Criteria:** US073.3

```java
@Test
void createFailsWhenRouteNameExists() {
    when(users.airTransportCompanyNameForUserEmail("atcc@aisafe.com")).thenReturn(Optional.of("AISafe"));
    when(routeRepo.existsByRouteName("AI101")).thenReturn(true);

    assertThrows(IllegalArgumentException.class,
            () -> service.createFlightRoute("AI101", "OPO", "LPPR", "VSE", "LPVZ", "atcc@aisafe.com"));
    verify(routeRepo, never()).save(any());
}
```

**Test 3:** Verifies creation is rejected when departure airport is not found.  
**Refers to Acceptance Criteria:** US073.5

```java
@Test
void createFailsWhenDepartureAirportMissing() {
    when(users.airTransportCompanyNameForUserEmail("atcc@aisafe.com")).thenReturn(Optional.of("AISafe"));
    when(routeRepo.existsByRouteName("AI101")).thenReturn(false);
    when(airportRepo.existsByIataCodeAndIcaoCode("OPO", "LPPR")).thenReturn(false);

    assertThrows(IllegalArgumentException.class,
            () -> service.createFlightRoute("AI101", "OPO", "LPPR", "VSE", "LPVZ", "atcc@aisafe.com"));
}
```

**Test 4:** Verifies domain rejects invalid route name format and wrong company initials.  
**Refers to Acceptance Criteria:** US073.4, US073.6

```java
@Test
void rejectsInvalidRouteNameFormat() {
    assertThrows(IllegalArgumentException.class,
            () -> new FlightRoute("A1", "AISafe", "OPO", "LPPR", "VSE", "LPVZ"));
}

@Test
void rejectsRouteNameNotMatchingCompanyInitials() {
    assertThrows(IllegalArgumentException.class,
            () -> new FlightRoute("TP101", "AISafe", "OPO", "LPPR", "VSE", "LPVZ"));
}

@Test
void rejectsDuplicateAirports() {
    assertThrows(IllegalArgumentException.class,
            () -> new FlightRoute("AI102", "AISafe", "OPO", "LPPR", "OPO", "LPPR"));
}
```

**Test 5:** Verifies controller enforces ATCC authorization and delegates with session email.  
**Refers to Acceptance Criteria:** US073.1, US073.2

```java
@Test
void createDelegatesWhenAuthorizedWithSession() {
    doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
    when(authz.session()).thenReturn(Optional.of(session));
    when(session.authenticatedUser()).thenReturn(atccUser);

    controller.createFlightRoute("AI101", "OPO", "LPPR", "VSE", "LPVZ");

    verify(service).createFlightRoute("AI101", "OPO", "LPPR", "VSE", "LPVZ", "atcc.aisafe@aisafe.com");
}

@Test
void createFailsWhenNotAuthorized() {
    doThrow(new IllegalStateException("forbidden"))
            .when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);

    assertThrows(IllegalStateException.class,
            () -> controller.createFlightRoute("AI101", "OPO", "LPPR", "VSE", "LPVZ"));
}
```

## 5. Implementation

Implemented artifacts:

Domain:
- `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/flightroutemanagement/domain/FlightRoute.java`
- `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/flightroutemanagement/domain/RouteStatus.java`
- `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/flightroutemanagement/domain/CompanyInitials.java`

Application:
- `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/flightroutemanagement/application/CreateFlightRouteController.java`
- `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/flightroutemanagement/application/CreateFlightRouteService.java`
- `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/flightroutemanagement/application/FlightRouteRepositoryProvider.java`

Repository contract/provider:
- `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/flightroutemanagement/repositories/FlightRouteRepository.java`
- `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/airportmanagement/repositories/AirportRepository.java` (`existsByIataCodeAndIcaoCode` added)

Persistence:
- `eapli.base/aicontrol.persistence.impl/src/main/java/eapli/aicontrol/persistence/impl/h2/H2FlightRouteRepository.java`
- `eapli.base/aicontrol.persistence.impl/src/main/java/eapli/aicontrol/persistence/impl/h2/H2AirportRepository.java` (combined lookup)
- `eapli.base/aicontrol.persistence.impl/src/main/java/eapli/aicontrol/persistence/impl/jpa/JpaRepositoryFactory.java` (flight route repository binding)

Backoffice integration:
- `eapli.base/aicontrol.app.backoffice.console/src/main/java/eapli/aicontrol/app/backoffice/console/presentation/flightroutemanagement/CreateFlightRouteUI.java`
- `eapli.base/aicontrol.app.backoffice.console/src/main/java/eapli/aicontrol/app/backoffice/console/presentation/MainMenu.java`
- `eapli.base/aicontrol.app.backoffice.console/src/main/java/eapli/aicontrol/app/backoffice/console/infrastructure/bootstrap/FlightRouteBootstrapper.java`
- `eapli.base/aicontrol.app.backoffice.console/src/main/java/eapli/aicontrol/app/backoffice/console/infrastructure/bootstrap/AiControlBootstrapper.java`

Implementation notes:
- Authorization is enforced in `CreateFlightRouteController` using `AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR`.
- Company scope is resolved through `DomainUserRepository.airTransportCompanyNameForUserEmail`, which reads the `AirTransportCompanyCollaborator` profile.
- Duplicate check is performed by `FlightRouteRepository.existsByRouteName`.
- Airport validation uses `AirportRepository.existsByIataCodeAndIcaoCode` for departure and arrival.
- Route naming and distinct-airport invariants are enforced in `FlightRoute` and `CompanyInitials`.
- Status is set to `ACTIVE` in the aggregate constructor.
- Repository/provider architecture follows the same US055/US070 pattern.

## 6. Integration/Demonstration

Integration points:
- Integrated with auth/authz flow from US030.
- Integrated with ATCC user profiles from user registration/bootstrap (`UserBootstrapper`).
- Integrated with airport master data (airports must exist).
- Integrated in backoffice menu (`Flight Routes > Create flight route`).
- Integrated in bootstrap chain after users and airports (`FlightRouteBootstrapper` seeds `AI101` OPO→VSE).

Demonstration steps:
1. Run `aicontrol.app.backoffice.console`.
2. Login as Air Transport Company Collaborator (`atcc.aisafe@aisafe.com` / bootstrap password).
3. Open `Flight Routes > Create flight route`.
4. Create a route (e.g. `AI102`, departure `OPO`/`LPPR`, arrival `VSE`/`LPVZ`).
5. Repeat with the same route name and confirm rejection.
6. Try a route name with wrong initials (e.g. `TP102` for AISafe) and confirm rejection.
7. Try the same airport for departure and arrival and confirm rejection.

Validation commands:
- `mvn -pl aicontrol.core -am verify`
- `mvn -pl aicontrol.persistence.impl -am test`
- `mvn -pl aicontrol.core -am test -Dtest="eapli.aicontrol.flightroutemanagement.**"`

## 7. Observations

- `AirTransportCompanyCollaborator` is required in the domain model (DM) and referenced in CD/SD; the runtime flow resolves company scope through `DomainUserRepository` rather than loading the entity in the application service (same style as US070).
- Company initials for multi-word names use first letter of first and last word (e.g. `TAP Air Portugal` → `TP`); single-word names use the first two letters (e.g. `AISafe` → `AI`).
- Bootstrap demo route `AI101` requires seeded airports (`OPO`/`LPPR`, `VSE`/`LPVZ`) and ATCC user `atcc.aisafe@aisafe.com` with company `AISafe`.
- Domain/application JaCoCo checks remain enforced in `aicontrol.core` (minimum 90% line coverage).
