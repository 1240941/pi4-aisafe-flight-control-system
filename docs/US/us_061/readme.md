# US 061

## 1. Context

US061 introduces collaborator registration for customer organizations in Sprint 2. In this context, a customer can be an Air Transport Company or an Air Control Area entity, and each collaborator must be created as an independent system user with valid identity and access data.

This use case extends the user-management and customer-management flows already introduced in previous user stories, enabling customer-side operations while maintaining centralized backoffice control.

### 1.1 List of issues

Analysis:
- Clarify customer scope for collaborator registration (Air Transport Company or Air Control Area).
- Define collaborator identity and lifecycle relationship with system users.
- Define mandatory collaborator data and uniqueness constraints.

Design:
- Model collaborator as customer-bound role data linked to a distinct `SystemUser`.
- Enforce customer reference integrity and role consistency at application/domain level.
- Keep customer linkage by identity/reference, not cross-aggregate composition.

Implement:
- Provide a Backoffice Operator use case to register a collaborator for a selected customer.
- Validate customer existence and prevent invalid/duplicate collaborator creation.
- Keep bootstrap compatibility for initial collaborator setup.

Test:
- Validate successful collaborator creation for each customer type.
- Validate rejection when customer does not exist.
- Validate rejection for duplicate/invalid collaborator identity data.
- Validate authorization guard for Backoffice Operator.

## 2. Requirements

**US061** As a Backoffice Operator, I want to register a customer’s collaborator.

A customer may be an Air Transport Company or an Air Control Area. The collaborator is also a system user, and each collaborator must be represented as a distinct user account. There is no requirement to validate whether collaborator email domain matches the customer domain.

This use case must also be achievable by a bootstrap process.

**Acceptance Criteria:**

- US061.1 Only authorized Backoffice Operators can register customer collaborators.
- US061.2 A collaborator must be associated with exactly one valid customer (Air Transport Company or Air Control Area).
- US061.3 Each collaborator must correspond to a distinct system user identity.
- US061.4 The system must reject collaborator registration if the target customer does not exist.
- US061.5 Registration must be executable through bootstrap data loading.

**Dependencies/References:**

- `Project_Requirements_V2a.pdf` (US061, section 4.1 Product Backlog).
- `US030` (Authentication and authorization).
- `US031` (Register users), since collaborator is a system user.
- `US060` (Register air transport company) and `US050` (Register air control area), as customer prerequisites.
- `US062` (List customer collaborators), which consumes this data.

## 3. Analysis

US061 is a cross-context user onboarding use case: it combines customer ownership constraints with framework-based user identity management. The core analysis decision is to keep collaborator identity in the auth/user subsystem while treating customer binding as business context metadata.

Key analysis decisions:
- **Identity separation:** collaborator data should not duplicate authentication identity; each collaborator references one distinct user identity.
- **Customer polymorphism:** registration must support at least two customer types (air transport company and air control area) through a clear discriminator or equivalent model.
- **Consistency boundary:** collaborator creation should fail fast if customer is unknown, preventing orphan collaborator records.
- **Authorization boundary:** only Backoffice Operator can execute this flow.
- **Future-proofing:** design should support US062/US063/US064 without changing collaborator identity semantics.

![Domain Model](./svg/domain-model.svg)

Supporting artifacts to be produced in the next steps:
- Domain model partial for US061 (`docs/US/us_061/puml/DM.puml`).
- Domain model source file: [DM.puml](./puml/DM.puml)
- Realization diagrams (`class-diagram.puml`, `sequence-diagram.puml`).
- Acceptance tests mapped to US061 criteria.

## 4. Design

The design separates the use case realization from domain concerns:
- controller/use-case orchestration and authorization checks;
- service-level validation (customer existence + uniqueness);
- persistence of collaborator business data;
- creation of distinct framework user identity for each collaborator.

### 4.1 Realization

![Class Diagram](./svg/class-diagram.svg)
![Sequence Diagram](./svg/sequence-diagram.svg)

Direct SVG links:
- [Class diagram SVG](./svg/class-diagram.svg)
- [Sequence diagram SVG](./svg/sequence-diagram.svg)

PlantUML sources:
- [Domain model partial](./puml/DM.puml)
- [Class diagram source](./design/class-diagram.puml)
- [Sequence diagram source](./design/sequence-diagram.puml)

### 4.2 Acceptance Tests

**Test 1:** Verify that a Backoffice Operator can register a collaborator for an existing Air Transport Company.  
**Refers to Acceptance Criteria:** US061.1, US061.2, US061.3

