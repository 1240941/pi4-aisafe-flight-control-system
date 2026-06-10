# US 070

## 1. Context

US070 allows an **Air Transport Company Collaborator** to register a new **aircraft** in their company’s fleet. The aircraft is defined by a **model** (which implies **certified engine** configuration in the product model), **seat counts per class**, a **globally unique registration number**, **country of registration** (independent of the company’s home country), and **operational status**.

### 1.1 List of issues

Analysis:
- Map requirements to the **Aircraft** aggregate and cross-aggregate reads (**AircraftModel** for capacity and engine rules).
- Define uniqueness of **aircraft registration** and the **seat capacity** invariant.

Design:
- Specify collaborator-facing **controller → service → repositories** flow.
- Model validation order: duplicate registration, model/engine validity, then cabin vs capacity.

Implement:
- Domain types for cabin configuration, registration, status, and links to company and model identifiers.
- Application service that loads model capacity, validates engine compatibility, and persists the aircraft.
- Persistence and UI/bootstrap as per project conventions.

Test:

- evidence in §4.2 with excerpts from `AddAircraftToFleetServiceTest` and `FleetAircraftTest` (business rules only).

## 2. Requirements

**US070** As an **Air Transport Company Collaborator**, I want to **add an aircraft to my company’s fleet**.

Additional clarifications:
- The aircraft is of a **given model**; the model defines **maximum passenger capacity** and which **engine models** are certified (aligned with **US010** / **AircraftModel**).
- **Seat counts per class** (e.g. economy, business, first) must be supplied; the **sum** must **not exceed** the model’s capacity.
- The aircraft is identified by a **registration number** that is **unique** in the system.
- **Country of registration** is required and **may differ** from the air transport company’s home country.
- An **operational status** must be recorded (e.g. active, maintenance, retired).

**Acceptance Criteria:**
- US070.1 Only an **Air Transport Company Collaborator** may add an aircraft, and it must be scoped to **their** company.
- US070.2 The aircraft must reference a **valid aircraft model** and an **engine model** consistent with that model’s certification rules.
- US070.3 **Seat counts per class** are provided and the **total number of seats does not exceed** the model’s maximum capacity.
- US070.4 **Aircraft registration** is **globally unique**.
- US070.5 **Country of registration** is captured and may differ from the company’s country.
- US070.6 **Operational status** is mandatory.

## 3. Analysis

The **Aircraft** aggregate root (see **US010**) holds **operational status**, **cabin configuration** (map of seat class → count), **aircraft registration** (unique), **country of registration**, reference to **company** (as business identifier / name or id per implementation), **aircraft model name**, and **engine model name**. Capacity validation is a **cross-aggregate rule**: load **AircraftModel** (or equivalent read model) to obtain **max passenger seats** and certified engines before constructing or saving **Aircraft**.

Main analysis decisions:
- Enforce **global uniqueness** of registration via repository (`existsByRegistration`) before persistence.
- Validate **total seats ≤ model capacity** in the application service (or domain factory) using data from **AircraftModelRepository**.
- Keep **engine–model** consistency in the application layer if certification rules span aggregates (as in **US010**).

![Domain Model](svg\DM.svg)

Sources:
- [Domain model](./analysis/DM.puml)
- [Class diagram source](./design/class-diagram.puml)
- [Sequence diagram source](./design/sequence-diagram.puml)

*(Optional: add rendered SVGs under `./svg/` and embed them here, following the US061 pattern.)*

## 4. Design

The use case is realized with clear layering:
- `AddAircraftToFleetController`: collaborator entry point; enforces **Air Transport Company Collaborator** authorization and passes the authenticated user’s email so the service resolves **company scope**.
- `AddAircraftToFleetService`: checks **global** registration uniqueness, loads **`AircraftModel`**, validates **certified engine** and **cabin seat totals**, builds **`FleetAircraft`**, persists.
- `FleetAircraftRepository`: `existsByRegistration`, `save`, and existing fleet queries.
- `AircraftModelRepository`: lookup by model name + manufacturer for capacity and certified engines.
- Concrete H2 implementation in the persistence module (`H2FleetAircraftRepository`, `H2AircraftModelRepository`), wired via `JpaRepositoryFactory` like other repositories.

