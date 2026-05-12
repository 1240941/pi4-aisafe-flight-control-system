# US 070

## 1. Context

US070 allows an **Air Transport Company Collaborator** to register a new **aircraft** in their company’s fleet. The aircraft is defined by a **model** (which implies **certified engine** configuration in the product model), **seat counts per class**, a **globally unique registration number**, **country of registration** (independent of the company’s home country), and **operational status**.

### 1.1 List of issues

Analysis:
- Map requirements to the **Aircraft** aggregate and cross-aggregate reads (**AircraftModel** for capacity and engine rules).
- Define uniqueness of **aircraft registration** and the **seat capacity** invariant.

Design:
- Specify collaborator-facing **controller → service → repositories** flow.
- Model validation order: duplicate registration, model/engine validity, then cabin vs capacity.

Implement:
- Domain types for cabin configuration, registration, status, and links to company and model identifiers.
- Application service that loads model capacity, validates engine compatibility, and persists the aircraft.
- Persistence and UI/bootstrap as per project conventions.

Test:


## 2. Requirements

**US070** As an **Air Transport Company Collaborator**, I want to **add an aircraft to my company’s fleet**.

Additional clarifications:
- The aircraft is of a **given model**; the model defines **maximum passenger capacity** and which **engine models** are certified (aligned with **US010** / **AircraftModel**).
- **Seat counts per class** (e.g. economy, business, first) must be supplied; the **sum** must **not exceed** the model’s capacity.
- The aircraft is identified by a **registration number** that is **unique** in the system.
- **Country of registration** is required and **may differ** from the air transport company’s home country.
- An **operational status** must be recorded (e.g. active, maintenance, retired).

**Acceptance Criteria:**
- US070.1 Only an **Air Transport Company Collaborator** may add an aircraft, and it must be scoped to **their** company.
- US070.2 The aircraft must reference a **valid aircraft model** and an **engine model** consistent with that model’s certification rules.
- US070.3 **Seat counts per class** are provided and the **total number of seats does not exceed** the model’s maximum capacity.
- US070.4 **Aircraft registration** is **globally unique**.
- US070.5 **Country of registration** is captured and may differ from the company’s country.
- US070.6 **Operational status** is mandatory.

## 3. Analysis

The **Aircraft** aggregate root (see **US010**) holds **operational status**, **cabin configuration** (map of seat class → count), **aircraft registration** (unique), **country of registration**, reference to **company** (as business identifier / name or id per implementation), **aircraft model name**, and **engine model name**. Capacity validation is a **cross-aggregate rule**: load **AircraftModel** (or equivalent read model) to obtain **max passenger seats** and certified engines before constructing or saving **Aircraft**.

Main analysis decisions:
- Enforce **global uniqueness** of registration via repository (`existsByRegistration`) before persistence.
- Validate **total seats ≤ model capacity** in the application service (or domain factory) using data from **AircraftModelRepository**.
- Keep **engine–model** consistency in the application layer if certification rules span aggregates (as in **US010**).

![Domain Model](svg\DM.svg)

Sources:
- [Domain model](./analysis/DM.puml)
- [Class diagram source](./design/class-diagram.puml)
- [Sequence diagram source](./design/sequence-diagram.puml)

*(Optional: add rendered SVGs under `./svg/` and embed them here, following the US061 pattern.)*

## 4. Design

The use case is realized with clear layering:
- `AddAircraftToFleetController`: collaborator entry point; enforces **Air Transport Company Collaborator** authorization and passes the authenticated user’s company context to the service.
- `AddAircraftToFleetService`: checks registration uniqueness, loads **AircraftModel**, validates engine and seat totals, builds **Aircraft**, persists.
- `AircraftRepository`: domain persistence contract (`existsByRegistration`, `save`).
- `AircraftModelRepository`: lookup by model name (or id) to read capacity and engine certification data.
- Concrete H2 (or other) implementation lives in the persistence module, wired like other repositories in this codebase.

### 4.1 Realization

![Class Diagram](svg\class-diagram.svg)
![Sequence Diagram](svg\sequence-diagram.svg)

Sources:
- [Class diagram source](./design/class-diagram.puml)
- [Sequence diagram source](./design/sequence-diagram.puml)

### 4.2 Acceptance Tests

*Include here the main automated or manual tests and how they map to US070.1–US070.6.*

## 5. Implementation

*Evidence of implementation, configuration, and main commits—fill in during development.*

## 6. Integration / Demonstration

*How the feature is wired into the app, and how to run and demonstrate it.*

## 7. Observations

- Package names in the design diagram are **proposed**; align with the final module layout in the repository.
- If the codebase already contains partial **Aircraft** / **AircraftModel** types, refactor this documentation to match exact class names while preserving the invariants above.
