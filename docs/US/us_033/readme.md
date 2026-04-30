# US 033 - List Users

## 1. Context

US033 is implemented in `aicontrol.*` and allows an Administrator to list users with their current status.
The implementation now uses a read model (`BackofficeUserView`) so the UI does not depend directly on framework domain objects (`SystemUser`).

### 1.1 List of issues

Analysis:

- clarify if listing should include every system user or only backoffice users;
- clarify expected fields in listing output (username, name, role, status).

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

Implemented design:

- `app.backoffice.console` triggers the listing UI;
- `core.application` validates authorization and maps users to a read model;
- listing data comes from `UserManagementService` and is presented through `BackofficeUserView`.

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

**Test 3:** Verifies listing read model maps status as `Enabled` / `Disabled`.

**Refers to Acceptance Criteria:** US033.2

```java
@Test
void allUsersViewMapsSystemUsersIntoBackofficeUserView() {
    when(enabled.isActive()).thenReturn(true);
    when(disabled.isActive()).thenReturn(false);

    final List<BackofficeUserView> views = (List<BackofficeUserView>) controller.allUsersView();

    assertEquals("Enabled", views.getFirst().status());
    assertEquals("Disabled", views.get(1).status());
}
```

Current test implementation status:

- Unit/acceptance-oriented test class in `aicontrol.core`:
  - `eapli.base/aicontrol.core/src/test/java/eapli/aicontrol/usermanagement/application/ListUsersControllerAcceptanceTest.java`
- Unit test class for controller mapping and authorization:
  - `eapli.base/aicontrol.core/src/test/java/eapli/aicontrol/usermanagement/application/ListUsersControllerTest.java`
- Integration test class with real JPA/H2 repository in `aicontrol.persistence.impl`:
  - `eapli.base/aicontrol.persistence.impl/src/test/java/eapli/aicontrol/usermanagement/application/ListUsersControllerIntegrationTest.java`
- Persistence test configuration:
  - `eapli.base/aicontrol.persistence.impl/src/test/resources/application.properties`
- Unit/acceptance tests are enabled and passing.
- Integration test is active and validates repository-backed listing from persisted users.

## 5. Implementation

Current status: implemented.

Implemented artifacts:

- `BackofficeUserView` (application read model for list output);
- `ListUsersControllerAcceptanceTest` (acceptance scenarios for admin authorization and listing behavior);
- `ListUsersControllerTest` (authorization + mapping from `SystemUser` to `BackofficeUserView`);
- `ListUsersControllerIntegrationTest` (active integration test over JPA/H2);
- test runtime properties for persistence module.

Implementation notes:

- Integration test uses configured repository factory and persistence unit (`eapli.aicontrol`);
- test database target is H2 file-based URL from persistence configuration: `jdbc:h2:~\eapliaicontrol`;
- schema generation for test execution is enabled through test `application.properties` with `jakarta.persistence.schema-generation.database.action=update`.
- list operation authorization is Administrator-only in `ListUsersController`;
- `ListUsersController.allUsersView()` maps `SystemUser` to `BackofficeUserView`;
- list presentation prints `BackofficeUserView` and includes status (`Enabled` / `Disabled`).

## 6. Integration/Demonstration

Current status: available in tests and console UI.

Planned demonstration:

- authenticate as Administrator;
- execute "List Users" in backoffice app;
- validate listed users and status values.
- run `mvn -B -pl aicontrol.persistence.impl -am test` to validate persistence-backed list users flow.
- run `mvn -B -pl aicontrol.app.backoffice.console -am test` to validate complete US033 flow (core + persistence + console integration).

## 7. Observations

- Unit and integration tests were intentionally kept in different modules to respect layered architecture boundaries (`core` vs `persistence.impl`).
- US033 implementation and test suite are aligned with TDD cycle (acceptance/unit first, then integration verification).
- US033 uses the framework `SystemUser` aggregate. The identity/contact/name value objects (`Username`, `EmailAddress`, `Name`, `RoleSet`) are provided by the EAPLI authz framework and mapped there as embeddables.
- In this US, the application layer introduces `BackofficeUserView` as a read model to avoid exposing framework domain internals directly to console presentation.