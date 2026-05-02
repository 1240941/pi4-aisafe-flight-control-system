# US 061

## 1. Context

US061 introduces collaborator registration for customer organizations in Sprint 2.
A customer can be either an Air Transport Company or an Air Control Area, and each collaborator must be represented as a distinct system user account.

This use case extends previous user and customer stories by connecting customer ownership constraints with framework-based user registration.

### 1.1 List of issues

Analysis:
- Clarify which customer types are valid in this flow.
- Define collaborator identity and uniqueness constraints.
- Ensure customer existence is validated before persistence.

Design:
- Keep collaborator data in `aicontrol.core` and use framework user registration through `UserManagementService`.
- Represent customer binding by `CustomerType` + `CustomerRef`.
- Use repository provider pattern to decouple `core` from persistence implementation.

Implement:
- Add controller/service/domain/repository contracts for US061.
- Add H2 repository implementation in `aicontrol.persistence.impl`.
- Keep bootstrap compatibility by exposing callable service/controller operations.

Test:
- Validate happy paths for both customer types.
- Validate duplicate and invalid input failures.
- Validate authorization and provider behavior.
- Validate H2 persistence behavior and provider integration.

## 2. Requirements

**US061** As a Backoffice Operator, I want to register a customer’s collaborator.

Additional clarifications:
- A customer may be an Air Transport Company or an Air Control Area.
- A collaborator must also be a system user.
- No requirement states email domain must match customer domain.
- The registration flow must be executable from bootstrap data.

**Acceptance Criteria:**
- US061.1 Only authorized Backoffice Operators can register customer collaborators.
- US061.2 A collaborator must be associated with one valid customer.
- US061.3 Each collaborator must correspond to a distinct system user identity.
- US061.4 Registration is rejected if the target customer does not exist.
- US061.5 Registration is executable via bootstrap.

## 3. Analysis

US061 crosses two concerns:
- domain/business collaborator registration and customer ownership;
- technical/auth identity creation in the framework user subsystem.

Main analysis decisions:
- Use fail-fast validation (`ensureCustomerExists`) before any write.
- Keep collaborator customer association explicit by `CustomerType` + `CustomerRef`.
- Keep identity creation centralized via `UserManagementService.registerNewUser`.
- Enforce role mapping by customer type:
  - `AIR_TRANSPORT_COMPANY -> AIR_TRANSPORT_COMPANY_COLLABORATOR`
  - `AIR_CONTROL_AREA -> FLIGHT_CONTROL_OPERATOR`

![Domain Model](./svg/domain-model.svg)

Sources:
- [Domain model partial](./puml/DM.puml)
- [Class diagram source](./design/class-diagram.puml)
- [Sequence diagram source](./design/sequence-diagram.puml)

## 4. Design

The use case is realized with clear layering:
- `RegisterCustomerCollaboratorController`: auth check + use case entry point.
- `RegisterCustomerCollaboratorService`: business logic, customer validation, duplicate check, framework user creation.
- `CustomerCollaboratorRepository`: domain persistence contract.
- `CustomerCollaboratorRepositoryProvider`: runtime loading of implementation.
- `H2CustomerCollaboratorRepository`: concrete JDBC/H2 persistence.

### 4.1 Realization

![Class Diagram](./svg/class-diagram.svg)
![Sequence Diagram](./svg/sequence-diagram.svg)

Direct SVG links:
- [Class diagram SVG](./svg/class-diagram.svg)
- [Sequence diagram SVG](./svg/sequence-diagram.svg)

### 4.2 Acceptance Tests

**Test 1:** Register collaborator for existing Air Transport Company (US061.1, US061.2, US061.3)

```java
@Test
void registerSavesCollaboratorForAirTransportCompany() {
    when(repository.existsByEmailAndCustomer("atcc@tap.pt", CustomerType.AIR_TRANSPORT_COMPANY, "TAP"))
            .thenReturn(false);
    when(repository.save(any(CustomerCollaborator.class))).thenReturn(expected);

    CustomerCollaborator result = service.registerCustomerCollaborator(
            CustomerType.AIR_TRANSPORT_COMPANY, "TAP", "atcc@tap.pt",
            "Ana Costa", "+351912345678", "Operations");

    assertSame(expected, result);
    verify(customerValidationService).ensureCustomerExists(CustomerType.AIR_TRANSPORT_COMPANY, "TAP");
}
```

**Test 2:** Register collaborator for existing Air Control Area (US061.1, US061.2, US061.3)

