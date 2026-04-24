# US030 - Authentication and Authorization

## 1. Context

US030 defines a transversal foundation for the remaining user stories: user authentication and role-based authorization.

In the current project state, the team created an architectural baseline in `aicontrol.*` and implemented the minimum components to:

- configure `AuthzRegistry` with project password policy and encoder;
- authenticate users in backoffice flows;
- protect use cases by role at the application layer.

### 1.1 List of issues

Analysis:

- guarantee password rules at domain level;
- enforce authorization in controllers (not only at menu/UI level).

Design:

- use EAPLI framework services (`AuthzRegistry`, `AuthorizationService`, `UserManagementService`);
- keep password policy validation in `domain` and access control in `application`.

Implement:

- password policy (`AiControlPasswordPolicy`);
- user builder helper (`UserBuilderHelper`);
- protected application controller with role check via `ensureAuthenticatedUserHasAnyOf(...)`.

Test:

- unit tests in domain and application were added for the components currently implemented.

## 2. Requirements

**US030** As a Project Manager, I want the system to support and apply authentication and authorization for all users and functionalities.

**Acceptance Criteria (team interpretation):**

- US030.1 The system must authenticate users with valid credentials.
- US030.2 The system must deny access when authentication fails.
- US030.3 The system must enforce role-based authorization in use cases.

**Dependencies/References:**

- NFR09 Authentication and Authorization;
- NFR03 Unit testing and coverage target (90% in domain/application);
- US010 Domain invariants (User identity section and validation policy).

## 3. Analysis

The team analyzed US030 as a foundation requirement:

- authentication is handled using EAPLI framework capabilities (to avoid re-implementing session/auth mechanisms);
- authorization must be enforced in the `application` layer, independent of UI;
- password policies should be tested as domain invariants.

It was identified that part of the `User` invariants in US010 (e.g., clearance/assessment date rules) depends on future evolution of the user aggregate in `aicontrol`.

US030-focused domain model artifact:

- [`analysis/DM.puml`](analysis/DM.puml)

## 4. Design

Adopted solution:

- `AiControlPasswordPolicy` in domain for minimum password rules;
- `UserBuilderHelper` to centralize creation of `SystemUserBuilder` with project policy/encoder;
- application-layer authorization guard with explicit role checks (`ADMIN`, `BACKOFFICE_OPERATOR`);
- auth configuration during app startup via `AuthzRegistry.configure(...)`.

### 4.1. Realization

Main implemented components:

- `aicontrol.core/.../AiControlPasswordPolicy`
- `aicontrol.core/.../UserBuilderHelper`
- `aicontrol.core/.../application controller(s) with authorization checks`
- `aicontrol.app.backoffice.console/.../AiControlBackoffice` (configures `AuthzRegistry`)

Design artifacts:

- Class Diagram: [`design/puml/class-diagram.puml`](design/puml/class-diagram.puml)
- Sequence Diagram: [`design/puml/sequence-diagram.puml`](design/puml/sequence-diagram.puml)
- Domain Model (US-specific): [`analysis/DM.puml`](analysis/DM.puml)

Rendered artifacts (SVG):

![US030 Domain Model](analysis/DM.svg "US030 Domain Model")

![US030 Class Diagram](design/puml/Class%20Diagram%20US030.svg "US030 Class Diagram")

![US030 Sequence Diagram](design/puml/sequence-diagram.svg "US030 Sequence Diagram")

### 4.2. Acceptance Tests

**Test 1:** *Verifies that a password is rejected when it is null or empty.*

**Refers to Acceptance Criteria:** US030.1, US030.2

```java
@Test
void rejectsNullOrEmptyPassword() {
    assertFalse(policy.isSatisfiedBy(null));
    assertFalse(policy.isSatisfiedBy(""));
}
```

**Test 2:** *Verifies that a password is rejected when it does not meet minimum complexity (length, digit, uppercase).*

**Refers to Acceptance Criteria:** US030.1, US030.2

```java
@Test
void rejectsPasswordWithoutDigit() {
    assertFalse(policy.isSatisfiedBy("Abcdef"));
}
```

**Test 3:** *Verifies that a valid password format is accepted.*

**Refers to Acceptance Criteria:** US030.1

```java
@Test
void acceptsPasswordWithUppercaseDigitAndLength() {
    assertTrue(policy.isSatisfiedBy("Abcde1"));
}
```

**Test 4:** *Verifies that the user builder helper returns a configured `SystemUserBuilder`.*

**Refers to Acceptance Criteria:** US030.1

```java
@Test
void builderReturnsConfiguredSystemUserBuilder() {
    final SystemUserBuilder builder = UserBuilderHelper.builder();
    assertNotNull(builder);
}
```

**Test 5:** *Verifies that application authorization is enforced in the use case controller.*

**Refers to Acceptance Criteria:** US030.3

```java
@Test
void protectedOperationEnforcesRoleCheck() throws Exception {
    verify(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.ADMIN, AiControlRoles.BACKOFFICE_OPERATOR);
    verify(protectedService).execute();
}
```

## 5. Implementation

Current state:

- baseline authentication/authorization implementation is completed for the components above;
- unit test suite created in `aicontrol.core/src/test/java/...`.

Validation command executed:

- `mvn -pl aicontrol.core -am verify`

Observed result in JaCoCo report for `aicontrol.core` (current module state):

- line coverage in analyzed bundle: 100% (existing classes in `domain` + `application`).

## 6. Integration/Demonstration

Minimum demonstration flow:

1. start the backoffice application (`AiControlBackoffice`);
2. authenticate with a valid user;
3. execute a protected functionality and confirm authorization is enforced.

Continuous technical validation:

- local/CI pipeline with `mvn -B verify` to ensure each commit remains compilable and tested.

## 7. Observations

- This document reflects the current real state of US030 in the `aicontrol` module.
- Some `User` invariants described in US010 (e.g., full security clearance logic) still require further aggregate evolution and dedicated integration tests (persist/reconstruct) for complete functional coverage.