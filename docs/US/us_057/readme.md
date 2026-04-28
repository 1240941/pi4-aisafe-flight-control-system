# US 057 - Add Engine to Aircraft Model

## 1. Context

US057 extends the aircraft model lifecycle by allowing a Backoffice Operator to add an engine model to an aircraft model's list of certified engines.
This use case depends directly on prior catalog use cases: aircraft models (US055) and engine models (US056).

Current project state:
- engine model management exists in `aicontrol.core` (`enginemodelmanagement`);
- aircraft model management has not been implemented yet in `aicontrol.*`.

Goal in this iteration:
- establish analysis and design artifacts for US057;
- stage acceptance tests first (TDD Red phase) before full implementation.

### 1.1 List of issues

Analysis:
- Define the compatibility rule between aircraft type and engine type.
- Define the identity used to detect duplicate certified engines in one aircraft model.
- Define whether this operation updates existing aggregate state atomically.

Design:
- Keep DDD boundaries: `AircraftModel` aggregate owns `certifiedEngineNames`.
- Perform compatibility and duplicate checks in domain/application service before save.
- Keep role enforcement at controller boundary (`BACKOFFICE_OPERATOR`).

Implement:
- test-first skeleton only (no business implementation yet).

Test:
- implemented as staged/disabled tests for Red-first commit workflow.

## 2. Requirements

**US057** As a Backoffice Operator, I want to add an engine model to an aircraft model's list of certified engines.

**Acceptance Criteria:**
- US057.1 Engine type must be compatible with the aircraft model type.
- US057.2 The same engine model cannot be added twice to the same aircraft model.

**Dependencies/References:**
- US030 (Authentication/Authorization).
- US055 (Aircraft model creation and storage).
- US056 (Engine model creation and storage).
- `docs/US/us_010/puml/DM.puml` and `docs/US/us_010/readme.md` (domain relationships and invariants).

## 3. Analysis

US057 is a cross-aggregate validation use case:
- target aggregate: `AircraftModel`;
- referenced aggregate: `EngineModel`.

Main analysis decisions:
- The operation is modeled as an update to `AircraftModel.certifiedEngineNames`.
- Compatibility is checked using `AircraftType` and `EngineType` before mutation.
- Duplicate prevention is enforced against current `certifiedEngineNames` set/list semantics.
- The controller enforces Backoffice role and delegates business rules to application/domain service.

Supporting artifacts:
- Domain model partial (this US): `analysis/DM.puml`
- Full domain model reference: `docs/US/us_010/puml/DM.puml`

## 4. Design

### 4.1. Realization

Design artifacts:
- Domain Model (US-specific): `analysis/DM.puml`
- Class Diagram: `design/puml/class-diagram.puml`
- Sequence Diagram: `design/puml/sequence-diagram.puml`

### 4.2. Acceptance Tests

**Test 1:** Verifies a compatible engine model can be added to an aircraft model certified engines list.

**Refers to Acceptance Criteria:** US057.1

```java
@Test
void addCompatibleEngineToAircraftModel() {
    when(aircraftRepo.ofIdentity("A320-200")).thenReturn(Optional.of(aircraftModel));
    when(engineRepo.findAll()).thenReturn(List.of(compatibleEngine));

    service.addCertifiedEngine("A320-200", "CFM56-5B");

    verify(aircraftRepo).save(aircraftModel);
}
```

**Test 2:** Verifies operation is rejected when engine type is not compatible with aircraft type.

**Refers to Acceptance Criteria:** US057.1

```java
@Test
void rejectIncompatibleEngineType() {
    when(aircraftRepo.ofIdentity("A320-200")).thenReturn(Optional.of(aircraftModel));
    when(engineRepo.findAll()).thenReturn(List.of(incompatibleEngine));

    assertThrows(IllegalArgumentException.class,
            () -> service.addCertifiedEngine("A320-200", "PT6A-34"));
}
```

**Test 3:** Verifies duplicate certified engine is rejected for the same aircraft model.

**Refers to Acceptance Criteria:** US057.2

```java
@Test
void rejectDuplicateCertifiedEngineInSameAircraftModel() {
    aircraftModel.addCertifiedEngine("CFM56-5B");
    when(aircraftRepo.ofIdentity("A320-200")).thenReturn(Optional.of(aircraftModel));
    when(engineRepo.findAll()).thenReturn(List.of(compatibleEngine));

    assertThrows(IllegalArgumentException.class,
            () -> service.addCertifiedEngine("A320-200", "CFM56-5B"));
}
```

**Test 4:** Verifies only Backoffice Operator can execute command.

**Refers to Acceptance Criteria:** US057.1, US057.2

```java
@Test
void addCertifiedEngineRequiresBackofficeRole() {
    doThrow(new IllegalStateException("forbidden"))
            .when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.BACKOFFICE_OPERATOR);

    assertThrows(IllegalStateException.class,
            () -> controller.addCertifiedEngine("A320-200", "CFM56-5B"));
}
```

Current staged test files:
- `eapli.base/aicontrol.core/src/test/java/eapli/aicontrol/aircraftmodelmanagement/application/AddCertifiedEngineServiceTest.java`
- `eapli.base/aicontrol.core/src/test/java/eapli/aicontrol/aircraftmodelmanagement/application/AddCertifiedEngineControllerTest.java`

Current status for commit strategy:
- both test classes are marked `@Disabled` to allow a tests-first commit before implementation;
- tests are ready to be enabled when Green phase starts.

## 5. Implementation

Current status: test-first stage in progress.

Planned implementation artifacts:
- Domain (`aircraftmodelmanagement.domain`):
  - `AircraftModel` (or extension of existing aggregate when US055 exists);
  - compatibility rule component (policy/service).
- Application:
  - `AddCertifiedEngineController`;
  - `AddCertifiedEngineService`.
- Repositories:
  - `AircraftModelRepository`;
  - reuse `EngineModelRepository`.
- Console integration:
  - `AddCertifiedEngineUI`;
  - menu entry under aircraft model management.

Existing (temporary) skeletons to support compilation:
- `AddCertifiedEngineController`
- `AddCertifiedEngineService`
- `AircraftModel`, `AircraftType`, `EngineCompatibilityPolicy`
- `AircraftModelRepository`

## 6. Integration/Demonstration

Planned demonstration flow:
1. Login as Backoffice Operator.
2. Select aircraft model and engine model.
3. Execute add-certified-engine command.
4. Confirm success for compatible, non-duplicate case.
5. Confirm rejection for incompatible or duplicate case.

## 7. Observations

- US057 implementation depends on existence of US055 aggregate/repository structure in `aicontrol.*`.
- Compatibility matrix should be validated with Product Owner if additional constraints are required beyond `AircraftType` vs `EngineType`.