```java
@Test
void registerSavesCollaboratorForAirControlArea() {
    when(repository.existsByEmailAndCustomer("fco@north.pt", CustomerType.AIR_CONTROL_AREA, "PT_NORTH"))
            .thenReturn(false);
    when(repository.save(any(CustomerCollaborator.class))).thenAnswer(inv -> inv.getArgument(0));

    service.registerCustomerCollaborator(
            CustomerType.AIR_CONTROL_AREA, "PT_NORTH", "fco@north.pt",
            "Bruno Silva", "+351934567890", "Coordination");
}
```

**Test 3:** Reject registration when customer does not exist (US061.4)

```java
@Test
void registerRejectsWhenCustomerValidationFails() {
    doThrow(new IllegalArgumentException("customer not found"))
            .when(customerValidationService).ensureCustomerExists(CustomerType.AIR_TRANSPORT_COMPANY, "UNKNOWN");

    assertThrows(IllegalArgumentException.class, () -> service.registerCustomerCollaborator(
            CustomerType.AIR_TRANSPORT_COMPANY, "UNKNOWN", "x@x.pt",
            "Ana Costa", "+351900000000", "Ops"));
}
```

**Test 4:** Reject duplicate collaborator for same customer scope (US061.3)

```java
@Test
void registerRejectsDuplicateCollaborator() {
    when(repository.existsByEmailAndCustomer("atcc@tap.pt", CustomerType.AIR_TRANSPORT_COMPANY, "TAP"))
            .thenReturn(true);

    assertThrows(IllegalArgumentException.class, () -> service.registerCustomerCollaborator(
            CustomerType.AIR_TRANSPORT_COMPANY, "TAP", "atcc@tap.pt",
            "Ana Costa", "+351912345678", "Operations"));
}
```

**Test 5:** Controller enforces Backoffice role (US061.1)

```java
@Test
void registerCollaboratorRequiresBackofficeAuthorization() {
    doThrow(new IllegalStateException("forbidden"))
            .when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.BACKOFFICE_OPERATOR);

    assertThrows(IllegalStateException.class, () -> controller.registerCustomerCollaborator(
            CustomerType.AIR_TRANSPORT_COMPANY, "TAP", "atcc@tap.pt",
            "Ana Costa", "+351912345678", "Operations"));
}
```

## 5. Implementation

Implemented files:

Core domain/application:
- `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/collaboratormanagement/domain/CustomerType.java`
- `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/collaboratormanagement/domain/UserEmail.java`
- `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/collaboratormanagement/domain/PhoneNumber.java`
- `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/collaboratormanagement/domain/Position.java`
- `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/collaboratormanagement/domain/CustomerRef.java`
- `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/collaboratormanagement/domain/CustomerCollaboratorId.java`
- `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/collaboratormanagement/domain/CustomerCollaborator.java`
- `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/collaboratormanagement/repositories/CustomerCollaboratorRepository.java`
- `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/collaboratormanagement/application/CustomerValidationService.java`
- `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/collaboratormanagement/application/CustomerCollaboratorRepositoryProvider.java`
- `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/collaboratormanagement/application/RegisterCustomerCollaboratorService.java`
- `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/collaboratormanagement/application/RegisterCustomerCollaboratorController.java`

Persistence implementation:
- `eapli.base/aicontrol.persistence.impl/src/main/java/eapli/aicontrol/persistence/impl/h2/H2CustomerCollaboratorRepository.java`

Tests:
- `eapli.base/aicontrol.core/src/test/java/eapli/aicontrol/collaboratormanagement/domain/CustomerCollaboratorDomainTest.java`
- `eapli.base/aicontrol.core/src/test/java/eapli/aicontrol/collaboratormanagement/application/RegisterCustomerCollaboratorServiceTest.java`
- `eapli.base/aicontrol.core/src/test/java/eapli/aicontrol/collaboratormanagement/application/RegisterCustomerCollaboratorControllerTest.java`
- `eapli.base/aicontrol.core/src/test/java/eapli/aicontrol/collaboratormanagement/application/CustomerCollaboratorRepositoryProviderTest.java`
- `eapli.base/aicontrol.persistence.impl/src/test/java/eapli/aicontrol/persistence/impl/h2/H2CustomerCollaboratorRepositoryTest.java`
- `eapli.base/aicontrol.persistence.impl/src/test/java/eapli/aicontrol/persistence/impl/h2/RepositoryProviderIntegrationTest.java`

## 6. Integration / Demonstration

Run from `eapli.base`:

```bash
mvn -B -pl aicontrol.app.backoffice.console -am verify
```

This runs compilation, tests and JaCoCo checks for all required modules.

## 7. Observations

- `CustomerRef` is a modeling identifier/value object for customer identity in this use case, not an enum from requirements text.
- Provider success-path checks are kept in `aicontrol.persistence.impl` integration tests to preserve `aicontrol.core` architectural independence.
