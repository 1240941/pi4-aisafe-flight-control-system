# US 052

## 1. Context

As a Backoffice Operator, this user story introduces airport registration in a given air control area, with domain invariants, uniqueness validations, persistence support, console interaction, and bootstrap data.

### 1.1 List of issues

Analysis:

* Identify required data to register an airport in an air control area.
* Determine uniqueness rules for IATA and ICAO codes.
* Define valid coordinate and altitude constraints.

Design:

* Model `Airport`, `AirportCoordinates`, `GeoCoordinates`, `RectangularExtent`, and area containment rules.
* Define repository/service/controller interactions for registration.

Implement:

* Create airport registration use case in the application layer.
* Add uniqueness and geographic business validations.
* Support H2 persistence, backoffice UI flow, and bootstrap creation.

Test:

* Verify successful airport registration with valid input.
* Verify duplicate IATA/ICAO rejection.
* Verify invalid coordinates/altitude rejection.
* Verify air control area existence/containment validation and minimum fuel constraints.
* Verify bootstrap loading of predefined areas and airports.

## 2. Requirements

**US G052** As a Backoffice Operator, I want to register an airport in a given air control area.

**Acceptance Criteria**

- US052.1 The airport must be associated with exactly one air control area.
- US052.2 ICAO and IATA codes must be unique worldwide.
- US052.3 Coordinates and altitude (meters) must be valid.
- US052.4 Bootstrap support is required.

## 3. Analysis

The implementation was split by responsibility:

- Domain invariants in `airportmanagement.domain`.
- Use case orchestration and business checks in `airportmanagement.application`.
- Persistence contracts and H2 implementations in `airportmanagement.repositories` and `airportmanagement.application`.
- Backoffice interaction and bootstrap integration in `aicontrol.app.backoffice.console`.

![Domain Model](svg\DM.svg)

## 4. Design

### 4.1 Realization

![Class Diagram](svg\class-diagram.svg)
![Sequence Diagram](svg\sequence-diagram.svg)

### 4.2 Acceptance Tests

**Test 1:** Registers an airport with valid unique codes, valid coordinates/altitude, an existing area, and country association.

**Refers to Acceptance Criteria:** US052.1, US052.2, US052.3

```java
@Test
void registerSavesWhenCodesAreUniqueAndCoordinatesInsideArea() {
    final AirportRepository airportRepository = mock(AirportRepository.class);
    final AirControlAreaRepository areaRepository = mock(AirControlAreaRepository.class);
    final RegisterAirportService service = new RegisterAirportService(airportRepository, areaRepository);
    final AirportCoordinates coordinates = new AirportCoordinates(41.1579, -8.6291);
    final AirControlArea area = new AirControlArea("PT_NORTH", 40.0, -9.0, 42.0, -7.0, 500.0);

    when(airportRepository.existsByIataCode("OPO")).thenReturn(false);
    when(airportRepository.existsByIcaoCode("LPPR")).thenReturn(false);
    when(areaRepository.findByAreaCode("PT_NORTH")).thenReturn(Optional.of(area));
    when(airportRepository.save(any(Airport.class))).thenAnswer(inv -> inv.getArgument(0));

    final Airport result = service.registerAirport(
            "Porto Airport", "Maia", "OPO", "LPPR", coordinates, 69.0, "PT_NORTH", "PT");

    assertEquals("OPO", result.iataCode());
}
```

**Source:** `eapli.base/aicontrol.core/src/test/java/eapli/aicontrol/airportmanagement/application/RegisterAirportServiceTest.java`

**Test 2:** Rejects duplicate airport codes (IATA/ICAO).

**Refers to Acceptance Criteria:** US052.2

```java
@Test
void registerRejectsDuplicateIataCode() {
    final AirportRepository airportRepository = mock(AirportRepository.class);
    final AirControlAreaRepository areaRepository = mock(AirControlAreaRepository.class);
    final RegisterAirportService service = new RegisterAirportService(airportRepository, areaRepository);
    final AirportCoordinates coordinates = new AirportCoordinates(41.1579, -8.6291);

    when(airportRepository.existsByIataCode("OPO")).thenReturn(true);

    assertThrows(IllegalArgumentException.class, () -> service.registerAirport(
            "Porto Airport", "Maia", "OPO", "LPPR", coordinates, 69.0, "PT_NORTH", "PT"));
    verify(airportRepository, never()).save(any());
}
```

**Source:** `eapli.base/aicontrol.core/src/test/java/eapli/aicontrol/airportmanagement/application/RegisterAirportServiceTest.java`

**Test 3:** Rejects invalid coordinates and altitude.

**Refers to Acceptance Criteria:** US052.3

