# US 056

## 1. Context

US056 is part of Sprint 2 basic configuration work and introduces registration of aircraft engine models by Backoffice Operators. This is the first implementation cycle for engine model master data and is foundational for US055/US057, where aircraft models depend on valid and unique engine model records.

### 1.1 List of issues

Analysis:
- Clarify which engine model attributes are mandatory according to requirements (`name`, `manufacturer`, `type`, `power`, `fuel`, `efficiency`).
- Define uniqueness rule precisely: `(model name + manufacturer)` must be unique.
- Define whether engine model identity should be business-based and human-readable for backoffice operations.

Design:
- Model `EngineModel` as an aggregate root in the corresponding aggregate.
- Enforce `(name, manufacturer)` uniqueness as an invariant at domain/service level and at persistence level.
- Use value-object style constraints for numeric technical attributes (positive/non-null bounds).

Implement:
- Add use-case entrypoint for Backoffice Operator to create engine model.
- Validate mandatory attributes and uniqueness before persistence.
- Support bootstrap creation path, as required by US056.

Test:
- Validate successful creation with valid unique `(name, manufacturer)`.
- Validate rejection for duplicate `(name, manufacturer)`.
- Validate rejection for missing/invalid technical fields.
- Validate authorization guard (Backoffice Operator role).


## 2. Requirements

**US056** As a Backoffice Operator, I want to register a new engine model to be used by aircraft.

The model’s name and manufacturer combination must be unique. Other important information regarding engine type, power, fuel, and efficiency should be included. This must also be achievable through a bootstrap process.

**Acceptance Criteria:**

- US056.1 Only authorized Backoffice Operators can register engine models.
- US056.2 The pair `(model name, manufacturer)` must be unique in the system.
- US056.3 Engine model registration requires core technical attributes (`type`, `power`, `fuel`, `efficiency`) and they must be valid.
- US056.4 Registration must be available through bootstrap data loading.

**Dependencies/References:**

- `Project_Requirements_V2a.pdf` (US056 and section `3.2` aircraft/engine concepts).
- `US055` (Create aircraft model), which consumes engine model references.
- `US057` and `US058`, which add/remove certified engines in aircraft models.
- `US030` (AuthN/AuthZ), for role-based access enforcement.
- `docs/US/us_010/puml/DM.puml` and `docs/US/us_010/readme.md` (domain/invariant alignment).

## 3. Analysis

US056 is a master-data use case with strong integrity constraints. The critical design decision is to model uniqueness by business meaning, not technical surrogate IDs, so engine models remain stable references for later use cases and documentation.

Key analysis decisions:
- **Identity strategy:** use business uniqueness `(name, manufacturer)` as the primary functional identity rule.
- **Validation strategy:** enforce invariants in domain/application layer before save, and mirror uniqueness in persistence for safety.
- **Attribute completeness:** include the required technical fields from requirements (`type`, `power`, `fuel`, `efficiency`) at creation time to avoid incomplete records.
- **Authorization boundary:** Backoffice Operator is the actor; access check must be enforced in the use-case controller/service.
- **Forward compatibility:** US055/US057 rely on engine model correctness, so validation in US056 must be strict to prevent downstream inconsistencies.

Supporting artifacts:
- Domain model partial (this US): `docs/US/us_056/analysis/DM.puml`
- Full domain model reference: `docs/US/us_010/puml/DM.puml`
- Invariants reference: `docs/US/us_010/readme.md`

## 4. Design

The design separates:
- domain perspective (partial domain model with US056 concepts and invariants),
- realization perspective (application flow from actor to controller/service/repository and aggregate validation).

### 4.1. Realization

![a class diagram](./svg/class-diagram.svg "A Class Diagram")
![a sequence diagram](./svg/sequence-diagram.svg "A Sequence Diagram")

Direct SVG links:
- [Class diagram SVG](./svg/class-diagram.svg)
- [Sequence diagram SVG](./svg/sequence-diagram.svg)

PlantUML sources:
- [Domain model partial](./analysis/DM.puml)
- [Class diagram source](./design/puml/class-diagram.puml)
- [Sequence diagram source](./design/puml/sequence-diagram.puml)


