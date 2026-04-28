# US 033 - List Users

## 1. Context

This User Story is in test-first progress.
The team prepared and executed both unit and integration tests for listing users, while full UI/status presentation completion is still pending.

Goal for this document in the current state:

- register requirement understanding;
- register design decisions in advance;
- register implemented tests and pending implementation work.

### 1.1 List of issues

Analysis:

- clarify if listing should include every system user or only backoffice users;
- clarify expected fields in listing output (username, name, role, status).

Design:

- keep DDD/layered organization (`core`, `persistence.impl`, `app.backoffice.console`);
- use application controller as use case facade;
- expose a UI-friendly DTO/read model for listing.

Implement:

- in progress (controller-level and persistence integration tests available).

Test:

- in progress (unit tests in `aicontrol.core` and integration test in `aicontrol.persistence.impl`).

## 2. Requirements

**US033** As an Administrator, I want to be able to list the users of the backoffice, including their status.

**Acceptance Criteria:**

- US033.1 The system displays all registered backoffice users.
- US033.2 Each listed user includes its current status (`Enabled` / `Disabled`).

**Dependencies/References:**

- US030 Authentication and authorization;
- US031 Register users;
- US032 Disable/enable users;
- Project Requirements

## 3. Analysis

The team decided to implement this requirement using the project architecture baseline in `aicontrol.*`, not by extending `exemplo.*` code.

Main analysis conclusions:

- authorization must be validated in application layer (Administrator role);
- presentation should not depend directly on domain/auth framework internals;
- status mapping should be centralized in use case flow.

US033-focused domain model artifact:

- [`analysis/DM.puml`](analysis/DM.puml)

## 4. Design

Planned design for this US:

- `app.backoffice.console` triggers an action/UI for listing users;
- `core.application` orchestrates use case and authorization;
- `core.repositories` defines listing port;
- `persistence.impl` provides concrete repository implementation.

### 4.1. Realization

Design artifacts:

- Domain Model (US-specific): [`analysis/DM.puml`](analysis/DM.puml)
- Class Diagram: [`design/puml/class-diagram.puml`](design/puml/class-diagram.puml)
- Sequence Diagram: [`design/puml/sequence-diagram.puml`](design/puml/sequence-diagram.puml)

Rendered artifacts (SVG):

![US033 Domain Model](analysis/DM.svg "US033 Domain Model")

![US033 Class Diagram](design/puml/Class%20Diagram%20US033.svg "US033 Class Diagram")

![US033 Sequence Diagram](design/puml/sequence-diagram.svg "US033 Sequence Diagram")

### 4.2. Acceptance Tests

**Test 1:** Verifies administrator can execute list users and retrieve registered users.

**Refers to Acceptance Criteria:** US033.1

```java
@Test
void adminCanListUsersIncludingEnabledAndDisabled() throws Exception {
    doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.ADMIN);
    when(userSvc.allUsers()).thenReturn(List.of(enabledUser, disabledUser));

    final Iterable<SystemUser> result = controller.allUsers();

    assertEquals(2, ((List<SystemUser>) result).size());
    verify(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.ADMIN);
    verify(userSvc).allUsers();
}
```

**Test 2:** Verifies non-administrator execution is rejected.

**Refers to Acceptance Criteria:** US033.1

```java
@Test
void nonAdminCannotListUsers() throws Exception {
    doThrow(new IllegalStateException("forbidden"))
            .when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.ADMIN);

    assertThrows(IllegalStateException.class, controller::allUsers);
}
```

**Test 3:** Verifies the listed output includes user status (`Enabled` / `Disabled`) in presentation.

**Refers to Acceptance Criteria:** US033.2

```java
@Test
void listUsersOutputIncludesEnabledAndDisabledStatus() {
    // pending UI-level implementation and assertions on rendered output
}
```

Current test implementation status:

- Unit/acceptance-oriented test class in `aicontrol.core`:
  - `eapli.base/aicontrol.core/src/test/java/eapli/aicontrol/usermanagement/application/ListUsersControllerAcceptanceTest.java`
- Integration test class with real JPA/H2 repository in `aicontrol.persistence.impl`:
  - `eapli.base/aicontrol.persistence.impl/src/test/java/eapli/aicontrol/usermanagement/application/ListUsersControllerIntegrationTest.java`
- Persistence test configuration:
  - `eapli.base/aicontrol.persistence.impl/src/test/resources/application.properties`
- Unit/acceptance tests are currently marked as disabled until final US033 behavior is completed.
- Integration test is active and validates repository-backed listing from persisted users.

## 5. Implementation

Current status: partially implemented.

Implemented artifacts:

- `ListUsersControllerAcceptanceTest` (test-first acceptance scenarios, currently disabled);
- `ListUsersControllerIntegrationTest` (active integration test over JPA/H2);
- test runtime properties for persistence module.

Implementation notes:

- Integration test uses configured repository factory and persistence unit (`eapli.aicontrol`);
- test database target is H2 file-based URL from persistence configuration: `jdbc:h2:~\eapliaicontrol`;
- schema generation for test execution is enabled through test `application.properties` with `jakarta.persistence.schema-generation.database.action=update`.

## 6. Integration/Demonstration

Current status: partially available (integration test executed).

Planned demonstration:

- authenticate as Administrator;
- execute "List Users" in backoffice app;
- validate listed users and status values.
- run `mvn -B -pl aicontrol.persistence.impl -am test` to validate persistence-backed list users flow.

## 7. Observations

- Unit and integration tests were intentionally kept in different modules to respect layered architecture boundaries (`core` vs `persistence.impl`).
- The remaining gap for US033 is final status representation in presentation output (`Enabled` / `Disabled`) and enabling the currently disabled acceptance tests.