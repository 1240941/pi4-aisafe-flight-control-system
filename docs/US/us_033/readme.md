# US 033 - List Users

## 1. Context

This User Story is planned but not implemented yet.  
The team already prepared a clean project baseline outside `exemplo.*`, using `aicontrol.*` modules as the architecture foundation.

Goal for this document in the current state:

- register requirement understanding;
- register design decisions in advance;
- define a test strategy to execute when implementation starts.

### 1.1 List of issues

Analysis:

- clarify if listing should include every system user or only backoffice users;
- clarify expected fields in listing output (username, name, role, status).

Design:

- keep DDD/layered organization (`core`, `persistence.impl`, `app.backoffice.console`);
- use application controller as use case facade;
- expose a UI-friendly DTO/read model for listing.

Implement:

- not started.

Test:

- not started.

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

Planned tests:

**Test 1:** Administrator can list users and see status.  
**Refers to Acceptance Criteria:** US033.1, US033.2

**Test 2:** Non-administrator cannot execute the use case.  
**Refers to Acceptance Criteria:** US033.1

**Test 3:** Disabled users are shown with `Disabled` status.  
**Refers to Acceptance Criteria:** US033.2

## 5. Implementation

Current status: not implemented yet.

When development starts, this section will include:

- classes created per module;
- relevant configuration and wiring details;
- commit list related to US033.

## 6. Integration/Demonstration

Current status: pending.

Planned demonstration:

- authenticate as Administrator;
- execute "List Users" in backoffice app;
- validate listed users and status values.

## 7. Observations

- This document was updated as a planning/design baseline.
- The final version will be completed after implementation and tests.