```java
@Test
void registerCollaboratorForAirTransportCompany() {
    when(customerValidationService.exists(CustomerType.AIR_TRANSPORT_COMPANY, "TAP")).thenReturn(true);
    when(collaboratorRepository.existsByEmailAndCustomer(
            "atcc@tap.pt", CustomerType.AIR_TRANSPORT_COMPANY, "TAP")).thenReturn(false);
    when(collaboratorRepository.save(any(CustomerCollaborator.class)))
            .thenAnswer(inv -> inv.getArgument(0));

    final CustomerCollaborator result = controller.registerCustomerCollaborator(
            CustomerType.AIR_TRANSPORT_COMPANY, "TAP", "atcc@tap.pt", "Ana Costa",
            "+351912345678", "Operations");

    assertNotNull(result);
    verify(userManagementService).registerUser("atcc@tap.pt", "Ana Costa", "+351912345678");
}
```

**Test 2:** Verify that a Backoffice Operator can register a collaborator for an existing Air Control Area.  
**Refers to Acceptance Criteria:** US061.1, US061.2, US061.3

```java
@Test
void registerCollaboratorForAirControlArea() {
    when(customerValidationService.exists(CustomerType.AIR_CONTROL_AREA, "PT_NORTH")).thenReturn(true);
    when(collaboratorRepository.existsByEmailAndCustomer(
            "fco@north.pt", CustomerType.AIR_CONTROL_AREA, "PT_NORTH")).thenReturn(false);
    when(collaboratorRepository.save(any(CustomerCollaborator.class)))
            .thenAnswer(inv -> inv.getArgument(0));

    final CustomerCollaborator result = controller.registerCustomerCollaborator(
            CustomerType.AIR_CONTROL_AREA, "PT_NORTH", "fco@north.pt", "Bruno Silva",
            "+351934567890", "Flight Coordination");

    assertNotNull(result);
}
```

**Test 3:** Verify registration is rejected when the target customer does not exist.  
**Refers to Acceptance Criteria:** US061.4

```java
@Test
void rejectRegistrationWhenCustomerDoesNotExist() {
    when(customerValidationService.exists(CustomerType.AIR_TRANSPORT_COMPANY, "UNKNOWN")).thenReturn(false);

    assertThrows(IllegalArgumentException.class, () -> controller.registerCustomerCollaborator(
            CustomerType.AIR_TRANSPORT_COMPANY, "UNKNOWN", "x@x.pt", "Name",
            "+351900000000", "Ops"));

    verify(collaboratorRepository, never()).save(any());
}
```

**Test 4:** Verify registration is rejected for duplicate collaborator identity in the same customer scope.  
**Refers to Acceptance Criteria:** US061.3

```java
@Test
void rejectDuplicateCollaboratorForCustomer() {
    when(customerValidationService.exists(CustomerType.AIR_TRANSPORT_COMPANY, "TAP")).thenReturn(true);
    when(collaboratorRepository.existsByEmailAndCustomer(
            "atcc@tap.pt", CustomerType.AIR_TRANSPORT_COMPANY, "TAP")).thenReturn(true);

    assertThrows(IllegalArgumentException.class, () -> controller.registerCustomerCollaborator(
            CustomerType.AIR_TRANSPORT_COMPANY, "TAP", "atcc@tap.pt", "Ana Costa",
            "+351912345678", "Operations"));

    verify(userManagementService, never()).registerUser(anyString(), anyString(), anyString());
}
```

**Test 5:** Verify only Backoffice Operator can execute collaborator registration.  
**Refers to Acceptance Criteria:** US061.1

```java
@Test
void registerCustomerCollaboratorRequiresBackofficeRole() {
    doThrow(new IllegalStateException("forbidden"))
            .when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.BACKOFFICE_OPERATOR);

    assertThrows(IllegalStateException.class, () -> controller.registerCustomerCollaborator(
            CustomerType.AIR_TRANSPORT_COMPANY, "TAP", "atcc@tap.pt", "Ana Costa",
            "+351912345678", "Operations"));
}
```

**Test 6:** Verify bootstrap registration path for initial customer collaborators.  
**Refers to Acceptance Criteria:** US061.5

```java
@Test
void bootstrapRegistersCustomerCollaborators() {
    when(customerValidationService.exists(any(), anyString())).thenReturn(true);
    when(collaboratorRepository.existsByEmailAndCustomer(anyString(), any(), anyString())).thenReturn(false);
    when(collaboratorRepository.save(any(CustomerCollaborator.class))).thenAnswer(inv -> inv.getArgument(0));

    final boolean result = bootstrapper.execute();

    assertTrue(result);
    verify(collaboratorRepository, atLeastOnce()).save(any(CustomerCollaborator.class));
}
```