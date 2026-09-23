# US 041

## 1. Context

US041 is part of Sprint 2 and allows **Weather Persons** to register atmospheric observations for a **specific air control area**. The data supports later simulation and validation flows that depend on wind parameters scoped to a managed region.

This implementation follows the same architectural style used in US031/US055/US061:

- UI in `app.backoffice.console`,
- use case orchestration in `core.application`,
- business invariants in `core.domain` (value objects),
- and repository implementation in `persistence.impl` accessed through the **provider** pattern (`WeatherDataRepositoryProvider` → `JpaRepositoryFactory.weatherData()`).

### 1.1 List of issues

Analysis:

- Confirm mandatory attributes (area code, observation time, wind direction, wind speed) and physical invariants (direction in `[0, 360]`, strictly positive speed).
- Link each record to an existing **Air Control Area** and to the **authenticated** Weather Person (observer email from session, per sequence diagram).

Design:

- Keep the controller thin: **authorization** and **session email** on the controller; area existence and persistence orchestration in the service.
- Model **WeatherData** as aggregate root with value objects (`ObservationDate`, `WindDirectionDegrees`, `WindSpeedMetersPerSecond`, `AreaCode`, `WeatherPersonEmail`).
- Expose `weatherData()` on `JpaRepositoryFactory` and resolve the repository via `PersistenceContext` / provider in core.

Implement:

- Add `RegisterWeatherDataController` / `RegisterWeatherDataService`, domain model, repository contract, H2 JDBC repository.
- Wire **Main Menu** entry for console registration.
- Add **`WeatherDataBootstrapper`** for idempotent demo seed after areas exist (uses `RegisterWeatherDataService`, not the controller).

Test:

- Domain value-object and aggregate tests; service and controller tests (auth, session, unknown area, invalid wind); provider and H2 repository tests.
- Satisfy `aicontrol.core` JaCoCo domain/application line coverage gate (minimum 90%).

## 2. Requirements

**US041** As a Weather Person, I want to register weather data in the system for a specific air control area.

**Acceptance Criteria:**

- US041.1 The data must be associated with a valid and previously registered Air Control Area.
- US041.2 Only users with the Weather Person role are authorized to register this data.
- US041.3 If remote access is used, the interaction must be via a specific TCP-based network client.
- US041.4 Authentication and authorization must be strictly enforced before the registration is processed.

**Dependencies/References:**

- `US030` (Authentication/authorization), NFR09.
- `US031` (Register users) for `WEATHER_PERSON` accounts.
- `US050` (Air control area registration) for valid `areaCode` lookup.
- `docs/US/us_010/puml/DM.puml` and `docs/US/us_041/design/puml/US041-CD.puml` / `US041-SD.puml`.

## 3. Analysis

US041 is a **write** use case scoped to one area and one authenticated observer:

- **Area validation:** the service checks `AirControlAreaRepository.findByAreaCode` before building `WeatherData`; unknown codes fail fast with `IllegalArgumentException`.
- **Observer identity:** the controller passes the **session user email** into the service (aligned with `US041-SD.puml`); the console UI does not ask for a free-text observer email.
- **Wind invariants:** enforced in `WindDirectionDegrees` and `WindSpeedMetersPerSecond` at construction time.

Supporting artifacts:

- Domain model partial: `docs/US/us_041/analysis/puml/US041-DM.puml`
- Full domain model reference: `docs/US/us_010/puml/DM.puml`

## 4. Design

US041 realization uses clear layering:

- `RegisterWeatherDataUI` handles console I/O (area, date-time, wind).
- `RegisterWeatherDataController` enforces `WEATHER_PERSON` and resolves observer email from `AuthorizationService.session()`.
- `RegisterWeatherDataService` validates the area, constructs `WeatherData`, and saves via `WeatherDataRepository`.
- `WeatherDataBootstrapper` seeds one sample row when `WEATHER_DATA` is empty (after `AirControlAreaBootstrapper`), via the same service (no auth/session).
- `H2WeatherDataRepository` persists to H2 table `WEATHER_DATA` (same JDBC URL convention as other H2 repositories).

