# US010 — Domain invariants (AISafe)

This document states **business and structural invariants** for the US010 domain model. The authoritative structural source is [`puml/DM.puml`](puml/DM.puml). A rendered diagram (when regenerated): [`svg/DM.svg`](svg/DM.svg). If this text and the diagram disagree, **reconcile them**; treat the diagram as the structural baseline until the text is updated.

---

## 1. Global invariants

**G1 - Aggregate boundary.** Each `<<Aggregate>>` package has **exactly one** `<<Aggregate Root>>`. Non-root types (`<<Entity>>`, `<<Value Object>>`, enums) live inside that boundary unless stated otherwise.

**G2 - Composition vs identity.** Composition (`*--`) appears **only inside** one aggregate. Any link across aggregates is by **id** (`String` or `List<String>`) on the holding type. Lifecycle is **not** shared across those references.

**G3 - Diagram dependencies (`..>`).** Dependencies at the end of `DM.puml` document **which id attribute** refers to which type. They are **reference-by-identity**, not composition. They do **not** mean one aggregate contains another.

**G4 - Collaborator identity.** Collaborator profiles use business identity from `User` (not technical ids), plus role-specific business attributes.

**G5 - Enums.** Enums are used **only as attribute types**. They are **not** linked with composition or cross-aggregate dependencies in the diagram.

**G6 - Cross-aggregate consistency.** Invariants that span aggregates (for example, validated flight plans, airport-in-area checks) are enforced in **application services** and/or via **domain events**, not by hiding foreign aggregates inside a single root.

---

## 2. Cross-aggregate references (id targets)

Each row is: **holder.attribute** → **target identity** (conceptual foreign key).

| Holder | Attribute | Target |
|--------|-----------|--------|
| `Airport` | `airControlAreaId` | `AirControlArea.areaCode` (as id) |
| `Airport` | `countryId` | `Country.isoCode` (as id) |
| `Manufacturer` | `countryId` | `Country.isoCode` (as id) |
| `AirTransportCompany` | `countryId` | `Country.isoCode` (as id) |
| `AircraftModel` | `manufacturerName` | `Manufacturer.name` |
| `AircraftModel` | `certifiedEngineNames[]` | `EngineModel.name` |
| `EngineModel` | `manufacturerName` | `Manufacturer.name` |
| `Aircraft` | `companyId` | `AirTransportCompany` (by company id as implemented) |
| `Aircraft` | `modelName` | `AircraftModel.modelName` |
| `Aircraft` | `engineModelName` | `EngineModel.name` |
| `Aircraft` | `countryId` | `Country.isoCode` (as id) |
| `Pilot` | `companyId` | `AirTransportCompany` (by company id as implemented) |
| `FlightRoute` | `companyId` | `AirTransportCompany` |
| `FlightRoute` | `departureAirportId` / `arrivalAirportId` | `Airport` (by airport id as implemented) |
| `Flight` | `companyId` | `AirTransportCompany` |
| `Flight` | `routeId` | `FlightRoute.routeId` (value object id) |
| `Flight` | `aircraftRegistration` | `Aircraft.registration` |
| `Flight` | `flightPlanRefs[]` | `FlightPlan` |
| `Flight` | `currentValidatedPlanRef` | `FlightPlan` |
| `FlightPlan` | `pilotEmail` | `Pilot.email` |
| `FlightPlan` | `routeId` | `FlightRoute.routeId` (value object id) |
| `FlightPlan` | `weatherDataRefs[]` | `WeatherData` |
| `FlightControlOperator` / `AirControlAreaCollaborator` | `airControlAreaId` | `AirControlArea.areaCode` (as id) |
| `WeatherData` | `airControlAreaId` | `AirControlArea.areaCode` (as id) |
| `WeatherData` | `observerEmail` | `WeatherPerson.email` |

---

## 3. Invariants by aggregate

### 3.1 Country

- **C1.** `Country` is the root. **`isoCode`** is globally unique; it is the natural key used wherever **`countryId`** appears.

### 3.2 Manufacturer

- **M1.** `Manufacturer` is the root. **`name`** is globally unique and is the aggregate identifier.
- **M2.** **`countryId`** references **`Country`**.

