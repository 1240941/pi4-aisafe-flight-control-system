# US 032

## 1. Context

This requirement is part of Sprint 2 and continues user management after `US031` (register users).
The goal is to support account lifecycle control through disable/enable operations, preserving user data and audit traceability.

### 1.1 List of issues

Analysis:
- Confirm scope of users affected by disable/enable.
- Define expected behavior for repeated operations on same state.

Design:
- Use `User.status` transition (`ACTIVE <-> INACTIVE`) as the business mechanism.
- Ensure only Administrator can execute the operation.

Implement:
- Add application service operation to change user status.
- Persist state transitions through repository.

Test:
- Validate successful disable and enable flows.
- Validate authorization and not-found scenarios.


## 2. Requirements

**US032** As Administrator, I want to be able to disable/enable users of the backoffice.

**Acceptance Criteria:**

- US032.1 The system shall allow only authorized administrators to disable/enable users.
- US032.2 The system shall set user status to `INACTIVE` when disabling an active user.
- US032.3 The system shall set user status to `ACTIVE` when enabling an inactive user.
- US032.4 The updated status shall be visible in user listing (`US033`).
- US032.5 Repeating the same command over the same state must be handled safely (idempotent or controlled business message).

**Dependencies/References:**

- `US030` (Authentication and authorization)
- `US031` (Register users)
- `US033` (List users)
- `Project_Requirements_V2a.pdf` (`US032`, `NFR09`)

## 3. Analysis

The requirement is lifecycle-oriented, not deletion-oriented. Therefore, the preferred domain approach is to maintain user records and control operational access through status transitions.

Main design rationale:
- Preserve auditability/history of user records.
- Keep user identity stable while access control changes.
- Centralize authorization in application layer, not UI.

![Domain Model](./svg/domain-model.svg)

Supporting artifacts:
- Domain model partial (this US): `docs/US/us_032/puml/DM.puml`
- Full domain model reference: `docs/US/us_010/puml/DM.puml`
- Aggregate justification reference: `docs/US/us_011/readme.md`
- Class diagram: `docs/US/us_032/puml/class-diagram-01.puml`
- Sequence diagram: `docs/US/us_032/puml/sequence-diagram-01.puml`

## 4. Design

The design is split into:
- domain perspective (partial domain model for this US),
- realization perspective (class and sequence diagrams for disable/enable flow).

### 4.1. Realization

![Class Diagram](./svg/class-diagram.svg)
![Sequence Diagram](./svg/sequence-diagram.svg)

Direct SVG links:
- [Class diagram SVG](./svg/class-diagram.svg)
- [Sequence diagram SVG](./svg/sequence-diagram.svg)

PlantUML sources:
- [Domain model partial](./puml/DM.puml)
- [Class diagram source](./puml/class-diagram.puml)
- [Sequence diagram source](./puml/sequence-diagram.puml)

### 4.2. Acceptance Tests

**Test 1:** Verify that an administrator can disable an active backoffice user.  
**Refers to Acceptance Criteria:** US032.1, US032.2

```java
@Test
void disableActiveUserShouldSetInactiveStatus() {
    // Arrange
    final var adminSession = authenticatedAdminSession();
    final var user = activeBackofficeUser();

    // Act
    final var updated = controller.disableUser(user);

    // Assert
    assertFalse(updated.isActive());
}
```

**Test 2:** Verify that an administrator can enable an inactive backoffice user.  
**Refers to Acceptance Criteria:** US032.1, US032.3

```java
@Test
void enableInactiveUserShouldSetActiveStatus() {
    // Arrange
    final var adminSession = authenticatedAdminSession();
    final var user = inactiveBackofficeUser();

    // Act
    final var updated = controller.enableUser(user);

    // Assert
    assertTrue(updated.isActive());
}
```

**Test 3:** Verify that the updated status is visible in the users list.  
**Refers to Acceptance Criteria:** US032.4

```java
@Test
void listUsersShouldExposeUpdatedStatus() {
    // Arrange
    final var user = activeBackofficeUser();
    controller.disableUser(user);

    // Act
    final var users = listController.allUsers();

    // Assert
    assertContainsUserWithInactiveStatus(users, user.email());
}
```

**Test 4:** Verify repeated disable/enable commands are safely handled.  
**Refers to Acceptance Criteria:** US032.5

```java
@Test
void repeatedDisableShouldBeHandledSafely() {
    // Arrange
    final var user = activeBackofficeUser();
    controller.disableUser(user);

    // Act + Assert
    assertDoesNotThrow(() -> controller.disableUser(user));
}
```

## 5. Implementation

US032 was implemented in the application layer by introducing a dedicated controller for lifecycle transitions and by reusing framework services for authorization and user state updates.

Main implementation artifacts:
- `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/usermanagement/application/DisableEnableUserController.java`
  - Implements `disableUser(user)` and `enableUser(user)`.
  - Enforces authorization with `AiControlRoles.ADMIN`.
  - Delegates state changes to framework `UserManagementService` (`deactivateUser` / `activateUser`).
- `eapli.base/aicontrol.core/src/test/java/eapli/aicontrol/usermanagement/application/DisableEnableUserControllerTest.java`
  - Covers disable flow.
  - Covers enable flow.
  - Covers authorization invariant (admin-only).
  - Covers repeated disable safety behavior.
  - Covers listing consistency after status transition through interaction with `ListUsersController`.

Technical alignment:
- Authentication/authorization infrastructure is provided by US030 and framework integration.
- User listing dependency is aligned with US033 through `ListUsersController`.

## 6. Integration/Demonstration

Demonstration flow:
1. Authenticate as an administrator user (dependency on US030).
2. Execute disable operation for a target backoffice user through `DisableEnableUserController`.
3. List users and confirm the target user reflects the updated lifecycle state.
4. Execute enable operation for the same user and confirm restoration.
5. Repeat disable on already-disabled user to validate safe repeated command handling.

Execution evidence:
- Build validation: `mvn -q -DskipTests compile`
- Test validation: `mvn -q -pl aicontrol.core -am test`

## 7. Observations

- US032 is intentionally lifecycle-based (disable/enable), not deletion-based, to preserve user identity and history.
- Test implementation is currently focused on controller invariants and framework-service integration points.
- The README test snippets are illustrative; the executable test suite is located in `aicontrol.core` test sources.