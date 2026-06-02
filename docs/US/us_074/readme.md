# US 074

## 1. Context

US074 allows an **Air Transport Company Collaborator** to **deactivate a flight route from a given date onwards**. The route remains available for flights scheduled **before** that date; new regular or charter flights on the route must not be created from the deactivation date onwards. The feature is available through the **Air Transport Company App** over **TCP** (no direct database access from the client).

### 1.1 List of issues

Analysis:

- Keep **FlightRoute** as a pure domain aggregate and model deactivation scheduling without coupling domain behavior to JPA annotations.
- Define **DeactivationEffectiveDate** and how scheduled deactivation differs from **SUSPENDED**.
- Determine how to detect **planned flights** after the given date on the **Flight** aggregate (**RouteName**, **DepartureDateTime**).
- Confirm company scoping: only routes owned by the authenticated collaborator’s **Air Transport Company**.
- Separate storage concerns by repository contracts so the same use case works with both in-memory and deployed persistence modes.

Design:

- Specify ATCC-facing **controller → service → repositories** flow (as in US070 / US075).
- Model **AuthorizationService** (role + active clearance) and **RemoteAccessAuditLog** for remote requests.
- Define **FlightRepository.existsPlannedFlightAfter** for cross-aggregate validation.
- Use **InMemoryRepositoryFactory** for local development/tests (in-memory Java collections, no file-based H2 for domain data).
- Use **JpaRepositoryFactory** for deployment with PostgreSQL + Hibernate + `persistence.xml`.
- Persist through **`*DTO` + `*Mapper`** components so domain classes stay persistence-agnostic.

Implement:

- Extend **FlightRoute** with scheduled deactivation and application service.
- Add repository contracts and H2 (or configured) persistence.
- Wire Air Transport Company App (TCP) to the controller; log remote deactivation requests.

Test:


## 2. Requirements

**US074** As an **Air Transport Company Collaborator**, I want to **deactivate a flight route from a given date onwards**.

Additional clarifications:

- Deactivation is **scheduled** from a **future** calendar date; it does not delete the route or existing flights.
- **FlightRoute** does not own **Flight** instances (US010); conflict checks read the **Flight** aggregate via a repository.
- **AC4** is enforced in US074 when scheduling deactivation and must also be enforced when **creating** new flights (future use case).
- Remote access uses the **Air Transport Company App** and **TCP** only; the client must not access the database directly.

**Acceptance Criteria:**

- US074.1 Only users with the role **Air Transport Company Collaborator** may deactivate a route; the user must be authenticated with **active security clearance** and may only deactivate routes belonging to **their** air transport company.
- US074.2 The system must allow specifying a **future** deactivation date that is a **valid calendar** value.
- US074.3 If **planned flights** exist on the route **after** the deactivation date, deactivation must be **blocked** with a meaningful error message.
- US074.4 After scheduling deactivation, **no new** regular or charter flights may be created on that route from the deactivation date onwards; flights **before** that date remain allowed.
- US074.5 On success, **FlightRoute** status (e.g. **RouteStatus**) and related state must reflect scheduled deactivation; relationships with **AirTransportCompany** and existing **Flight** instances stay consistent with the domain model.
- US074.6 The functionality must be available remotely via the **Air Transport Company App** over **TCP**; remote deactivation requests must be **logged**.
- US074.7 Deactivation state must be **persisted**; attempts on a non-existent route or a route not owned by the user’s company must fail with a validation error.

## 3. Analysis

The **FlightRoute** aggregate root (US010 / US073) composes **RouteName**, **AirTransportCompanyName**, airport identifiers, and **RouteStatus**. US074 adds **DeactivationEffectiveDate** (`LocalDate`) and extends **RouteStatus** with **DEACTIVATION_SCHEDULED** when a future deactivation is recorded. **ACTIVE** and **SUSPENDED** from US010 remain; **SUSPENDED** is for operational suspension unrelated to this user story.

