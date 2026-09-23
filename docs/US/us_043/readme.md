# US 043

## 1. Context

US043 introduces weather-data consultation for three actors in Sprint 3:
**Weather Person**, **Pilot**, and **Flight Control Operator**.
The use case is read-only and reuses the existing weather context from US041/US042.

### 1.1 List of issues

Analysis:
- Identify authorized actors and enforce a shared read policy.
- Define the day filter semantics for weather consultation.
- Define expected behavior for unknown areas and empty results.
- Keep consistency with existing aggregates from the global DM.

Design:
- `ConsultWeatherDataController` + `ConsultWeatherDataService` in `weatherdatamanagement.application`.
- Extend `WeatherDataRepository` with query-by-area-and-day.
- Reuse `AirControlAreaRepository.findByAreaCode` for area existence validation.
- **`WeatherDataRepositoryProvider`** → configured **`RepositoryFactory`** (**`InMemoryWeatherDataRepository`** or **`JpaWeatherDataRepository`**).
- Deploy reads via **`WeatherDataDTO`** + **`WeatherDataMapper`** (domain stays persistence-agnostic).

Implement:
- Add controller/service/repository query + console entry point.
- Keep read-only behavior (no writes in this use case).
- Add tests for roles, day filter, unknown area, empty result.

Test:
- Application + repository integration tests.
- Keep `aicontrol.core` JaCoCo gate above 90%.

## 2. Requirements

**US043** As a Weather Person, a Pilot, or a Flight Control operator, I want to consult weather data in the system in a given day and in a specific air control area.

**Acceptance Criteria:**
- US043.1 Filter by **air control area** (`areaCode` exact match).
- US043.2 Filter by **given day** (calendar day window).
- US043.3 Area must exist; otherwise fail with clear error.
- US043.4 Only `WEATHER_PERSON`, `PILOT`, `FLIGHT_CONTROL_OPERATOR` are authorized.
- US043.5 No matches returns empty list (not error).
- US043.6 Auth must be enforced before query execution.
- US043.7 Use case is read-only.

## 3. Analysis

US043 is a read use case over existing weather observations, scoped by
`(areaCode, day)`.

Main analysis decisions:
- Reuse the existing `WeatherData` aggregate and related value objects from the DM.
- Enforce role check in controller with `ensureAuthenticatedUserHasAnyOf(...)`.
- Validate area existence before running the weather query.
- Interpret day filter as full-day interval (`[day 00:00, day+1 00:00)`).
- Return data sorted chronologically and allow empty results.
- Keep forward compatibility with richer weather fields from US042/global DM.

Sources:
- [Domain model partial (concrete)](./puml/DM.puml)
- [Analysis-focused DM view](./analysis/puml/US043-DM.puml)
- [Global domain model](../../global-artifacts/puml/DM.puml)

## 4. Design

The use case is realized with standard layering:
- `ConsultWeatherDataController`: authorization + use case entry point.
- `ConsultWeatherDataService`: input validation + orchestration.
- `WeatherDataRepository`: query contract for `(areaCode, day)`.
- Existing `AirControlAreaRepository`: area existence check.
- `WeatherDataRepositoryProvider` and dual factory strategy (in-memory collections vs JPA on PostgreSQL).

### 4.1 Realization

![Class Diagram](svg/class-diagram.svg)
![Sequence Diagram](svg/sequence-diagram.svg)

Sources:

- [Class diagram source](./design/class-diagram.puml)
- [Sequence diagram source](./design/sequence-diagram.puml)

### 4.2 Acceptance Tests

**Test 1:** Consult returns observations for known area and day (US043.1, US043.2, US043.5)

```java
@Test
void consultReturnsRowsForKnownAreaAndDay() {
    when(areaRepo.findByAreaCode("PT_NORTH"))
            .thenReturn(Optional.of(new AirControlArea("PT_NORTH", 1, 1, 2, 2, 0)));
    when(weatherRepo.findByAreaCodeAndDay("PT_NORTH", day)).thenReturn(List.of(morning, afternoon));

    Iterable<WeatherData> result = service.consultWeatherData("PT_NORTH", day);

    assertEquals(List.of(morning, afternoon), result);
}
```

**Test 2:** Consult returns empty list when no rows match (US043.5)

