# US010 — Domain invariants (AISafe)

This document states **business and structural invariants** for the US010 domain model. The authoritative structural source is [`puml/DM.puml`](puml/DM.puml). A rendered diagram (when regenerated): [`svg/DM.svg`](svg/DM.svg). If this text and the diagram disagree, **reconcile them**; treat the diagram as the structural baseline until the text is updated.

---

## 1. Global invariants

**G1 — Aggregate boundary.** Each `<<Aggregate>>` package has **exactly one** `<<Aggregate Root>>`. Non-root types (`<<Entity>>`, `<<Value Object>>`, enums) live inside that boundary unless stated otherwise.

**G2 — Composition vs identity.** Composition (`*--`) appears **only inside** one aggregate. Any link across aggregates is by **id** (`String` or `List<String>`) on the holding type. Lifecycle is **not** shared across those references.

**G3 — Diagram dependencies (`..>`).** Dependencies at the end of `DM.puml` document **which id attribute** refers to which type. They are **reference-by-identity**, not composition. They do **not** mean one aggregate contains another.

**G4 — User identity.** There is **no** `CollaboratorProfile` value object. **`User.userId`** and **`User.email`** are unique. Types that carry **`userId`** reference **`User.userId`** by id **only**; the diagram does **not** draw `..>` edges to **`User`**. Display name and contact data (**`name`**, **`email`**, **`phone`**) live on **`User`** only.

**G5 — Collaborator identity.** **`collaboratorId`** is the **unique id of the collaborator record** in its role context (pilot, ATCC, FCO, area collaborator). It is **not** the same attribute as **`userId`**.

**G6 — Enums.** Enums are used **only as attribute types**. They are **not** linked with composition or cross-aggregate dependencies in the diagram.

**G7 — Cross-aggregate consistency.** Invariants that span aggregates (for example, validated flight plans, airport-in-area checks) are enforced in **application services** and/or via **domain events**, not by hiding foreign aggregates inside a single root.

**G8 — Scope.** **`Leg`** and **`Segment`** are **out of scope** for this core model (customer guidance). Requirements drive which types appear; forum clarifications below are folded into explicit invariants where they matter.

---

## 2. Cross-aggregate references (id targets)

Each row is: **holder.attribute** → **target identity** (conceptual foreign key).

| Holder | Attribute | Target |
|--------|-----------|--------|
| `Manufacturer` | `countryId` | `Country.isoCode` (as id) |
| `Airport` | `airControlAreaId` | `AirControlArea.areaCode` (as id) |
| `Airport` | `countryId` | `Country.isoCode` (as id) |
| `AirTransportCompany` | `countryId` | `Country.isoCode` (as id) |
| `AircraftModel` | `manufacturerId` | `Manufacturer.manufacturerId` |
| `AircraftModel` | `certifiedEngineIds[]` | `EngineModel.engineModelId` |
| `EngineModel` | `manufacturerId` | `Manufacturer.manufacturerId` |
| `Aircraft` | `companyId` | `AirTransportCompany` (by company id as implemented) |
| `Aircraft` | `modelId` | `AircraftModel.modelID` |
| `Aircraft` | `countryId` | `Country.isoCode` (as id) |
| `Pilot` | `companyId` | `AirTransportCompany` (by company id as implemented) |
| `FlightRoute` | `companyId` | `AirTransportCompany` |
| `FlightRoute` | `departureAirportId` / `arrivalAirportId` | `Airport` (by airport id as implemented) |
| `Flight` | `companyId` | `AirTransportCompany` |
| `Flight` | `routeId` | `FlightRoute.routeName` (as id) |
| `Flight` | `aircraftId` | `Aircraft.aircraftId` |
| `Flight` | `flightPlanIds[]` | `FlightPlan.planId` |
| `FlightPlan` | `pilotId` | `Pilot.collaboratorId` |
| `FlightControlOperator` / `AirControlAreaCollaborator` | `airControlAreaId` | `AirControlArea.areaCode` (as id) |
| `WeatherData` | `airControlAreaId` | `AirControlArea.areaCode` (as id) |
| Role entities (see §3) | `userId` | `User.userId` (no `..>` in diagram) |

---

## 3. Invariants by aggregate

### 3.1 Country

- **C1.** `Country` is the root. **`isoCode`** is globally unique; it is the natural key used wherever **`countryId`** appears.

### 3.2 Manufacturer

- **M1.** `Manufacturer` is the root. **`manufacturerId`** is globally unique.
- **M2.** **`countryId`** must reference an existing **`Country`**.

### 3.3 Air Control Area

- **A1.** `AirControlArea` is the root. **`areaCode`** is globally unique.
- **A2.** **`geographicExtent`** composes exactly one **`RectangularExtent`** (value object).
- **A3 — Rectangle.** `RectangularExtent` composes two **`GeoCoordinates`**: **`cornerOne`**, **`cornerTwo`**. Corners must be **distinct**, lat/long valid, and define a **non-degenerate** rectangle. For the product simplification, the extent is the **axis-aligned** box from min/max of the two corners in the chosen CRS.
- **A4.** **`minFuelAtArrival`** is a non-composed attribute on the root.
- **A5 — FCO and area collaborators.** `FlightControlOperator` and `AirControlAreaCollaborator` each have unique **`collaboratorId`**, **`userId`** (→ **`User.userId`**), **`position`**, and **`airControlAreaId`** referencing the **same aggregate’s** `AirControlArea` (by id). Former FCO “designation” is represented as **`position`** for a uniform shape.

### 3.4 AircraftModel