### 3.3 Air Control Area

- **A1.** `AirControlArea` is the root. **`areaCode`** is globally unique.
- **A2.** **`geographicExtent`** composes exactly one **`RectangularExtent`** (value object).
- **A3 - Rectangle.** `RectangularExtent` composes two **`GeoCoordinates`**: **`cornerOne`**, **`cornerTwo`**. Corners must be **distinct**, lat/long valid, and define a **non-degenerate** rectangle. For the product simplification, the extent is the **axis-aligned** box from min/max of the two corners in the chosen CRS.
- **A4.** **`minFuelAtArrival`** is a non-composed attribute on the root.
- **A5 - FCO and area collaborators.** `FlightControlOperator` and `AirControlAreaCollaborator` are user subtypes (in `User` aggregate) with base `email` identity, `position`, and `airControlAreaId` referencing `AirControlArea` (by id).

### 3.4 AircraftModel

- **AM1.** `AircraftModel` uses business identity; **`modelName`** is unique.
- **AM2.** **`manufacturerName`** references **`Manufacturer.name`**. **`type`** is **`AircraftType`**.
- **AM3.** **`certifiedEngineNames`** is a list of **`EngineModel.name`** values (each reference valid in its maker context).
- **AM4.** **`maxPassengerSeats`** is the catalog **maximum** passenger seat count for that model (US070). For **`CARGO`** it may be **0**; **`PASSENGER`** / **`MIXED`** use the limit implied by the backlog.

### 3.5 EngineModel

- **E1.** `EngineModel` uses business identity by **`name`** (unique).
- **E2.** **`manufacturerName`** is also unique in the current model.
- **E3.** **`manufacturerName`** references **`Manufacturer.name`**. **`type`** is **`EngineType`**.
- **E4.** Technical attributes **`power`**, **`fuelType`**, and **`efficiency`** are part of the catalog model.

### 3.6 Airport

- **AP1.** `Airport` is the root. **`iataCode`** and **`icaoCode`** are each globally unique.
- **AP2.** **`coordinates`** composes exactly one **`AirportCoordinates`** value object.
- **AP3.** **`airControlAreaId`** and **`countryId`** are string references only. **Business rule (PO):** an airport belongs to **exactly one** control area; its point must lie **strictly inside** that area’s rectangle - validate outside this aggregate’s single transaction.

### 3.7 User Identity

- **U1.** `User` is the root. **`email`** is globally unique and acts as business identifier.
- **U2.** **`name`**, **`phone`**, **`securityClearanceExpiry`**, **`skillsAssessmentDate`** are attributes of the root only (no duplicate profile value object elsewhere).
- **U3 - Type hierarchy in aggregate.** User types are modeled as inheritance under `User` (no role enum): `AdminUser`, `BackofficeOperatorUser`, `AirTransportCompanyCollaborator`, `Pilot`, `FlightControlOperator`, `AirControlAreaCollaborator`, `WeatherPerson`.
- **U4 - Type-specific attributes.** Each subtype may carry exclusive attributes while preserving base identity/profile rules from `User`.
- **U5 - User lifecycle.** **`status`** supports enable/disable behavior (`ACTIVE`/`INACTIVE`) for user and collaborator management use cases.

### 3.8 Air Transport Company

- **ATC1.** `AirTransportCompany` is the root. **`name`**, **`iataCode`**, and **`icaoCode`** are globally unique. **`countryId`** references **`Country`**.
- **ATC2.** `AirTransportCompany` keeps an explicit collaborator roster relation to `AirTransportCompanyCollaborator` entries from the `User` aggregate (linked by `companyId`).
- **ATC3 - ATCC.** `AirTransportCompanyCollaborator` is a `User` subtype with base **`email`**, **`position`**, and **`companyId`**.

### 3.9 Pilot profile (in User aggregate)

- **P1.** `Pilot` is a `User` subtype identified by inherited **`email`**.
- **P2.** **`email`** is inherited from `User`. **`position`** is role-specific. **`companyId`** → **`AirTransportCompany`**.
- **P3.** **`status`** is **`PilotStatus`**. **`certifiedAircraftModelIds`** lists **`AircraftModel.modelName`** values (US075 alignment).
- **P4 - Active uniqueness by user/company.** The pair **(`email`, `companyId`)** must be unique among **ACTIVE** pilots. A user may have historical inactive pilot records, but cannot have two active pilot entries in the same company.