### 4.1 Realization

![Class Diagram](svg\class-diagram.svg)
![Sequence Diagram](svg\sequence-diagram.svg)

Sources:
- [Class diagram source](./design/class-diagram.puml)
- [Sequence diagram source](./design/sequence-diagram.puml)

### 4.2 Acceptance Tests (business rules)

The tests below document **only** business rules exercised in the **application service** and **domain** layers. Controller tests (auth/session) and H2 persistence tests are not included here.

**Test 1:** Add aircraft when the collaborator has a company, the model exists, the engine is certified, the registration is free, and cabin seats respect capacity → persists with the correct company.

**Refers to Acceptance Criteria:** US070.1, US070.2, US070.3, US070.4, US070.5, US070.6

```java
@Test
void addSavesWhenModelAndEngineMatchAndRegistrationFree() {
    final FleetAircraftRepository fleet = mock(FleetAircraftRepository.class);
    final AircraftModelRepository models = mock(AircraftModelRepository.class);
    final DomainUserRepository users = mock(DomainUserRepository.class);

    when(users.airTransportCompanyNameForUserEmail("atcc@aisafe.com")).thenReturn(Optional.of("AISafe"));
    when(fleet.existsByRegistration("CS-NEW")).thenReturn(false);
    when(models.findByNameAndManufacturer("737-800", "Boeing")).thenReturn(Optional.of(model737()));
    when(fleet.save(any(FleetAircraft.class))).thenAnswer(inv -> inv.getArgument(0));

    final AddAircraftToFleetService svc = new AddAircraftToFleetService(fleet, models, users);
    final FleetAircraft result = svc.addAircraftToMyCompanyFleet(
            "atcc@aisafe.com",
            "CS-NEW",
            "737-800",
            "Boeing",
            LocalDate.of(2019, 2, 2),
            OperationalStatus.ACTIVE,
            "US",
            "CFM56-7B",
            "CFM International",
            180,
            9,
            0);

    assertEquals("CS-NEW", result.registration());
    assertEquals("AISafe", result.companyName());
    assertEquals(189, result.totalPassengerSeatsConfigured());
    verify(fleet).save(any(FleetAircraft.class));
}
```

**Source:** `eapli.base/aicontrol.core/src/test/java/eapli/aicontrol/fleetmanagement/application/AddAircraftToFleetServiceTest.java`

**Test 2:** Reject registration that already exists (global uniqueness).

**Refers to Acceptance Criteria:** US070.4

```java
@Test
void addRejectsDuplicateRegistrationGlobally() {
    final FleetAircraftRepository fleet = mock(FleetAircraftRepository.class);
    final AircraftModelRepository models = mock(AircraftModelRepository.class);
    final DomainUserRepository users = mock(DomainUserRepository.class);
    when(users.airTransportCompanyNameForUserEmail("a@x.com")).thenReturn(Optional.of("Co"));
    when(fleet.existsByRegistration("DUPE")).thenReturn(true);

    final AddAircraftToFleetService svc = new AddAircraftToFleetService(fleet, models, users);
    assertThrows(IllegalArgumentException.class, () -> svc.addAircraftToMyCompanyFleet(
            "a@x.com", "DUPE", "737-800", "Boeing",
            LocalDate.now(), OperationalStatus.ACTIVE, "PT",
            "CFM56-7B", "CFM International", 10, 0, 0));
}
```

**Source:** `eapli.base/aicontrol.core/src/test/java/eapli/aicontrol/fleetmanagement/application/AddAircraftToFleetServiceTest.java`

**Test 3:** Reject unknown aircraft model (name + manufacturer).

**Refers to Acceptance Criteria:** US070.2

