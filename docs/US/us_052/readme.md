# US 052

*This is an example template*

## 1. Context

This is the first implementation of the airport registration functionality. The task involves creating the domain model, application services, and bootstrap data for registering airports in air control areas.

### 1.1 List of issues

Analysis:

Design:

Implement:

Test:


## 2. Requirements

**US G052** As a Backoffice Operator, I want to register an airport in a given air control area.

**Acceptance Criteria:**

- US052.1 The airport must be associated with exactly one air control area.
- US052.2 ICAO and IATA codes must be unique worldwide.
- US052.3 Coordinates and elevation (meters) must be valid.
- US052.4 Bootstrap support is required.

**Dependencies/References:**

*Regarding this requirement we understand that it relates to...*

## 3. Analysis

*In this section, the team should report the study/analysis/comparison that was done in order to take the best design decisions for the requirement. This section should also include supporting diagrams/artifacts (such as domain model; use case diagrams, etc.),*

## 4. Design

*In this sections, the team should present the solution design that was adopted to solve the requirement. This should include, at least, a diagram of the realization of the functionality (e.g., sequence diagram) and the specification of the main tests used to validade the functionality. A class diagram may be useful to describe the classes involved.*

### 4.1. Realization

![a class diagram](class-diagram-01.svg "A Class Diagram")


### 4.2. Acceptance Tests

Business rules tests were created in:

- `eapli.base/aicontrol.core/src/test/java/eapli/aicontrol/airportmanagement/domain/AirportTest.java`
- `eapli.base/aicontrol.core/src/test/java/eapli/aicontrol/airportmanagement/domain/AirportCoordinatesTest.java`
- `eapli.base/aicontrol.core/src/test/java/eapli/aicontrol/airportmanagement/domain/AirControlAreaTest.java`

These files follow the project test organization style (one test class per domain concept) and are prepared as placeholders for invariant tests.

Planned invariant-focused acceptance tests:

**Test 1:** Creates an airport with valid coordinates, positive elevation, and one valid air control area association.

**Refers to Acceptance Criteria:** US052.1, US052.3

```java
@Test
void createValidAirport() {
    final AirportCoordinates coordinates = new AirportCoordinates(41.1579, -8.6291);
    final Airport airport = new Airport("Porto Airport", "Maia", "OPO", "LPPR", coordinates, 69.0, "PT_NORTH");

    assertEquals("OPO", airport.iataCode());
}
```

**Test 2:** Rejects airport creation when elevation is invalid (negative value).

**Refers to Acceptance Criteria:** US052.3

```java
@Test
void rejectInvalidElevation() {
    final AirportCoordinates coordinates = new AirportCoordinates(41.1579, -8.6291);

    assertThrows(IllegalArgumentException.class,
            () -> new Airport("Porto Airport", "Maia", "OPO", "LPPR", coordinates, -1.0, "PT_NORTH"));
}
```

**Test 3:** Rejects coordinate creation for invalid latitude/longitude ranges.

**Refers to Acceptance Criteria:** US052.3

```java
@Test
void rejectLatitudeAndLongitudeOutsideRange() {
    assertThrows(IllegalArgumentException.class, () -> new AirportCoordinates(91.0, -8.6291));
    assertThrows(IllegalArgumentException.class, () -> new AirportCoordinates(41.1579, -181.0));
}
```

**Test 4:** Rejects airport creation when air control area association is missing or blank.

**Refers to Acceptance Criteria:** US052.1

```java
@Test
void rejectMissingAirControlAreaAssociation() {
    final AirportCoordinates coordinates = new AirportCoordinates(41.1579, -8.6291);

    assertThrows(IllegalArgumentException.class,
            () -> new Airport("Porto Airport", "Maia", "OPO", "LPPR", coordinates, 69.0, " "));
}
```

**Test 5:** Validates strict containment rule by confirming a boundary coordinate is not strictly inside an air control area.

**Refers to Acceptance Criteria:** US052.1, US052.3

```java
@Test
void boundaryCoordinateIsNotStrictlyInsideArea() {
    final AirControlArea area = new AirControlArea("PT_NORTH", 40.0, -9.0, 42.0, -7.0);
    final AirportCoordinates boundaryPoint = new AirportCoordinates(40.0, -8.5);

    assertFalse(area.containsStrictly(boundaryPoint));
}
```

**Note:** Uniqueness tests for IATA/ICAO (US052.2) will be finalized in application/service tests when repositories and registration service are implemented.

```java
@Test
void rejectDuplicateCodes() {
    when(airportRepository.existsByIataCode("OPO")).thenReturn(true);

    assertThrows(IllegalArgumentException.class,
            () -> service.registerAirport("Porto Airport", "Maia", "OPO", "LPPR", coordinates, 69.0, "PT_NORTH"));
}
```



## 5. Implementation

*In this section the team should present, if necessary, some evidencies that the implementation is according to the design. It should also describe and explain other important artifacts necessary to fully understand the implementation like, for instance, configuration files.*

*It is also a best practice to include a listing (with a brief summary) of the major commits regarding this requirement.*

## 6. Integration/Demonstration

*In this section the team should describe the efforts realized in order to integrate this functionality with the other parts/components of the system*

*It is also important to explain any scripts or instructions required to execute an demonstrate this functionality*

## 7. Observations

The design ensures data integrity through domain validations and repository checks. The "strictly contains" check for coordinates ensures airports are properly inside areas, not on boundaries. Bootstrap support allows for initial system setup.
