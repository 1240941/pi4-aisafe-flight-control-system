# US 031

## 1. Context

US031 is part of Sprint 2 and establishes the backoffice user registration flow used by administrators to grant system access to operational roles (admin, backoffice operator, pilot, weather, area/flight collaborators).

It is a foundational requirement for user lifecycle stories:
- US032 (disable/enable users),
- US033 (list users with status),
- US072 (fleet listing scopes ATCC users by company name stored at registration time),
- and role-protected operation flows defined from US030.

### 1.1 List of issues

Analysis:
- Clarify mandatory user data and invariants (`email`, `name`, `phone`) and allowed email domains.
- Clarify how role-specific data must be collected/validated by role type.
- Clarify coexistence between framework `SystemUser` and domain `User` aggregate.

Design:
- Keep controller thin and place business orchestration in an application service.
- Use value objects (`UserEmail`, `PhoneNumber`, `SecurityClearance`, `SkillsAssessment`) to enforce invariants.
- Persist domain aggregate through a dedicated repository provider pattern, aligned with US056/US032/US033 style.
- Expose read access on `DomainUserRepository` where downstream use cases must resolve role-specific facts from persisted profile data (e.g. ATCC company name for fleet scope in US072).

Implement:
- Add registration UI, controller, service, repositories, and bootstrap integration.
- Enforce uniqueness before registration.
- Register both framework user and domain user in a consistent flow.

Test:
- Validate success paths by role.
- Validate duplicate email and invalid data rejection.
- Validate role-specific mandatory data.
- Validate repository/provider integration and bootstrap path.

## 2. Requirements

**US031** As Administrator, I want to be able to register users of the backoffice to allow them access to the system.

Backoffice users are required to operate the platform (aircraft/airport/control-area management and related processes). User registration requires a unique valid email, name, and phone number, and supports role-specific fields.

**Acceptance Criteria:**

- US031.1 User identification by unique valid email.
- US031.2 Include name and phone number.
- US031.3 Implement a bootstrap process to pre-load users.

**Dependencies/References:**

- `US030` (Authentication and authorization), mandatory for role guards and framework user creation.
- `US032` and `US033`, which consume the users registered in US031.
- `US072` (list company fleet), which reads ATCC company scope via `DomainUserRepository.airTransportCompanyNameForUserEmail` (same `companyName` captured at registration for `AirTransportCompanyCollaborator`).
- NFR08 (Database by configuration), including bootstrap support.
- Domain/invariants references in `docs/US/us_010`.

## 3. Analysis

US031 was modeled as a user identity/qualification aggregate with strong invariants:

- **Global identity:** `UserEmail` is the unique identifier.
- **Contact data:** `PhoneNumber` validates format and normalizes representation.
- **Safety/compliance:** `SecurityClearance` and `SkillsAssessment` enforce date-based rules via `DomainClock`.
- **Role specialization:** subclasses capture mandatory role-specific data (`AdminUser`, `Pilot`, `FlightControlOperator`, `AirControlAreaCollaborator`, etc.).
- **Lifecycle state:** `UserStatus` tracks active/inactive state for subsequent stories.

The application-level registration flow creates:
- a framework `SystemUser` (auth/authz),
- and a domain `User` (business semantics).

Supporting artifacts:
- Domain model partial: `docs/US/us_031/analysis/DM.puml`
- Full domain model reference: `docs/US/us_010/puml/DM.puml`

## 4. Design

US031 follows the same architecture style used in US056/US032/US033:
- UI in `app.backoffice.console`,
- orchestration in `core.application`,
- invariants in `core.domain`,
- persistence implementation in `persistence.impl` loaded through provider in `core`.

### 4.1. Realization

![a class diagram](./design/svg/US031-CD.svg "A Class Diagram")
![a sequence diagram](./design/svg/US031-SD.svg "A Sequence Diagram")

Direct links:
- [Domain model SVG](./analysis/svg/US031-DM.svg)
- [Class diagram SVG](./design/svg/US031-CD.svg)
- [Sequence diagram SVG](./design/svg/US031-SD.svg)

PlantUML sources:
- [Domain model source](./analysis/puml/US031-DM.puml)
- [Class diagram source](./design/puml/US031-CD.puml)
- [Sequence diagram source](./design/puml/US031-SD.puml)

### 4.2. Acceptance Tests

**Test 1:** Verifies registration succeeds with valid unique email and mandatory common fields.  
**Refers to Acceptance Criteria:** US031.1, US031.2

```java
@Test
void registerAdminWithValidUniqueEmail() {
    when(backofficeRepo.existsByEmail(any(UserEmail.class))).thenReturn(false);
    when(domainRepo.existsByEmail(any(UserEmail.class))).thenReturn(false);
    when(domainRepo.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

    final User result = service.registerUser(
            "admin@aicontrol.local", "Admin User", "+351912345678",
            SEC, SKILLS, "ADMIN", Map.of("adminScope", "GLOBAL"));

    assertInstanceOf(AdminUser.class, result);
}
```

**Test 2:** Verifies duplicate email is rejected before persistence.  
**Refers to Acceptance Criteria:** US031.1

```java
@Test
void rejectDuplicateEmail() {
    when(backofficeRepo.existsByEmail(any(UserEmail.class))).thenReturn(true);

    assertThrows(IllegalArgumentException.class, () -> service.registerUser(
            "dup@aicontrol.local", "Dup User", "+351912345678",
            SEC, SKILLS, "ADMIN", Map.of("adminScope", "GLOBAL")));
}
```

**Test 3:** Verifies role-specific required data is enforced (example: pilot).  
**Refers to Acceptance Criteria:** US031.2

