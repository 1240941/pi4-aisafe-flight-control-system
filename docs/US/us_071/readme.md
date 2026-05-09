# US071 — Decommission an aircraft (fleet)

## 1. Context

US071 allows an **Air Transport Company Collaborator (ATCC)** to **decommission (retire)** an aircraft from **their company’s fleet**. The behaviour must respect cross-cutting auth (US030) and the **Aircraft** / **Flight** conceptual model agreed for the product (US010 and related fleet/flight stories).

This document records **analysis and design artefacts only**. **Implementation, production code, and automated tests are out of scope for this iteration** (to be added in a later sprint/commit).

### 1.1 List of issues

Analysis:

- align **OperationalStatus** with US010 (`ACTIVE`, `MAINTENANCE`, `RETIRED`);
- define **pending flights** for the decommission guard (cross-aggregate rule with **Flight**).

Design:

- application service orchestrates: **authorization** → **load aircraft in company scope** → **pending-flight check** → **domain transition** → **persist**;
- UI/controller naming in diagrams is **indicative** (`DecommissionAircraft*`).

Implement:

- *pending.*

Test:

- *pending — scenarios outlined in §4.3 only.*

## 2. Requirements

**US071** As an Air Transport Company Collaborator, I want to decommission an aircraft from my company’s fleet.

**Acceptance Criteria (team interpretation):**

- US071.1 The collaborator may decommission an aircraft that belongs to **their** air transport company’s fleet.
- US071.2 After decommissioning, it must **not** be possible to **create or register new flights** for that aircraft (operational use blocked while **RETIRED**).
- US071.3 It must **not** be possible to decommission an aircraft that still has **pending flights** registered in the system (the operation is rejected until those flights are no longer pending).

**Dependencies/References:**

- US010 Domain model (Aircraft aggregate, **OperationalStatus**, Flight aggregate, identifiers);
- US030 Authentication and authorization (role **AIR_TRANSPORT_COMPANY_COLLABORATOR**);
- Fleet / registration stories (e.g. aircraft added to company — US070 / forum alignment);
- Flight scheduling / lifecycle stories for the exact definition of **pending** (completed vs cancelled vs scheduled).

## 3. Analysis

Main conclusions:

- **Decommission** is a **state transition** on the **Aircraft** aggregate: **`operationalStatus` → `RETIRED`**, exposed as a domain operation (e.g. `decommission()`) that enforces invariants (e.g. cannot decommission twice if the team chooses strict semantics).
- **Company scope** must be enforced: an ATCC only acts on aircraft whose **fleet owner** matches the collaborator’s company (same pattern as other ATCC use cases).
- **Pending flights** are checked via the **Flight** aggregate (or a repository query façade): same **aircraft registration** (and **company** scope) as in US010 references — **no direct aggregate reference** between **Flight** and **Aircraft**; matching is by **identity** (registration + company), consistent with the global DM.

US071-focused domain model artifact:

- [`analysis/DM.puml`](analysis/DM.puml)

## 4. Design

Adopted solution (high level):

- **Controller** validates **`ensureAuthenticatedUserHasAnyOf(AIR_TRANSPORT_COMPANY_COLLABORATOR)`** then delegates to an **application service**.
- **Service** loads **Aircraft** by **registration** scoped to the **company**, calls **`FlightRepository.hasPendingFlightsFor(...)`** (or equivalent); if clear, invokes **`Aircraft.decommission()`** and **saves**.
- **Flight creation** paths (other stories) must reject use of **RETIRED** aircraft — US071.2 is enforced both at decommission (implicit once retired) and when scheduling new flights.

### 4.1. Artifacts

PlantUML sources (authoritative):

| Artefact | Path |
|----------|------|
| Domain model (US071 slice) | [`analysis/DM.puml`](analysis/DM.puml) |
| Class diagram (sketch) | [`design/puml/class-diagram.puml`](design/puml/class-diagram.puml) |
| System sequence diagram | [`design/puml/sequence-diagram.puml`](design/puml/sequence-diagram.puml) |

Rendered SVG (regenerate with `libs/plantuml.jar` if diagrams change):

![US071 Domain Model](analysis/DM.svg "US071 Domain Model")

![US071 Class Diagram](design/svg/class-diagram.svg "US071 Class Diagram")

![US071 Sequence Diagram](design/svg/sequence-diagram.svg "US071 Sequence Diagram")

### 4.2. Realization (planned mapping — not implemented yet)

Expected layering (names may differ in code):

| Layer | Responsibility |
|-------|----------------|
| UI | Collect **registration** (or select from fleet list); show success/error. |
| Application | `DecommissionAircraftController` + `DecommissionAircraftService` (or equivalent). |
| Domain | `Aircraft.decommission()`, `OperationalStatus`, invariants. |
| Persistence | `AircraftRepository`, `FlightRepository` (pending-flight query). |

### 4.3. Acceptance tests (planned — no code in repo yet)

Illustrative scenarios to implement later:

| # | Scenario | Acceptance criteria |
|---|----------|---------------------|
| T1 | ATCC decommissions an **ACTIVE** aircraft **with no pending flights** | Status becomes **RETIRED**; persist called. |
| T2 | Decommission **rejected** when **pending flights** exist | No status change; clear error. |
| T3 | ATCC **cannot** decommission aircraft **of another company** | Reject (not found / forbidden). |
| T4 | **New flight** cannot target a **RETIRED** aircraft | Rejected at flight use case (US071.2; may live in flight story). |
| T5 | Idempotency / already **RETIRED** | Team defines: reject vs no-op (document in implementation). |

## 5. Implementation

*Not started for US071 in this deliverable.* When implemented, reference concrete classes under `eapli.base/aicontrol.*` and list commits here.

## 6. Integration/Demonstration

*Pending implementation.* Expected demo: ATCC logs in → fleet menu → decommission aircraft → verify scheduling rejects **RETIRED** airframe.

## 7. Observations

- **`pending flights`**: exact predicate should match the **Flight** lifecycle model (scheduled / in progress / completed / cancelled). Until Flight is fully implemented, the repository method name **`hasPendingFlightsFor`** remains a **conceptual** contract.
- Diagrams use placeholder packages such as `eapli.aicontrol.aircraftmanagement.*`; the team may merge with existing module naming (`aircraftmodelmanagement`, etc.) during implementation.
- US071.2 may require coordinated changes in **flight registration** use cases; track dependency in sprint planning.