```java
@Test
void consultReturnsEmptyListWhenNoRowsForDay() {
    when(areaRepo.findByAreaCode("PT_NORTH"))
            .thenReturn(Optional.of(new AirControlArea("PT_NORTH", 1, 1, 2, 2, 0)));
    when(weatherRepo.findByAreaCodeAndDay("PT_NORTH", day)).thenReturn(List.of());

    Iterable<WeatherData> result = service.consultWeatherData("PT_NORTH", day);

    assertTrue(!result.iterator().hasNext());
}
```

**Test 3:** Reject unknown air control area (US043.3)

```java
@Test
void consultRejectsUnknownArea() {
    when(areaRepo.findByAreaCode("UNKNOWN")).thenReturn(Optional.empty());

    assertThrows(IllegalArgumentException.class, () ->
            service.consultWeatherData("UNKNOWN", LocalDate.of(2026, 5, 11)));
}
```

**Test 4:** Controller enforces authorized roles (US043.4, US043.6)

```java
@Test
void consultRequiresAuthorizedRole() {
    doThrow(new IllegalStateException("forbidden"))
            .when(authz).ensureAuthenticatedUserHasAnyOf(
                    AiControlRoles.WEATHER_PERSON,
                    AiControlRoles.PILOT,
                    AiControlRoles.FLIGHT_CONTROL_OPERATOR);

    assertThrows(IllegalStateException.class, () ->
            controller.consultWeatherData("PT_NORTH", LocalDate.of(2026, 5, 11)));
}
```

**Test 5:** Repository applies half-open day window and chronological order (US043.2)

```java
@Test
void findByAreaCodeAndDayReturnsOnlyMatchingAreaAndHalfOpenDayWindowInChronologicalOrder() {
    // rows at 2026-05-10 23:59 and 2026-05-12 00:00 excluded; 09:00 before 14:00
    final List<WeatherData> rows = List.copyOf(repository.findByAreaCodeAndDay("PT_NORTH", day));
    assertEquals(2, rows.size());
    assertEquals(LocalDateTime.of(2026, 5, 11, 9, 0), rows.get(0).date());
}
```

## 5. Implementation

Application layer (`aicontrol.core`):

- `ConsultWeatherDataController` — `ensureAuthenticatedUserHasAnyOf(WEATHER_PERSON, PILOT, FLIGHT_CONTROL_OPERATOR)` then delegates.
- `ConsultWeatherDataService` — validates `areaCode`/`day`, checks area via `AirControlAreaRepository`, queries `WeatherDataRepository.findByAreaCodeAndDay`.
- `WeatherDataRepository.findByAreaCodeAndDay(String areaCode, LocalDate day)`.

Persistence (`aicontrol.persistence.impl`):

- `InMemoryWeatherDataRepository` / `JpaWeatherDataRepository.findByAreaCodeAndDay` — half-open day window `[day 00:00, day+1 00:00)`, exact `areaCode`, ascending time.
- `WeatherDataDTO`, `WeatherDataMapper` — JPA table **`WEATHER_DATA`** on deploy.

Presentation (`aicontrol.app.backoffice.console`):

- `ConsultWeatherDataUI` — prompts for area code and day (`yyyy-MM-dd`), lists observations chronologically or an empty message.
- `MainMenu` — **Weather Data >** (weather person), **Flight Plans >** (pilot), top-level item (flight control operator).
- `BackofficeLoginRoles` — includes `FLIGHT_CONTROL_OPERATOR` so bootstrap user `fco.lis@aicontrol.local` can sign in.

Tests:

- `ConsultWeatherDataServiceTest`
- `ConsultWeatherDataControllerTest`
- `InMemoryWeatherDataRepositoryTest`, `JpaWeatherDataRepositoryTest`, `WeatherDataMapperTest` (day window + ordering)

## 6. Integration / Demonstration

Run from `eapli.base`:

```bash
mvn -B -pl aicontrol.app.backoffice.console -am verify
```

## 7. Observations

- US043 adds no new aggregate; it is a pure read use case.
- Diagrams reflect **InMemory** dev + **JPA/PostgreSQL** deploy; legacy `H2WeatherDataRepository` is removed.
- Rich weather dimensions (cell, altitude band, time window) should remain aligned with the global DM and US042 evolution.
- Open decisions for implementation scope:
  - whether all rich fields from the global DM are exposed in `WeatherData` / `WeatherDataDTO` for consultation output,
  - unit presentation policy in the consultation UI,
  - multi-row UI presentation strategy for large result sets.