**Flight** is a separate aggregate: it references **RouteName** and holds **DepartureSlot** / **DepartureDateTime**. US074 does not modify existing flights; the application layer queries whether any planned departure on the route occurs **strictly after** the requested deactivation date (**US074.3**). Company scope is resolved from the authenticated ATCC (same pattern as **US070**): compare **FlightRoute** company name with the collaborator’s company.

Given the deployment strategy, analysis separates business logic from storage technology:

- Domain/application depend on repository interfaces only.
- Local development and tests run with **InMemoryRepositoryFactory** using in-memory collections.
- Deployment uses **JpaRepositoryFactory** with PostgreSQL, Hibernate and `persistence.xml`.
- JPA persistence is mediated by **`*DTO` and `*Mapper`** artifacts, not by mapping domain classes directly as JPA entities.

Main analysis decisions:

- Enforce **US074.3** via `FlightRepository.existsPlannedFlightAfter(routeName, effectiveFrom)` before mutating the route.
- Implement **US074.4** in the domain with `FlightRoute.isAvailableForDepartureOn(date)` and in future **CreateFlight** services (`departureDate >= effectiveFrom` ⇒ reject when **DEACTIVATION_SCHEDULED**).
- Require **effectiveFrom** strictly after the current date at command time (**US074.2**).
- Fail if route is missing or `companyName` does not match the collaborator (**US074.1**, **US074.7**).
- Log remote requests at the controller/application boundary (**US074.6**), not inside signal handlers or domain entities.

![Domain Model](svg\DM.svg)

Sources:

- [Domain model](./analysis/DM.puml)
- [Class diagram source](./design/class-diagram.puml)
- [Sequence diagram source](./design/sequence-diagram.puml)

*(Optional: add rendered SVGs under `./svg/` and embed them here, following the US070 pattern.)*

## 4. Design

The use case is realized with clear layering:

- `DeactivateFlightRouteController`: ATCC entry point (Air Transport Company App / TCP); enforces authentication and clearance; logs remote request (**US074.6**).
- `DeactivateFlightRouteService`: resolves collaborator company, validates date (**US074.2**), loads route, checks ownership (**US074.1**, **US074.7**), checks planned flights (**US074.3**), calls `FlightRoute.scheduleDeactivation`, persists (**US074.5**, **US074.7**).
- `FlightRouteRepository`: `findByRouteName`, `save`.
- `FlightRepository`: `existsPlannedFlightAfter` for **US074.3**.
- `AirTransportCompanyCollaboratorRepository` (or `DomainUserRepository`): company scope for the authenticated ATCC.
- `RemoteAccessAuditLog`: audit port for remote deactivation.
- `RepositoryFactory` strategy:
  - **InMemoryRepositoryFactory** for local dev/tests.
  - **JpaRepositoryFactory** for deployment.
- Deployment persistence stack:
  - PostgreSQL + Hibernate + `persistence.xml`
  - `FlightRouteDTO`, `FlightDTO`, etc., with mapper classes to/from domain objects.

### 4.1 Realization

![Class Diagram](svg\class-diagram.svg)
![Sequence Diagram](svg\sequence-diagram.svg)

Sources:

- [Class diagram source](./design/class-diagram.puml)
- [Sequence diagram source](./design/sequence-diagram.puml)

## 5. Implementation

*In this section, present—if needed—evidence that the implementation matches the design, and describe any other important artifacts (for example configuration files). It is also good practice to list the main commits related to this user story.*

## 6. Integration / Demonstration

*Describe how this functionality is integrated with the rest of the system, and provide scripts or instructions to run and demonstrate it.*

## 7. Observations

- Diagrams now reflect dual repository factory strategy (InMemory for local/test, JPA for deployment).
- Deployment persistence is PostgreSQL/Hibernate-based and mapped through `*DTO` + mapper classes.
- **US074.4** also requires validation in future **CreateFlight** use cases; US074 only schedules deactivation and defines `isAvailableForDepartureOn` on **FlightRoute**.
- Related: **US073** (create route), **US075** (ATCC + TCP pattern), **US010** (aggregates).
