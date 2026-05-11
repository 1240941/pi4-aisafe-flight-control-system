# US071 — Decommission an aircraft (fleet)

## 1. Context

US071 allows an **Air Transport Company Collaborator (ATCC)** to **decommission (retire)** an aircraft from **their company’s fleet**. The behaviour must respect cross-cutting auth (US030) and the **Aircraft** / **Flight** conceptual model agreed for the product (US010 and related fleet/flight stories).

Implementation is in **`aicontrol`** under **fleet management**, aligned with the existing **`FleetAircraft`** entity (US072 family). Analysis/design PlantUML artefacts remain in this folder.

### 1.1 List of issues

Analysis:

- align **OperationalStatus** with US010 (`ACTIVE`, `MAINTENANCE`, `RETIRED`);
- define **pending flights** for the decommission guard (minimal **`OPERATIONAL_FLIGHT`** table in H2 until a full Flight aggregate exists).

Design:

- application service orchestrates: **authorization** → **load aircraft in company scope** → **pending-flight check** → **domain transition** → **persist**;
- code names: **`DecommissionFleetAircraftController`**, **`DecommissionFleetAircraftService`** (diagrams may still say `DecommissionAircraft*`).

Implement:

- core: `DecommissionFleetAircraftController`, `DecommissionFleetAircraftService`, `FleetAircraft.decommission()`, `FleetAircraftRepository` extensions;
- persistence: `H2FleetAircraftRepository` + **`OPERATIONAL_FLIGHT`** for pending rows (`status = PENDING`);
- console: **`DecommissionFleetUI`** + **Fleet** menu entry.

Test:

- unit tests in `aicontrol.core` (`DecommissionFleetAircraftServiceTest`, `DecommissionFleetAircraftControllerTest`, `FleetAircraftTest`);
- integration tests in `aicontrol.persistence.impl` (`H2FleetAircraftRepositoryTest` for `findByRegistrationAndCompany` / `hasPendingFlightsFor`).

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
- **Service** loads **`FleetAircraft`** by **registration** scoped to the **company**, calls **`FleetAircraftRepository.hasPendingFlightsFor(...)`**; if clear, invokes **`FleetAircraft.decommission()`** and **saves**.
- **Flight creation** paths (other stories) must reject use of **RETIRED** aircraft — US071.2: use **`FleetAircraftRepository.isRetiredInCompanyFleet(...)`** when those use cases exist (not wired yet if there is no flight registration module).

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

### 4.2. Realization (code)

| Layer | Location |
|-------|----------|
| UI | `aicontrol.app.backoffice.console/.../fleet/DecommissionFleetUI.java` — **Main menu → Fleet → Decommission aircraft (US071)** |
| Application | `aicontrol.core/.../fleetmanagement/application/DecommissionFleetAircraftController.java`, `DecommissionFleetAircraftService.java` |
| Domain | `aicontrol.core/.../fleetmanagement/domain/FleetAircraft.java` (`decommission()`), `OperationalStatus.java` |
| Persistence | `aicontrol.persistence.impl/.../h2/H2FleetAircraftRepository.java` — `FLEET_AIRCRAFT`, **`OPERATIONAL_FLIGHT`** (`PENDING` / `COMPLETED` / `CANCELLED` constants on repository class) |

### 4.3. Automated tests (implemented)

| # | Scenario | Where |
|---|----------|-------|
| T1 | Decommission **ACTIVE** with no pending flights → **RETIRED** + `save` | `DecommissionFleetAircraftServiceTest` |
| T2 | Pending flights → rejected | `DecommissionFleetAircraftServiceTest` |
| T3 | Not in company fleet → rejected | `DecommissionFleetAircraftServiceTest` |
| T4 | No company scope → rejected | `DecommissionFleetAircraftServiceTest` |
| T5 | Already **RETIRED** → rejected (no second `save`) | `DecommissionFleetAircraftServiceTest` |
| T6 | Blank registration → rejected | `DecommissionFleetAircraftServiceTest` |
| T7 | Controller auth/session | `DecommissionFleetAircraftControllerTest` |
| T8 | Domain `decommission()` | `FleetAircraftTest` |
| T9 | H2 `hasPendingFlightsFor` / `findByRegistrationAndCompany` | `H2FleetAircraftRepositoryTest` |

## 5. Implementation

Delivered in `eapli.base` as above. **Pending flight** rows are stored in **`OPERATIONAL_FLIGHT`** until a full Flight module writes the same information; only **`PENDING`** blocks decommission.

## 6. Integration/Demonstration

1. Start backoffice; log in as an **Air Transport Company Collaborator** for a company that has fleet rows (e.g. bootstrap **ALSafe**).
2. **Fleet → Decommission aircraft (US071)**; enter a **registration** belonging to that company.
3. To test US071.3 manually: insert a row into **`OPERATIONAL_FLIGHT`** with `status = 'PENDING'` for that registration/company (or use the persistence test as reference), then confirm decommission is rejected.
4. **US071.2:** when flight registration exists in code, call **`FleetAircraftRepository.isRetiredInCompanyFleet(...)`** before accepting a new flight for that registration.

## 7. Observations

- **`OPERATIONAL_FLIGHT`** is a **minimal persistence bridge** for US071.3; **`COMPLETED`** / **`CANCELLED`** are reserved for when flight lifecycle is modelled — they do **not** block decommission today.
- Diagrams may still show `DecommissionAircraft*` / separate `FlightRepository`; code uses **`DecommissionFleet*`** and **`FleetAircraftRepository.hasPendingFlightsFor`**.
- **US071.2** is prepared via **`isRetiredInCompanyFleet`** on the repository interface; wire it into the flight-registration use case when that module lands.