### 3.10 Aircraft

- **AC1.** `Aircraft` is the root. **`registration`** is globally unique and acts as business identifier.
- **AC2.** **`companyId`**, **`modelName`**, **`engineModelName`**, **`countryId`** reference the aggregates in §2.
- **AC3.** **`cabinConfiguration`** maps **`SeatClass`** to counts. **`operationalStatus`** is **`OperationalStatus`**. **`flightCrewCount`** is an integer attribute.
- **AC4.** **`engineModelName`** stores the effective engine model used by the aircraft instance.
- **AC5.** **`manufactureYear`** supports fleet filtering by age.
- **AC6.** The **sum** of seat counts in **`cabinConfiguration`** must be **≤** **`AircraftModel.maxPassengerSeats`** for the referenced **`modelName`** (US070; cross-aggregate - enforce via catalog lookup in application service or factory).

### 3.11 Flight route

- **FR1.** `FlightRoute` is the root and composes exactly one **`RouteId`** value object as its identifier (**unique**).
- **FR2.** **`routeName`** is unique.
- **FR3.** **`companyId`**, **`departureAirportId`**, and **`arrivalAirportId`** (reference 2). **`status`** is **`RouteStatus`**.
- **FR4 - Not owning plans.** **`FlightRoute`** does **not** aggregate **`FlightPlan`**. **`Flight`** carries **`routeId`**; plans are separate roots (forum / PO clarification vs US080 misread).

### 3.12 Flight

- **F1.** `Flight` is the root. **`flightDesignator`** is globally unique.
- **F2.** **`companyId`**, **`routeId`** (value object id), **`aircraftRegistration`** reference §2. **`type`** is **`FlightType`**. Schedule/load attributes are as in `DM.puml`.
- **F3 - Departure slots.** The root composes **one or more** **`DepartureSlot`** value objects (**`dayOfWeek`**: **`DayOfWeek`**, **`departureTime`**).
- **F4 - Flight plans.** **`flightPlanRefs`** lists plan references and **`currentValidatedPlanRef`** points to the active validated plan for the flight instance. A flight execution requires **exactly one** validated referenced plan.
- **F5 - Correlation and consistency.** **`FlightPlan.flightDesignator`** must align with **`Flight.flightDesignator`**. **`FlightPlan.routeId`** must align with **`Flight.routeId`**. The assigned pilot and route/flight company must be consistent (pilot belongs to the same company).
- **F6 - DDD shape of plan.** Backlog “value object” wording for a plan does not change the model: `FlightPlan` remains a lifecycle-carrying root with draft/validation transitions and resubmissions.

### 3.13 Flight plan

- **FP1.** `FlightPlan` uses business references (no technical id field).
- **FP2.** **`flightDesignator`** correlates with **`Flight.flightDesignator`** and **`routeId`** (value object id) with **`Flight.routeId`** (see **F4/F5**). **`fuelLoad`**, **`status`** (**`PlanStatus`**), **`testStatus`** (**`PlanTestStatus`**), **`pilotEmail`** (→ **`Pilot.email`**), and **`simulationResult`** are root attributes.
- **FP3 - Pilot reference.** **`pilotEmail`** must reference a `Pilot` user subtype.
- **FP4 - Weather and test invalidation.** **`weatherDataRefs`** links weather snapshots used by the plan. Adding weather data after a previous test sets **`testStatus`** to **`VOIDED_BY_WEATHER`**.

### 3.14 Weather data

- **W1.** `WeatherData` is the root. **`airControlAreaId`** references **`AirControlArea`**. Other attributes are as in `DM.puml`.
- **W2.** `WeatherData` keeps **`observerEmail`** referencing a `WeatherPerson` user subtype (`User` aggregate).

---

## 4. Validation policy

- **V1.** Domain invariants are validated in constructors/factories.
- **V2.** Builder helpers (when present) only map/assemble data and do **not** enforce business validation.

---

## 5. Related documentation

- Scenarios and narrative consistency: [`US011 readme`](../us_011/readme.md).