### 4.1. Realization

![a class diagram](./design/svg/US041-CD.svg "A Class Diagram")
![a sequence diagram](./design/svg/US041-SD.svg "A Sequence Diagram")

Direct links:

- [Domain model SVG](./analysis/svg/US041-DM.svg)
- [Class diagram SVG](./design/svg/US041-CD.svg)
- [Sequence diagram SVG](./design/svg/US041-SD.svg)

PlantUML sources:

- [Domain model source](./analysis/puml/US041-DM.puml)
- [Class diagram source](./design/puml/US041-CD.puml)
- [Sequence diagram source](./design/puml/US041-SD.puml)

### 4.2. Acceptance Tests

**Test 1:** Verifies successful registration when the area exists and wind values are valid.  
**Refers to Acceptance Criteria:** US041.1

```java
@Test
void registerWeatherDataSavesWhenAreaExistsAndDataValid() {
    when(areaRepo.findByAreaCode("PT_NORTH"))
            .thenReturn(Optional.of(new AirControlArea("PT_NORTH", 1, 1, 2, 2, 0)));
    when(weatherRepo.save(any(WeatherData.class))).thenAnswer(inv -> inv.getArgument(0));

    final WeatherData result = service.registerWeatherData(
            "PT_NORTH", LocalDateTime.of(2026, 5, 11, 9, 0), 120, 10.2, "wx@aisafe.com");

    assertEquals("PT_NORTH", result.areaCode());
    verify(weatherRepo).save(any(WeatherData.class));
}
```

**Test 2:** Verifies unknown area code is rejected.  
**Refers to Acceptance Criteria:** US041.1

```java
@Test
void registerWeatherDataRejectsUnknownArea() {
    when(areaRepo.findByAreaCode("UNKNOWN")).thenReturn(Optional.empty());

    assertThrows(IllegalArgumentException.class, () ->
            service.registerWeatherData("UNKNOWN", LocalDateTime.now(), 90, 5, "wx@aisafe.com"));
    verify(weatherRepo, never()).save(any());
}
```

**Test 3:** Verifies controller enforces Weather Person authorization.  
**Refers to Acceptance Criteria:** US041.2, US041.4

```java
@Test
void registerRequiresWeatherPersonAuthorization() {
    doThrow(new IllegalStateException("forbidden"))
            .when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.WEATHER_PERSON);

    assertThrows(IllegalStateException.class, () -> controller.registerWeatherData(
            "PT_NORTH", LocalDateTime.now(), 10, 5));
}
```

**Test 4:** Verifies observer email is taken from the authenticated session when authorized.  
**Refers to Acceptance Criteria:** US041.2, US041.4

```java
@Test
void registerDelegatesWhenAuthorizedWithSession() {
    doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.WEATHER_PERSON);
    when(authz.session()).thenReturn(Optional.of(session));
    when(session.authenticatedUser()).thenReturn(weatherPersonUser("wx@aisafe.com"));
    // area + weather repo stubs ...

    assertEquals("wx@aisafe.com", controller.registerWeatherData("PT_NORTH", when, 200, 15).weatherPersonEmail());
}
```

## 5. Implementation

Implemented artifacts:

Domain:

- `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/weatherdatamanagement/domain/WeatherData.java`
- `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/weatherdatamanagement/domain/ObservationDate.java`
- `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/weatherdatamanagement/domain/WindDirectionDegrees.java`
- `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/weatherdatamanagement/domain/WindSpeedMetersPerSecond.java`
- `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/weatherdatamanagement/domain/AreaCode.java`
- `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/weatherdatamanagement/domain/WeatherPersonEmail.java`

Application:

- `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/weatherdatamanagement/application/RegisterWeatherDataController.java`
- `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/weatherdatamanagement/application/RegisterWeatherDataService.java`
- `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/weatherdatamanagement/application/WeatherDataRepositoryProvider.java`

Repository contract:

- `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/weatherdatamanagement/repositories/WeatherDataRepository.java`

Area validation (existing bounded context):

