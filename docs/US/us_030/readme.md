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

The US030 **domain model artifact** is aligned with the current conceptual model used across `aicontrol` user stories (see also US033):

- persisted user identity is represented by the framework aggregate **`SystemUser`**;
- identity and profile fields are modeled as **value objects** mapped with JPA **`@Embeddable`** (e.g. `Username`, `Name`; `EmailAddress` lives in `eapli.framework.general.domain.model`);
- **`UserStatus`** for listing/UI is treated as **derived** from the `active` flag (`Enabled` / `Disabled`);
- project roles are exposed as **`AiControlRoles`** constants used at login and in `ensureAuthenticatedUserHasAnyOf(...)`.

US030-focused domain model artifact:

- [`analysis/DM.puml`](analysis/DM.puml)

## 4. Design

Adopted solution:

- `AiControlPasswordPolicy` in domain for minimum password rules;
- `UserBuilderHelper` to centralize creation of `SystemUserBuilder` with project policy/encoder;
- application-layer authorization guard with explicit role checks via `AuthorizationService.ensureAuthenticatedUserHasAnyOf(...)` (roles from `AiControlRoles`);
- auth configuration during app startup via `AuthzRegistry.configure(...)` in `AiControlBackoffice`;
- backoffice login: `LoginUI` collects email and password; `AuthenticationCredentialHandler` resolves email to `Username` against persisted users, then delegates to framework `Authenticator`.

### 4.1. Artifacts (aligned with current model)

**Domain Model** ([`analysis/DM.puml`](analysis/DM.puml)):

- aggregate **`SystemUser`** (framework) with identity/value objects **`Username`**, **`EmailAddress`**, **`Name`**, **`RoleSet`** as `<<Value Object, @Embeddable>>`;
- **`UserStatus`** (`ENABLED` / `DISABLED`) as derived from the `active` flag;
- **`AiControlRoles`**: project role constants used at login and in authorization checks;
- note on the authentication boundary: UI uses **email + password**; application resolves to **username** then **`Authenticator`**.

**Class Diagram** ([`design/puml/class-diagram.puml`](design/puml/class-diagram.puml)):

- domain: `AiControlPasswordPolicy`, `UserBuilderHelper`, `AiControlRoles`;
- infrastructure authz: `CredentialHandler`, `AuthenticationCredentialHandler` → `Authenticator`;
- framework: `AuthzRegistry`, `AuthorizationService`, `Authenticator`, `UserManagementService`;
- framework domain: `SystemUser` composed with embeddable VOs;
- presentation: `LoginUI`, `AiControlBackoffice`;
- **placeholders** `ProtectedOperationController` and `ProtectedApplicationService`: generic pattern for any use case that checks roles then delegates (not class names in source code; concrete examples include `ListUsersController`, etc.).

**System Sequence Diagram** ([`design/puml/sequence-diagram.puml`](design/puml/sequence-diagram.puml)):

- **First block — login:** actor → `LoginUI` → `AuthenticationCredentialHandler` → resolve email via user repository → `Authenticator`; failure shows *Wrong email or password*; success ends the login interaction.
- **Separator *Later in session***: same authenticated session, **later** (e.g. after menu use); avoids implying one synchronous flow from login straight into a business operation.
- **Second block — protected operation (generic):** `ProtectedOperationController` → `AuthorizationService.ensureAuthenticatedUserHasAnyOf(...)` → `ProtectedApplicationService.execute()` — illustrates US030.3 only; concrete SSDs belong to specific user stories.

### 4.2. Realization (code locations)

Main implemented components:

- `aicontrol.core/.../AiControlPasswordPolicy`
- `aicontrol.core/.../UserBuilderHelper`
- `aicontrol.core/.../application` controllers with `ensureAuthenticatedUserHasAnyOf(...)`
- `aicontrol.infrastructure.application/.../CredentialHandler`, `AuthenticationCredentialHandler`
- `aicontrol.app.backoffice.console/.../LoginUI`, `AiControlBackoffice` (`AuthzRegistry.configure`, starts `LoginUI`)

Design artifacts (PlantUML sources are authoritative; regenerate SVG locally if needed):

- Class Diagram: [`design/puml/class-diagram.puml`](design/puml/class-diagram.puml)
- System Sequence Diagram: [`design/puml/sequence-diagram.puml`](design/puml/sequence-diagram.puml)
- Domain Model (US-specific): [`analysis/DM.puml`](analysis/DM.puml)

Rendered artifacts (SVG), if present in the repo:

![US030 Domain Model](analysis/DM.svg "US030 Domain Model")

![US030 Class Diagram](design/svg/class-diagram.svg "US030 Class Diagram")

![US030 Sequence Diagram](design/svg/sequence-diagram.svg "US030 Sequence Diagram")

### 4.3. Acceptance Tests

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

**Test 5:** *Verifies that application authorization is enforced before delegating to application logic (pattern illustrated by `ProtectedOperationController` / `ProtectedApplicationService` in design artifacts).*

**Refers to Acceptance Criteria:** US030.3

```java
@Test
void protectedOperationEnforcesRoleCheck() throws Exception {
    verify(authz).ensureAuthenticatedUserHasAnyOf(/* roles required by the use case */);
    verify(applicationServiceOrDelegate).execute();
}
```

Concrete controllers (e.g. `ListUsersController`) call `ensureAuthenticatedUserHasAnyOf` with the roles defined for that story; the SSD placeholders are not literal Java class names.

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
- **Domain model (`DM.puml`):** `SystemUser` + embeddable VOs + `AiControlRoles` + derived status — aligned with other US documentation; replaces early drafts with a generic `User` inheritance tree.
- **Class diagram:** shows framework services (`AuthzRegistry`, `AuthorizationService`, `Authenticator`) and the login adapter (`AuthenticationCredentialHandler`); placeholders mark the **protected use case** pattern without naming a single feature.
- **SSD:** two logical parts — (1) authentication at login, (2) authorization + execution for a generic protected operation, separated by *Later in session* because they occur at different times in the same session.
- Some `User` invariants described in US010 (e.g., full security clearance logic) still require further aggregate evolution and dedicated integration tests (persist/reconstruct) for complete functional coverage.