```java
@Test
void rejectLatitudeOutsideRange() {
    assertThrows(IllegalArgumentException.class,
            () -> new AirportCoordinates(91.0, -8.6291));
}

@Test
void rejectInvalidAltitude() {
    final AirportCoordinates coordinates = new AirportCoordinates(41.1579, -8.6291);
    assertThrows(IllegalArgumentException.class,
            () -> new Airport("Porto Airport", "Maia", "OPO", "LPPR", coordinates, -1.0, "PT_NORTH", "PT"));
}
```

**Source:** `eapli.base/aicontrol.core/src/test/java/eapli/aicontrol/airportmanagement/domain/AirportCoordinatesTest.java` and `eapli.base/aicontrol.core/src/test/java/eapli/aicontrol/airportmanagement/domain/AirportTest.java`

**Test 4:** Rejects registration when area does not exist or coordinates are outside area limits.

**Refers to Acceptance Criteria:** US052.1, US052.3

```java
@Test
void registerRejectsWhenAreaDoesNotExist() {
    when(airportRepository.existsByIataCode("OPO")).thenReturn(false);
    when(airportRepository.existsByIcaoCode("LPPR")).thenReturn(false);
    when(areaRepository.findByAreaCode("PT_NORTH")).thenReturn(Optional.empty());

    assertThrows(IllegalArgumentException.class, () -> service.registerAirport(
            "Porto Airport", "Maia", "OPO", "LPPR", coordinates, 69.0, "PT_NORTH", "PT"));
}
```

**Source:** `eapli.base/aicontrol.core/src/test/java/eapli/aicontrol/airportmanagement/application/RegisterAirportServiceTest.java`

**Test 5:** Verifies bootstrap support for predefined data loading.

**Refers to Acceptance Criteria:** US052.4

```java
public boolean execute() {
    try {
        airControlAreaRepository.save(new AirControlArea("PT_NORTH", 40.0, -9.0, 42.0, -7.0, 500.0));
        airControlAreaRepository.save(new AirControlArea("PT_CENTER", 38.5, -9.5, 40.2, -7.2, 450.0));

        service.registerAirport("Porto Airport", "Maia", "OPO", "LPPR",
                new AirportCoordinates(41.242, -8.678), 69.0, "PT_NORTH", "PT");
        service.registerAirport("Viseu Airport", "Viseu", "VSE", "LPVZ",
                new AirportCoordinates(40.725, -7.888), 628.0, "PT_CENTER", "PT");
        return true;
    } catch (final IllegalArgumentException ex) {
        return true;
    } catch (final Exception ex) {
        return false;
    }
}
```

**Source:** `eapli.base/aicontrol.app.backoffice.console/src/main/java/eapli/aicontrol/app/backoffice/console/infrastructure/bootstrap/AirportBootstrapper.java`

## 5. Implementation

### 5.1 Core Domain and Application

- `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/airportmanagement/domain/Airport.java`
- `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/airportmanagement/domain/AirportCoordinates.java`
- `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/airportmanagement/domain/GeoCoordinates.java`
- `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/airportmanagement/domain/RectangularExtent.java`
- `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/airportmanagement/domain/AirControlArea.java`
- `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/airportmanagement/application/RegisterAirportService.java`
- `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/airportmanagement/application/RegisterAirportController.java`

### 5.2 Persistence

- `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/airportmanagement/repositories/AirportRepository.java`
- `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/airportmanagement/repositories/AirControlAreaRepository.java`
- `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/airportmanagement/application/H2AirportRepository.java`
- `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/airportmanagement/application/H2AirControlAreaRepository.java`

### 5.3 Backoffice Integration

- `eapli.base/aicontrol.app.backoffice.console/src/main/java/eapli/aicontrol/app/backoffice/console/presentation/airport/RegisterAirportUI.java`
- `eapli.base/aicontrol.app.backoffice.console/src/main/java/eapli/aicontrol/app/backoffice/console/presentation/MainMenu.java`
- `eapli.base/aicontrol.app.backoffice.console/src/main/java/eapli/aicontrol/app/backoffice/console/infrastructure/bootstrap/AirportBootstrapper.java`
- `eapli.base/aicontrol.app.backoffice.console/src/main/java/eapli/aicontrol/app/backoffice/console/infrastructure/bootstrap/AiControlBootstrapper.java`

## 6. Integration/Demonstration

From the Backoffice application:

1. Login with a Backoffice Operator account.
2. Navigate to `Airports > Register airport`.
3. Provide airport data, including area code, coordinates, altitude, and country ISO code.
4. Validate successful creation or domain error message.

Bootstrap creates initial air control areas and airports during application startup.

## 7. Observations

- Domain invariants are enforced at entity/value object level.
- Uniqueness and area containment checks are enforced in application service layer.
- Persistence uses H2 repositories consistent with existing project style.
- Coverage gate (`0.90`) is enforced in `aicontrol.core` for domain and application packages.
