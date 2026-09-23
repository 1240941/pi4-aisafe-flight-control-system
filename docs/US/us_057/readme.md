# US 057 - Add Engine to Aircraft Model

## 1. Context

US057 extends the aircraft model lifecycle by allowing a Backoffice Operator to add an engine model to an aircraft model's list of certified engines.
This use case depends directly on prior catalog use cases: aircraft models (US055) and engine models (US056).

Current project state:
- engine model management exists in `aicontrol.core` (`enginemodelmanagement`);
- aircraft model management for this use case is now implemented in `aicontrol.core` (`aircraftmodelmanagement`).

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
- Persist `AircraftModel` with identity and value objects aligned with the project's JPA style.
- Keep repository contract centered on aggregate identity (`ofIdentity(modelName)`).

Test:
- cover application, domain invariants, authorization guard, and value object behavior.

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
- Duplicate prevention is enforced by set semantics over `CertifiedEngineName` value objects.
- The controller enforces Backoffice role and delegates business rules to application/domain service.
- The aggregate identity is represented by `AircraftModelId` (`@Embeddable`) and mapped via `@EmbeddedId`.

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

**Test 5:** Verifies operation is rejected when the aircraft model does not exist.

**Test 6:** Verifies operation is rejected when the engine model does not exist.

**Test 7:** Verifies value object invariants and normalization for:
- `AircraftModelId`
- `CertifiedEngineName`

Current test files:
- `eapli.base/aicontrol.core/src/test/java/eapli/aicontrol/aircraftmodelmanagement/application/AddCertifiedEngineServiceTest.java`
- `eapli.base/aicontrol.core/src/test/java/eapli/aicontrol/aircraftmodelmanagement/application/AddCertifiedEngineControllerTest.java`
- `eapli.base/aicontrol.core/src/test/java/eapli/aicontrol/aircraftmodelmanagement/domain/AircraftModelTest.java`
- `eapli.base/aicontrol.core/src/test/java/eapli/aicontrol/aircraftmodelmanagement/domain/EngineCompatibilityPolicyTest.java`
- `eapli.base/aicontrol.core/src/test/java/eapli/aicontrol/aircraftmodelmanagement/domain/AircraftModelIdTest.java`
- `eapli.base/aicontrol.core/src/test/java/eapli/aicontrol/aircraftmodelmanagement/domain/CertifiedEngineNameTest.java`

## 5. Implementation

Implemented artifacts:
- Domain (`aircraftmodelmanagement.domain`):
  - `AircraftModel` as `@Entity` with:
    - `@EmbeddedId AircraftModelId`
    - `@ElementCollection Set<CertifiedEngineName>`
  - `AircraftModelId` (`@Embeddable`) for aggregate identity.
  - `CertifiedEngineName` (`@Embeddable`) for certified engine entries.
  - `AircraftType` enum.
  - `EngineCompatibilityPolicy`.
- Application:
  - `AddCertifiedEngineController`;
  - `AddCertifiedEngineService`.
- Repositories:
  - `AircraftModelRepository`;
  - reuse `EngineModelRepository`.

## 6. Integration/Demonstration

Demonstration flow:
1. Login as Backoffice Operator.
2. Select aircraft model and engine model.
3. Execute add-certified-engine command.
4. Confirm success for compatible, non-duplicate case.
5. Confirm rejection for incompatible or duplicate case.

## 7. Observations

- US057 implementation depends on existence of US055 aggregate/repository structure in `aicontrol.*`.
- Current compatibility policy in code:
  - `PASSENGER` and `MIXED` accept `TURBOFAN`/`TURBOJET`;
  - `CARGO` accepts all engine types.
- Service currently resolves engine by scanning `EngineModelRepository.findAll()` and matching by engine model name.