```java
@Test
void addRejectsWhenModelMissing() {
    final FleetAircraftRepository fleet = mock(FleetAircraftRepository.class);
    final AircraftModelRepository models = mock(AircraftModelRepository.class);
    final DomainUserRepository users = mock(DomainUserRepository.class);
    when(users.airTransportCompanyNameForUserEmail("a@x.com")).thenReturn(Optional.of("Co"));
    when(fleet.existsByRegistration("X")).thenReturn(false);
    when(models.findByNameAndManufacturer("Nope", "Boeing")).thenReturn(Optional.empty());

    final AddAircraftToFleetService svc = new AddAircraftToFleetService(fleet, models, users);
    assertThrows(IllegalArgumentException.class, () -> svc.addAircraftToMyCompanyFleet(
            "a@x.com", "X", "Nope", "Boeing",
            LocalDate.now(), OperationalStatus.ACTIVE, "PT",
            "CFM56-7B", "CFM International", 10, 0, 0));
}
```

**Source:** `eapli.base/aicontrol.core/src/test/java/eapli/aicontrol/fleetmanagement/application/AddAircraftToFleetServiceTest.java`

**Test 4:** Reject engine that is not certified for the model.

**Refers to Acceptance Criteria:** US070.2

```java
@Test
void addRejectsWhenEngineNotCertifiedForModel() {
    final FleetAircraftRepository fleet = mock(FleetAircraftRepository.class);
    final AircraftModelRepository models = mock(AircraftModelRepository.class);
    final DomainUserRepository users = mock(DomainUserRepository.class);
    when(users.airTransportCompanyNameForUserEmail("a@x.com")).thenReturn(Optional.of("Co"));
    when(fleet.existsByRegistration("X")).thenReturn(false);
    when(models.findByNameAndManufacturer("737-800", "Boeing")).thenReturn(Optional.of(model737()));

    final AddAircraftToFleetService svc = new AddAircraftToFleetService(fleet, models, users);
    assertThrows(IllegalArgumentException.class, () -> svc.addAircraftToMyCompanyFleet(
            "a@x.com", "X", "737-800", "Boeing",
            LocalDate.now(), OperationalStatus.ACTIVE, "PT",
            "OtherEngine", "OtherMaker", 10, 0, 0));
}
```

**Source:** `eapli.base/aicontrol.core/src/test/java/eapli/aicontrol/fleetmanagement/application/AddAircraftToFleetServiceTest.java`

**Test 5:** Reject when the user has no associated air transport company.

**Refers to Acceptance Criteria:** US070.1

```java
@Test
void addRejectsWithoutCompanyScope() {
    final FleetAircraftRepository fleet = mock(FleetAircraftRepository.class);
    final AircraftModelRepository models = mock(AircraftModelRepository.class);
    final DomainUserRepository users = mock(DomainUserRepository.class);
    when(users.airTransportCompanyNameForUserEmail("a@x.com")).thenReturn(Optional.empty());

    final AddAircraftToFleetService svc = new AddAircraftToFleetService(fleet, models, users);
    assertThrows(IllegalStateException.class, () -> svc.addAircraftToMyCompanyFleet(
            "a@x.com", "X", "737-800", "Boeing",
            LocalDate.now(), OperationalStatus.ACTIVE, "PT",
            "CFM56-7B", "CFM International", 10, 0, 0));
}
```

**Source:** `eapli.base/aicontrol.core/src/test/java/eapli/aicontrol/fleetmanagement/application/AddAircraftToFleetServiceTest.java`

**Test 6:** Reject blank collaborator email.

**Refers to Acceptance Criteria:** US070.1

```java
@Test
void addRejectsBlankCollaboratorEmail() {
    final AddAircraftToFleetService svc = new AddAircraftToFleetService(
            mock(FleetAircraftRepository.class), mock(AircraftModelRepository.class), mock(DomainUserRepository.class));
    assertThrows(IllegalArgumentException.class, () -> svc.addAircraftToMyCompanyFleet(
            " ",
            "X", "737-800", "Boeing",
            LocalDate.now(), OperationalStatus.ACTIVE, "PT",
            "CFM56-7B", "CFM International", 10, 0, 0));
}
```