- **AM1.** `AircraftModel` is the root. **`modelID`** is globally unique.
- **AM2.** **`manufacturerId`** references **`Manufacturer`**. **`type`** is **`AircraftType`**.
- **AM3.** **`certifiedEngineIds`** is a list of **`EngineModel.engineModelId`** values (each reference valid).
- **AM4.** **`maxPassengerSeats`** is the catalog **maximum** passenger seat count for that model (US070). For **`CARGO`** it may be **0**; **`PASSENGER`** / **`MIXED`** use the limit implied by the backlog.

### 3.5 EngineModel

- **E1.** `EngineModel` is the root. **`engineModelId`** is globally unique.
- **E2.** **`manufacturerId`** references **`Manufacturer`**. **`type`** is **`EngineType`**.

### 3.6 Airport

- **AP1.** `Airport` is the root. **`iataCode`** and **`icaoCode`** are each globally unique.
- **AP2.** **`coordinates`** composes exactly one **`AirportCoordinates`** value object.
- **AP3.** **`airControlAreaId`** and **`countryId`** are string references only. **Business rule (PO):** an airport belongs to **exactly one** control area; its point must lie **strictly inside** that area’s rectangle — validate outside this aggregate’s single transaction.

### 3.7 User Identity

- **U1.** `User` is the root. **`userId`** and **`email`** are globally unique.
- **U2.** **`name`**, **`phone`**, **`securityClearanceExpiry`**, **`skillsAssessmentDate`** are attributes of the root only (no duplicate profile value object elsewhere).

### 3.8 Air Transport Company

- **ATC1.** `AirTransportCompany` is the root. **`iataCode`** and **`icaoCode`** are globally unique. **`countryId`** references **`Country`**.
- **ATC2.** The root composes zero or more **`AirTransportCompanyCollaborator`** (**ATCC**) entities via **`companyCollaborators`**.
- **ATC3 — ATCC.** Each collaborator has unique **`collaboratorId`**, **`userId`** (→ **`User.userId`**), and **`position`**.

### 3.9 Pilot

- **P1.** `Pilot` is the root. **`collaboratorId`** is globally unique.
- **P2.** **`userId`** → **`User.userId`**. **`position`** is role-specific. **`companyId`** → **`AirTransportCompany`**.
- **P3.** **`status`** is **`PilotStatus`**. **`certifiedAircraftModelIds`** lists **`AircraftModel.modelID`** values (US075 alignment).

### 3.10 Aircraft

- **AC1.** `Aircraft` is the root. **`aircraftId`** and **`registration`** are globally unique.
- **AC2.** **`companyId`**, **`modelId`**, **`countryId`** reference the aggregates in §2.
- **AC3.** **`cabinConfiguration`** maps **`SeatClass`** to counts. **`operationalStatus`** is **`OperationalStatus`**. **`flightCrewCount`** is an integer attribute.
- **AC4.** The **sum** of seat counts in **`cabinConfiguration`** must be **≤** **`AircraftModel.maxPassengerSeats`** for the referenced **`modelId`** (US070; cross-aggregate—enforce via catalog lookup in application service or factory).

### 3.11 Flight route

- **FR1.** `FlightRoute` is the root. **`routeName`** is globally unique.
- **FR2.** **`companyId`**, **`departureAirportId`**, **`arrivalAirportId`** reference §2. **`status`** is **`RouteStatus`**.
- **FR3 — Not owning plans.** **`FlightRoute`** does **not** aggregate **`FlightPlan`**. **`Flight`** carries **`routeId`**; plans are separate roots (forum / PO clarification vs US080 misread).

### 3.12 Flight

- **F1.** `Flight` is the root. **`flightDesignator`** is globally unique.
- **F2.** **`companyId`**, **`routeId`**, **`aircraftId`** reference §2. **`type`** is **`FlightType`**. Schedule/load attributes are as in `DM.puml`.
- **F3 — Departure slots.** The root composes **one or more** **`DepartureSlot`** value objects (**`dayOfWeek`**: **`DayOfWeek`**, **`departureTime`**).
- **F4 — Flight plans.** **`flightPlanIds`** lists **`FlightPlan.planId`** values. **Cross-aggregate:** **at most one** referenced plan may be **`VALIDATED`** for the same **`flightDesignator`** at a time; **`FlightPlan.flightDesignator`** must **align** with **`Flight.flightDesignator`** for traceability. Do **not** model a second diagram edge **`FlightPlan` → `Flight`** for that correlation.
- **F5 — DDD shape of plan.** Backlog “value object” wording for a plan does not change the model: **`FlightPlan`** is an **entity / aggregate root** because it has **`planId`** and a lifecycle (draft → validated, resubmissions). Immutability-by-version may still apply **inside** the **`FlightPlan`** aggregate.

### 3.13 Flight plan

- **FP1.** `FlightPlan` is the root. **`planId`** is globally unique.
- **FP2.** **`flightDesignator`** correlates with **`Flight.flightDesignator`** (see **F4**). **`fuelLoad`**, **`status`** (**`PlanStatus`**), **`pilotId`** (→ **`Pilot.collaboratorId`**), and **`simulationResult`** are root attributes.
- **FP3 — Pilot reference.** **`pilotId`** must reference a **`Pilot`** root by **`collaboratorId`**, not a non-root entity of another aggregate.

### 3.14 Weather data

- **W1.** `WeatherData` is the root. **`airControlAreaId`** references **`AirControlArea`**. Other attributes are as in `DM.puml`.
- **W2.** The root composes exactly one **`WeatherPerson`** (**`observer`**): **`designation`**, **`userId`** (→ **`User.userId`**). Prefer **domain behavior** on this aggregate so **`WeatherPerson`** is not only a data bag.

---

## 4. Related documentation

- Scenarios and narrative consistency: [`US011 readme`](../us_011/readme.md).