- `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/aircontrolareamanagement/application/AirControlAreaRepositoryProvider.java`
- `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/aircontrolareamanagement/repositories/AirControlAreaRepository.java`

Persistence:

- `eapli.base/aicontrol.persistence.impl/src/main/java/eapli/aicontrol/persistence/impl/h2/H2WeatherDataRepository.java`
- `eapli.base/aicontrol.persistence.impl/src/main/java/eapli/aicontrol/persistence/impl/jpa/JpaRepositoryFactory.java` (weather repository binding)

Backoffice integration:

- `eapli.base/aicontrol.app.backoffice.console/src/main/java/eapli/aicontrol/app/backoffice/console/presentation/weatherdata/RegisterWeatherDataUI.java`
- `eapli.base/aicontrol.app.backoffice.console/src/main/java/eapli/aicontrol/app/backoffice/console/presentation/MainMenu.java`
- `eapli.base/aicontrol.app.backoffice.console/src/main/java/eapli/aicontrol/app/backoffice/console/infrastructure/bootstrap/WeatherDataBootstrapper.java`
- `eapli.base/aicontrol.app.backoffice.console/src/main/java/eapli/aicontrol/app/backoffice/console/infrastructure/bootstrap/AiControlBootstrapper.java` (invokes `WeatherDataBootstrapper` after air control areas)

Implementation notes:

- Authorization is enforced in `RegisterWeatherDataController` using `AiControlRoles.WEATHER_PERSON`.
- Observer email is `authz.session().orElseThrow(...).authenticatedUser().email()` (not prompted in the UI).
- Area existence is checked with `AirControlAreaRepository.findByAreaCode` before `WeatherData` construction.
- `WeatherDataRepositoryProvider` loads `weatherData()` from the configured `RepositoryFactory` via reflection (same pattern as other US providers).
- `JpaRepositoryFactory.weatherData()` returns `new H2WeatherDataRepository()`.
- `WeatherDataBootstrapper` calls `RegisterWeatherDataService` directly (same pattern as `AircraftModelBootstrapper` / `EngineModelBootstrapper`); interactive flows use the controller for NFR09.
- Demo seed uses area `PT_NORTH` and email `weather@aicontrol.local` (aligned with `UserBootstrapper`); skipped if `findAll()` is non-empty.

## 6. Integration/Demonstration

Integration points:

- Integrated with auth/authz flow from US030.
- Integrated with air control area master data from US050 (area must exist before save).
- Integrated in backoffice menu: **Weather Data > Register weather data (US041)**.
- Weather Person test user is seeded via `UserBootstrapper` (e.g. `weather@aicontrol.local`).
- **Bootstrap:** `AiControlBootstrapper` runs `WeatherDataBootstrapper.execute()` after `AirControlAreaBootstrapper` so demo weather exists on first startup.

Demonstration steps:

1. Run `aicontrol.app.backoffice.console`.
2. Login as a user with role `WEATHER_PERSON`.
3. Open **Weather Data > Register weather data (US041)**.
4. Enter a valid area code, ISO date-time, wind direction in `[0, 360]`, and positive wind speed (m/s).
5. Confirm success; try an unknown area code and confirm rejection.
6. After a fresh DB bootstrap, confirm a sample `WEATHER_DATA` row exists for `PT_NORTH` (optional: inspect H2 or rely on `WeatherDataBootstrapper` idempotency).

Validation commands:

- `mvn -pl aicontrol.core -am verify`
- `mvn -pl aicontrol.persistence.impl -am test`

## 7. Observations

- **US041.3 (TCP client):** the delivered client is the **backoffice console** UI. A dedicated TCP presentation adapter would reuse the same application API if required later.
- Domain/application **JaCoCo** line coverage gate (90%) applies to `aicontrol.core`; weather tests live under `eapli.aicontrol.weatherdatamanagement` in test sources, plus `H2WeatherDataRepositoryTest` in `aicontrol.persistence.impl`.
- The README snippets above are illustrative; the executable test suite is in `aicontrol.core` and `aicontrol.persistence.impl` test trees.