**Source:** `eapli.base/aicontrol.core/src/test/java/eapli/aicontrol/fleetmanagement/application/AddAircraftToFleetServiceTest.java`

**Test 7:** Reject blank registration.

**Refers to Acceptance Criteria:** US070.1

```java
@Test
void addRejectsBlankRegistration() {
    final AddAircraftToFleetService svc = new AddAircraftToFleetService(
            mock(FleetAircraftRepository.class), mock(AircraftModelRepository.class), mock(DomainUserRepository.class));
    assertThrows(IllegalArgumentException.class, () -> svc.addAircraftToMyCompanyFleet(
            "a@x.com", "  ", "737-800", "Boeing",
            LocalDate.now(), OperationalStatus.ACTIVE, "PT",
            "CFM56-7B", "CFM International", 10, 0, 0));
}
```

**Source:** `eapli.base/aicontrol.core/src/test/java/eapli/aicontrol/fleetmanagement/application/AddAircraftToFleetServiceTest.java`

**Test 8:** Reject seat configuration above model capacity (domain error propagated).

**Refers to Acceptance Criteria:** US070.3

```java
@Test
void addPropagatesDomainErrorWhenSeatConfigurationExceedsModelCapacity() {
    final FleetAircraftRepository fleet = mock(FleetAircraftRepository.class);
    final AircraftModelRepository models = mock(AircraftModelRepository.class);
    final DomainUserRepository users = mock(DomainUserRepository.class);
    when(users.airTransportCompanyNameForUserEmail("a@x.com")).thenReturn(Optional.of("Co"));
    when(fleet.existsByRegistration("X")).thenReturn(false);
    when(models.findByNameAndManufacturer("737-800", "Boeing")).thenReturn(Optional.of(model737()));

    final AddAircraftToFleetService svc = new AddAircraftToFleetService(fleet, models, users);
    assertThrows(IllegalArgumentException.class, () -> svc.addAircraftToMyCompanyFleet(
            "a@x.com", "X", "737-800", "Boeing",
            LocalDate.now(), OperationalStatus.ACTIVE, "PT",
            "CFM56-7B", "CFM International", 200, 0, 0));
}
```

**Source:** `eapli.base/aicontrol.core/src/test/java/eapli/aicontrol/fleetmanagement/application/AddAircraftToFleetServiceTest.java`

**Test 9:** Domain — country of registration (ISO 3166-1 alpha-2) and seat invariants (zero total, total above capacity).

**Refers to Acceptance Criteria:** US070.3, US070.5

```java
@Test
void rejectInvalidCountryCode() {
    assertThrows(IllegalArgumentException.class,
            () -> new FleetAircraft("CS-TST", "Tap Air", "A320neo", "Airbus", 180,
                    LocalDate.of(2015, 6, 1), OperationalStatus.ACTIVE,
                    "PRT", "LEAP-1A", "CFM International", 1, 0, 0));
}

@Test
void rejectZeroTotalSeats() {
    assertThrows(IllegalArgumentException.class,
            () -> new FleetAircraft("CS-TST", "Tap Air", "A320neo", "Airbus", 180,
                    LocalDate.of(2015, 6, 1), OperationalStatus.ACTIVE,
                    "PT", "LEAP-1A", "CFM International", 0, 0, 0));
}

@Test
void rejectWhenTotalSeatsExceedModelCapacity() {
    assertThrows(IllegalArgumentException.class,
            () -> new FleetAircraft("CS-TST", "Tap Air", "A320neo", "Airbus", 180,
                    LocalDate.of(2015, 6, 1), OperationalStatus.ACTIVE,
                    "PT", "LEAP-1A", "CFM International", 100, 50, 40));
}
```

**Source:** `eapli.base/aicontrol.core/src/test/java/eapli/aicontrol/fleetmanagement/domain/FleetAircraftTest.java`

**Test 10:** Domain — required arguments, including non-null **operational status** (US070.6) and other aggregate-root fields.

**Refers to Acceptance Criteria:** US070.6 (and general constructor integrity)

