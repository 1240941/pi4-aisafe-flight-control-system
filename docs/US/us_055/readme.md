# US 055

## 1. Context

US055 is part of Sprint 2 and introduces aircraft model registration by Backoffice Operators.
It depends on engine model master data from US056 and provides the base entity used by later aircraft certification and operational stories.

This implementation follows the same architectural style used in US031/US061:
- UI in `app.backoffice.console`,
- use case orchestration in `core.application`,
- business invariants in `core.domain`,
- and repository implementation in `persistence.impl` accessed through provider pattern.

### 1.1 List of issues

Analysis:
- Clarify mandatory aircraft model data (identity, type, weights/performance parameters, certified engines).
- Confirm uniqueness rule for aircraft models and constraints on certified engine references.
- Confirm requirement constraint: at least one engine model and all certified engines of the same type.

Design:
- Keep controller thin and enforce authorization in application boundary.
- Validate duplicate aircraft model identity before persistence.
- Validate engine references against engine repository and enforce same `EngineType`.

Implement:
- Add `RegisterAircraftModelController`/`RegisterAircraftModelService`.
- Add `AircraftModel` aggregate and value objects used by the use case.
- Add H2 repository implementation and repository provider.
- Integrate with backoffice menu and bootstrap execution path.

Test:
- Validate successful registration with unique identity and valid engines.
- Validate duplicate and invalid engine scenarios.
- Validate authorization and provider behavior.
- Validate persistence integration through H2 repository tests.

## 2. Requirements

**US055** As a Backoffice Operator, I want to register a new aircraft model to be used by the system.

The model includes aircraft technical data and certified engines.
At least one certified engine must be provided, and all certified engines are assumed to be of the same engine type.

**Acceptance Criteria:**

- US055.1 Only Backoffice Operators can register aircraft models.
- US055.2 Aircraft model identity is unique (model name + manufacturer).
- US055.3 Registration requires complete technical aircraft data.
- US055.4 At least one certified engine must be provided and each must exist.
- US055.5 All certified engines for the model must share the same engine type.
- US055.6 Registration can be executed in bootstrap context.

**Dependencies/References:**

- `US030` (Authentication/authorization).
- `US056` (Engine model registration), consumed by certified engine validation.
- `docs/US/us_010/puml/DM.puml` (domain alignment).
- `docs/US/us_055/analysis/puml/US055-DM.puml`.

## 3. Analysis

US055 is a master-data use case with strong consistency constraints:

- **Aircraft identity:** business uniqueness by `(modelName, manufacturerName)`.
- **Technical completeness:** performance and weight fields must be valid.
- **Engine consistency:** each certified engine must exist and all certified engines must share the same `EngineType`.
- **Authorization:** action is restricted to `BACKOFFICE_OPERATOR`.

The use case intentionally validates engine references at registration time to avoid downstream inconsistencies in certification and operations.

Supporting artifacts:
- Domain model partial: `docs/US/us_055/analysis/puml/US055-DM.puml`
- Full domain model reference: `docs/US/us_010/puml/DM.puml`

## 4. Design

US055 realization was designed with clear boundaries:
- `RegisterAircraftModelUI` handles console input/output.
- `RegisterAircraftModelController` enforces authorization and delegates.
- `RegisterAircraftModelService` performs business orchestration and validation.
- `AircraftModelRepository`/`EngineModelRepository` provide persistence lookups.
- `AircraftModel` aggregate enforces domain invariants.

### 4.1. Realization

![a class diagram](./design/svg/US055-CD.svg "A Class Diagram")
![a sequence diagram](./design/svg/US055-SD.svg "A Sequence Diagram")

Direct links:
- [Domain model SVG](./analysis/svg/US055-DM.svg)
- [Class diagram SVG](./design/svg/US055-CD.svg)
- [Sequence diagram SVG](./design/svg/US055-SD.svg)

PlantUML sources:
- [Domain model source](./analysis/puml/US055-DM.puml)
- [Class diagram source](./design/puml/US055-CD.puml)
- [Sequence diagram source](./design/puml/US055-SD.puml)

### 4.2. Acceptance Tests

**Test 1:** Verifies successful registration with unique identity and valid certified engine references.  
**Refers to Acceptance Criteria:** US055.1, US055.2, US055.3, US055.4, US055.5

```java
@Test
void registerSavesWhenUniqueAndEnginesShareType() {
    when(aircraftRepo.findByNameAndManufacturer("737-800", "Boeing")).thenReturn(Optional.empty());
    when(engineRepo.findByNameAndManufacturer("CFM56-7B", "CFM International"))
            .thenReturn(Optional.of(engine));
    when(aircraftRepo.save(any(AircraftModel.class))).thenReturn(saved);

    final AircraftModel result = service.registerAircraftModel(...);

    assertSame(saved, result);
}
```

**Test 2:** Verifies duplicate aircraft model identity is rejected.  
**Refers to Acceptance Criteria:** US055.2

```java
@Test
void registerRejectsDuplicateAircraftKey() {
    when(aircraftRepo.findByNameAndManufacturer("737-800", "Boeing"))
            .thenReturn(Optional.of(mock(AircraftModel.class)));

    assertThrows(IllegalArgumentException.class, () -> service.registerAircraftModel(...));
}
```

