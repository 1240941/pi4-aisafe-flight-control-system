# US 050

## 1. Context

This user story belongs to the AISafe backoffice configuration module. The system requires the definition of air control areas so that airports, weather data, and flight control operations can be associated with valid managed regions.

This functionality is part of the Sprint 2 EAPLI-related user stories and is marked as mandatory.

### 1.1 List of issues

Analysis:

* Identify required data for an air control area.
* Determine uniqueness rules for the area code.
* Define what constitutes valid geographic boundaries.

Design:

* Model the Air Control Area entity and validation rules.
* Define repository/service/controller interactions.

Implement:

* Create registration use case.
* Add uniqueness and boundary validation.
* Support bootstrap creation.

Test:

* Verify successful creation.
* Verify duplicate area code rejection.
* Verify invalid boundaries rejection.
* Verify bootstrap loading.

## 2. Requirements

**US050** As a Backoffice Operator, I want to register an air control area. The area code must be unique in the system. Geographic boundaries must be valid.

This must also be achievable by a bootstrap process.

**Acceptance Criteria:**

* US050.1 A Backoffice Operator can register an air control area.
* US050.2 The area code must be unique in the system.
* US050.3 Geographic boundaries must be validated before creation.
* US050.4 The system must support creation through bootstrap initialization.

**Dependencies/References:**

* Air control areas are later used by airports (US052).
* Air control areas are used for weather data registration/consultation (US041–US043).
* Air control simulations operate on areas.

## 3. Analysis

An air control area represents a managed geographic region used by flight control services. Since airports must belong to exactly one air control area, this entity becomes foundational.

Main business rules:

* Unique business identifier (area code).
* Geographic limits must be coherent and valid.
* Persisted data should support future queries and associations.
* Bootstrap data enables initial system setup.

## 4. Design

### 4.1 Realization

Suggested components:

* **AirControlArea** (domain entity)
* **AirControlAreaCode** (value object)
* **Boundary** (value object for geographic limits)
* **AirControlAreaRepository**
* **RegisterAirControlAreaController**
* **Bootstrapper**

Flow:

1. Backoffice Operator submits area data.
2. Controller validates input.
3. Repository checks uniqueness of code.
4. Domain validates boundaries.
5. Entity is persisted.

### 4.2 Acceptance Tests

**Test 1:** Registers an area with valid unique code and valid boundaries.

**Refers to Acceptance Criteria:** US050.1, US050.2, US050.3

```java
@Test
void registerValidAirControlArea() {
when(repo.existsByAreaCode("PT01")).thenReturn(false);
when(repo.save(any(AirControlArea.class))).thenAnswer(inv -> inv.getArgument(0));

    AirControlArea result =
        controller.registerAirControlArea(
            "PT01",
            40.0, -9.0,
            42.0, -7.0,
            5000.0
        );

    assertNotNull(result);
    verify(repo).save(any(AirControlArea.class));
}
```

**Test 2:** Rejects duplicated area code.

**Refers to Acceptance Criteria:** US050.2

```java
@Test
void rejectDuplicateAreaCode() {
when(repo.existsByAreaCode("PT01")).thenReturn(true);

    assertThrows(IllegalArgumentException.class, () ->
        controller.registerAirControlArea(
            "PT01",
            40.0, -9.0,
            42.0, -7.0,
            5000.0
        ));

    verify(repo, never()).save(any());
}
```

**Test 3:** Rejects invalid geographic boundaries.

**Refers to Acceptance Criteria:** US050.3

```java
@Test
void rejectInvalidBoundaries() {
when(repo.existsByAreaCode("PT01")).thenReturn(false);

    assertThrows(IllegalArgumentException.class, () ->
        controller.registerAirControlArea(
            "PT01",
            45.0, -9.0,
            40.0, -7.0,
            5000.0
        ));
}
```

**Test 4:** Loads predefined areas through bootstrap.

**Refers to Acceptance Criteria:** US050.4

```java
@Test
void bootstrapRegistersInitialAreas() {
when(repo.existsByAreaCode(anyString())).thenReturn(false);
when(repo.save(any(AirControlArea.class))).thenAnswer(inv -> inv.getArgument(0));

    boolean result = bootstrapper.execute();

    assertTrue(result);
    verify(repo, atLeastOnce()).save(any(AirControlArea.class));
}
```

## 5. Implementation

Implementation should include:

* Domain validations for area code and boundaries.
* Persistence mapping for AirControlArea.
* Application/controller layer for registration.
* Bootstrap script/class for default data loading.

## 6. Integration/Demonstration

This functionality integrates with:

* Airport registration (areas required for airport association).
* Weather services by area.
* Flight control simulations by region.

Demonstration steps:

1. Login as Backoffice Operator.
2. Register a new air control area.
3. Confirm persistence.
4. Restart system and verify bootstrap data exists.

## 7. Observations

The project requirements document does not define the exact boundary format (polygon, rectangle, coordinates list, etc.). The team must choose a consistent representation and document the validation rules adopted.