```java
@Test
void rejectNullRequiredArguments() {
    final LocalDate d = LocalDate.of(2015, 6, 1);

    assertThrows(NullPointerException.class,
            () -> new FleetAircraft(null, "Co", "M", "Mfg", 180, d, OperationalStatus.ACTIVE,
                    "PT", "E", "Mfg2", 1, 0, 0));
    assertThrows(NullPointerException.class,
            () -> new FleetAircraft("R", null, "M", "Mfg", 180, d, OperationalStatus.ACTIVE,
                    "PT", "E", "Mfg2", 1, 0, 0));
    assertThrows(NullPointerException.class,
            () -> new FleetAircraft("R", "Co", null, "Mfg", 180, d, OperationalStatus.ACTIVE,
                    "PT", "E", "Mfg2", 1, 0, 0));
    assertThrows(NullPointerException.class,
            () -> new FleetAircraft("R", "Co", "M", null, 180, d, OperationalStatus.ACTIVE,
                    "PT", "E", "Mfg2", 1, 0, 0));
    assertThrows(NullPointerException.class,
            () -> new FleetAircraft("R", "Co", "M", "Mfg", 180, null, OperationalStatus.ACTIVE,
                    "PT", "E", "Mfg2", 1, 0, 0));
    assertThrows(NullPointerException.class,
            () -> new FleetAircraft("R", "Co", "M", "Mfg", 180, d, null,
                    "PT", "E", "Mfg2", 1, 0, 0));
    assertThrows(IllegalArgumentException.class,
            () -> new FleetAircraft("R", "Co", "M", "Mfg", 180, d, OperationalStatus.ACTIVE,
                    null, "E", "Mfg2", 1, 0, 0));
    assertThrows(NullPointerException.class,
            () -> new FleetAircraft("R", "Co", "M", "Mfg", 180, d, OperationalStatus.ACTIVE,
                    "PT", null, "Mfg2", 1, 0, 0));
    assertThrows(NullPointerException.class,
            () -> new FleetAircraft("R", "Co", "M", "Mfg", 180, d, OperationalStatus.ACTIVE,
                    "PT", "E", null, 1, 0, 0));
}
```

**Source:** `eapli.base/aicontrol.core/src/test/java/eapli/aicontrol/fleetmanagement/domain/FleetAircraftTest.java`

## 5. Implementation

Main classes and paths in the repository:

| Layer | Files |
|--------|-------|
| UI (console) | `eapli.base/aicontrol.app.backoffice.console/src/main/java/eapli/aicontrol/app/backoffice/console/presentation/fleet/AddFleetAircraftUI.java` |
| Menu | `eapli.base/aicontrol.app.backoffice.console/src/main/java/eapli/aicontrol/app/backoffice/console/presentation/MainMenu.java` (Fleet submenu) |
| Application | `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/fleetmanagement/application/AddAircraftToFleetController.java`, `AddAircraftToFleetService.java` |
| Domain | `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/fleetmanagement/domain/FleetAircraft.java`, `OperationalStatus.java` |
| Repository contracts | `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/fleetmanagement/repositories/FleetAircraftRepository.java` |
| H2 persistence | `eapli.base/aicontrol.persistence.impl/src/main/java/eapli/aicontrol/persistence/impl/h2/H2FleetAircraftRepository.java` |
| Factory | `eapli.base/aicontrol.persistence.impl/src/main/java/eapli/aicontrol/persistence/impl/jpa/JpaRepositoryFactory.java` (`fleetAircraft()`, `aircraftModels()`) |
| Bootstrap | `eapli.base/aicontrol.app.backoffice.console/src/main/java/eapli/aicontrol/app/backoffice/console/infrastructure/bootstrap/FleetBootstrapper.java` |

*Optional:* record commit hashes or relevant configuration notes for US070 here.

## 6. Integration / Demonstration

*How the feature is wired into the app, and how to run and demonstrate it.*

## 7. Observations

- Package names in the design diagram are **proposed**; align with the final module layout in the repository.
- If the codebase already contains partial **Aircraft** / **AircraftModel** types, refactor this documentation to match exact class names while preserving the invariants above.