```java
@Test
void rejectPilotWithoutRequiredSpecificData() {
    when(backofficeRepo.existsByEmail(any(UserEmail.class))).thenReturn(false);
    when(domainRepo.existsByEmail(any(UserEmail.class))).thenReturn(false);

    assertThrows(IllegalArgumentException.class, () -> service.registerUser(
            "pilot@aicontrol.local", "Pilot User", "+351923456789",
            SEC, SKILLS, "PILOT", Map.of("companyName", "AISafe")));
}
```

**Test 4:** Verifies controller enforces Administrator authorization before registration.  
**Refers to Acceptance Criteria:** US031.1

```java
@Test
void controllerRequiresAdminRole() {
    doThrow(new IllegalStateException("forbidden"))
            .when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.ADMIN);

    assertThrows(IllegalStateException.class, () -> controller.registerUser(...));
}
```

**Test 5:** Verifies bootstrap pre-loads users through the service/repositories path.  
**Refers to Acceptance Criteria:** US031.3

```java
@Test
void userBootstrapperExecutesSuccessfully() {
    final boolean ok = bootstrapper.execute();
    assertTrue(ok);
}
```

## 5. Implementation

US031 implementation is aligned with the structural pattern used in US056/US032/US033:
- provider in `core`,
- concrete H2 repository in `persistence.impl`,
- controller + service orchestration in `core.application`,
- UI + bootstrap in `app.backoffice.console`.

Implemented artifacts:

- Domain:
  - `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/usermanagement/domain/User.java`
  - `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/usermanagement/domain/AdminUser.java`
  - `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/usermanagement/domain/BackofficeOperatorUser.java`
  - `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/usermanagement/domain/AirTransportCompanyCollaborator.java`
  - `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/usermanagement/domain/Pilot.java`
  - `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/usermanagement/domain/FlightControlOperator.java`
  - `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/usermanagement/domain/AirControlAreaCollaborator.java`
  - `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/usermanagement/domain/WeatherPerson.java`
  - `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/usermanagement/domain/UserEmail.java`
  - `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/usermanagement/domain/PhoneNumber.java`
  - `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/usermanagement/domain/SecurityClearance.java`
  - `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/usermanagement/domain/SkillsAssessment.java`
  - `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/usermanagement/domain/DomainClock.java`
- Application:
  - `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/usermanagement/application/RegisterUserController.java`
  - `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/usermanagement/application/RegisterUserService.java`
- Repository contracts/providers:
  - `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/usermanagement/repositories/BackofficeUserRepository.java`
  - `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/usermanagement/repositories/FrameworkBackofficeUserRepository.java`
  - `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/usermanagement/repositories/DomainUserRepository.java`
  - `eapli.base/aicontrol.core/src/main/java/eapli/aicontrol/usermanagement/repositories/DomainUserRepositoryProvider.java`
- Persistence implementation:
  - `eapli.base/aicontrol.persistence.impl/src/main/java/eapli/aicontrol/persistence/impl/h2/H2DomainUserRepository.java`
- UI/bootstrap integration:
  - `eapli.base/aicontrol.app.backoffice.console/src/main/java/eapli/aicontrol/app/backoffice/console/presentation/usermanagement/RegisterUserUI.java`
  - `eapli.base/aicontrol.app.backoffice.console/src/main/java/eapli/aicontrol/app/backoffice/console/infrastructure/bootstrap/UserBootstrapper.java`
  - `eapli.base/aicontrol.app.backoffice.console/src/main/java/eapli/aicontrol/app/backoffice/console/infrastructure/bootstrap/AiControlBootstrapper.java`
  - `eapli.base/aicontrol.app.backoffice.console/src/main/java/eapli/aicontrol/app/backoffice/console/presentation/MainMenu.java`

Implementation notes:
- Access control is enforced in `RegisterUserController` using `AiControlRoles.ADMIN`.
- Uniqueness checks are performed before registration against framework and domain repositories.
- Registration flow creates both `SystemUser` and domain `User`; if domain persistence fails after framework creation, service applies compensation (`deactivateUser`) as best effort.
- H2 persistence for domain user data is loaded through `DomainUserRepositoryProvider` and keeps the implementation outside `core`.
- `DomainUserRepository` persists role-specific fields (including ATCC `companyName` in `DOMAIN_USER.role_data`) and exposes `airTransportCompanyNameForUserEmail` so later use cases (e.g. US072) can resolve company scope from the logged-in user’s email without duplicating that data.
- Email allowed domains come from `AppSettings.getAllowedEmailDomains()`.

## 6. Integration/Demonstration

Integration with existing modules:
- integrated with US030 auth/authz (`AuthzRegistry`, role checks),
- integrated with US032/US033 by producing valid backoffice users and statuses,
- integrated in backoffice menu `Users > Register user`,
- integrated in bootstrap pipeline through `AiControlBootstrapper`.

Demonstration steps:
1. Run `aicontrol.app.backoffice.console`.
2. Login as an administrator user.
3. Open `Users > Register user`.
4. Register a valid user (for example role `BACKOFFICE_OPERATOR`) and confirm success.
5. Try duplicate email and confirm rejection.
6. Run bootstrap and confirm initial users are preloaded.

Validation commands:
- `mvn -pl aicontrol.core -am verify`
- `mvn -pl aicontrol.app.backoffice.console -am test`

## 7. Observations

- US031 intentionally separates framework identity (`SystemUser`) from domain aggregate (`User`) to preserve domain semantics and avoid tight framework coupling.
- Repository/provider structure follows the same pattern as US056/US032/US033 (contract in core, implementation in persistence module).
- `AirTransportCompanyCollaborator.companyName` registered here is the canonical business link to air transport company identity for that collaborator; US072 (and similar reads) resolve it through `DomainUserRepository`, not by re-entering company data at query time.
- Domain/application JaCoCo gate (90%) remains enforced and validated with dedicated US031 tests.