### 4.2. Acceptance Tests

**Test 1:** Verifies successful registration when `(name, manufacturer)` is unique and technical attributes are valid.

**Refers to Acceptance Criteria:** US056.1, US056.2, US056.3

```java
@Test
void registerEngineModelWithValidUniqueData() {
    when(repo.existsByNameAndManufacturer("CFM56-7B", "CFM International")).thenReturn(false);
    when(repo.save(any(EngineModel.class))).thenAnswer(inv -> inv.getArgument(0));

    final EngineModel result = controller.registerEngineModel(
            "CFM56-7B", "CFM International", EngineType.TURBOFAN, 121.4, "Jet A-1", 0.86);

    assertNotNull(result);
    verify(repo).save(any(EngineModel.class));
}
```

**Test 2:** Verifies registration is rejected when an engine model with same `(name, manufacturer)` already exists.

**Refers to Acceptance Criteria:** US056.2

```java
@Test
void rejectDuplicateNameAndManufacturer() {
    when(repo.existsByNameAndManufacturer("CFM56-7B", "CFM International")).thenReturn(true);

    assertThrows(IllegalArgumentException.class, () ->
            controller.registerEngineModel(
                    "CFM56-7B", "CFM International", EngineType.TURBOFAN, 121.4, "Jet A-1", 0.86));

    verify(repo, never()).save(any());
}
```

**Test 3:** Verifies registration is rejected for invalid technical values (e.g., non-positive power or efficiency).

**Refers to Acceptance Criteria:** US056.3

```java
@Test
void rejectInvalidTechnicalValues() {
    when(repo.existsByNameAndManufacturer("PT6A-34", "Pratt & Whitney")).thenReturn(false);

    assertThrows(IllegalArgumentException.class, () ->
            controller.registerEngineModel(
                    "PT6A-34", "Pratt & Whitney", EngineType.TURBOPROP, -1.0, "Jet A", 0.78));

    assertThrows(IllegalArgumentException.class, () ->
            controller.registerEngineModel(
                    "PT6A-35", "Pratt & Whitney", EngineType.TURBOPROP, 560.0, "Jet A", 0.0));
}
```

**Test 4:** Verifies only Backoffice Operator can execute the registration command.

**Refers to Acceptance Criteria:** US056.1

```java
@Test
void registerEngineModelRequiresBackofficeRole() {
    doThrow(new IllegalStateException("forbidden"))
            .when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.BACKOFFICE_OPERATOR);

    assertThrows(IllegalStateException.class, () ->
            controller.registerEngineModel(
                    "GE90-115B", "GE Aerospace", EngineType.TURBOFAN, 513.0, "Jet A-1", 0.89));
}
```

**Test 5:** Verifies bootstrap process can create initial engine model entries.

**Refers to Acceptance Criteria:** US056.4

```java
@Test
void bootstrapRegistersInitialEngineModels() {
    when(repo.existsByNameAndManufacturer(anyString(), anyString())).thenReturn(false);
    when(repo.save(any(EngineModel.class))).thenAnswer(inv -> inv.getArgument(0));

    final boolean result = bootstrapper.execute();

    assertTrue(result);
    verify(repo, atLeastOnce()).save(any(EngineModel.class));
}
```

## 5. Implementation

*In this section the team should present, if necessary, some evidencies that the implementation is according to the design. It should also describe and explain other important artifacts necessary to fully understand the implementation like, for instance, configuration files.*

*It is also a best practice to include a listing (with a brief summary) of the major commits regarding this requirement.*

## 6. Integration/Demonstration

*In this section the team should describe the efforts realized in order to integrate this functionality with the other parts/components of the system*

*It is also important to explain any scripts or instructions required to execute an demonstrate this functionality*

## 7. Observations

*This section should be used to include any content that does not fit any of the previous sections.*

*The team should present here, for instance, a critical prespective on the developed work including the analysis of alternative solutioons or related works*

*The team should include in this section statements/references regarding third party works that were used in the development this work.*