**Test 3:** Verifies registration is rejected when certified engines are missing/invalid.  
**Refers to Acceptance Criteria:** US055.4

```java
@Test
void registerRejectsWhenReferencedEngineNotFound() {
    when(aircraftRepo.findByNameAndManufacturer("737-800", "Boeing")).thenReturn(Optional.empty());
    when(engineRepo.findByNameAndManufacturer("CFM56-7B", "CFM International")).thenReturn(Optional.empty());

    assertThrows(IllegalArgumentException.class, () -> service.registerAircraftModel(...));
}
```

**Test 4:** Verifies mixed engine types are rejected.  
**Refers to Acceptance Criteria:** US055.5

```java
@Test
void registerRejectsMixedEngineTypes() {
    when(engineRepo.findByNameAndManufacturer("CFM56-7B", "CFM International")).thenReturn(Optional.of(turbofan));
    when(engineRepo.findByNameAndManufacturer("PT6A-34", "Pratt & Whitney")).thenReturn(Optional.of(turboprop));

    assertThrows(IllegalArgumentException.class, () -> service.registerAircraftModel(...));
}
```

**Test 5:** Verifies controller enforces Backoffice Operator authorization.  
**Refers to Acceptance Criteria:** US055.1

```java
@Test
void registerAircraftModelRequiresBackofficeAuthorization() {
    doThrow(new IllegalStateException("forbidden"))
            .when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.BACKOFFICE_OPERATOR);

    assertThrows(IllegalStateException.class, () -> controller.registerAircraftModel(...));
}
```

## 5. Implementation

Implemented artifacts:

Domain:
- `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/aircraftmodelmanagement/domain/AircraftModel.java`
- `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/aircraftmodelmanagement/domain/AircraftModelId.java`
- `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/aircraftmodelmanagement/domain/AircraftType.java`
- `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/aircraftmodelmanagement/domain/CertifiedEngineReference.java`
- `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/aircraftmodelmanagement/domain/CertifiedEngineName.java`
- `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/aircraftmodelmanagement/domain/EngineCompatibilityPolicy.java`

Application:
- `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/aircraftmodelmanagement/application/RegisterAircraftModelController.java`
- `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/aircraftmodelmanagement/application/RegisterAircraftModelService.java`
- `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/aircraftmodelmanagement/application/AircraftModelRepositoryProvider.java`
- `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/aircraftmodelmanagement/application/AddCertifiedEngineController.java`
- `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/aircraftmodelmanagement/application/AddCertifiedEngineService.java`

Repository contract/provider:
- `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/aircraftmodelmanagement/repositories/AircraftModelRepository.java`

Persistence:
- `eapli.base/aicontrol.persistence.impl/src/main/java/eapli/aicontrol/persistence/impl/h2/H2AircraftModelRepository.java`
- `eapli.base/aicontrol.persistence.impl/src/main/java/eapli/aicontrol/persistence/impl/jpa/JpaRepositoryFactory.java` (aircraft repository binding)

Backoffice integration:
- `eapli.base/aicontrol.app.backoffice.console/src/main/java/eapli/aicontrol/app/backoffice/console/presentation/aircraftmodelmanagement/RegisterAircraftModelUI.java`
- `eapli.base/aicontrol.app.backoffice.console/src/main/java/eapli/aicontrol/app/backoffice/console/presentation/MainMenu.java`
- `eapli.base/aicontrol.app.backoffice.console/src/main/java/eapli/aicontrol/app/backoffice/console/infrastructure/bootstrap/AircraftModelBootstrapper.java`
- `eapli.base/aicontrol.app.backoffice.console/src/main/java/eapli/aicontrol/app/backoffice/console/infrastructure/bootstrap/AiControlBootstrapper.java`

Implementation notes:
- Authorization is enforced in `RegisterAircraftModelController` using `AiControlRoles.BACKOFFICE_OPERATOR`.
- Duplicate check is performed by `findByNameAndManufacturer`.
- Engine references are validated through `EngineModelRepository.findByNameAndManufacturer`.
- Same-engine-type invariant is enforced in `RegisterAircraftModelService`.
- Repository/provider architecture follows the same US031/US061 pattern.

## 6. Integration/Demonstration

Integration points:
- Integrated with auth/authz flow from US030.
- Integrated with engine model master data from US056.
- Integrated in backoffice menu (`Aircraft Models > Register aircraft model`).
- Integrated in bootstrap chain after engine bootstrap.

Demonstration steps:
1. Run `aicontrol.app.backoffice.console`.
2. Login as Backoffice Operator.
3. Open `Aircraft Models > Register aircraft model`.
4. Register an aircraft model with valid engine references.
5. Repeat with duplicate `(model, manufacturer)` and confirm rejection.
6. Try mixed engine types in certified list and confirm rejection.

Validation commands:
- `mvn -pl aicontrol.core -am verify`
- `mvn -pl aicontrol.persistence.impl -am test`

## 7. Observations

- US055 currently supports both the new `(model, manufacturer)` identity and legacy compatibility methods used by earlier tests/flows.
- Domain/application JaCoCo checks remain enforced in `aicontrol.core` (minimum 90% line coverage).
- Engine consistency validation at registration time reduces downstream validation complexity in certification-related use cases.
