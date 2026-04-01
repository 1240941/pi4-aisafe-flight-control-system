# US010 - Domain Model Notes

This document summarizes the invariants and modeling decisions reflected in `puml/DM.puml`. If this text and the diagram disagree, **the diagram is authoritative** until both are reconciled.

## Artifacts

- **Class diagram (source):** [`puml/DM.puml`](puml/DM.puml) — packages are ordered **reference data → air control area → product models → airport → user → company operations → weather**, with a **cross-aggregate block** at the end; **left-to-right** layout and **orthogonal (straight-segment) lines** (`skinparam linetype ortho`). **Cross-aggregate** dependencies are **only between aggregate roots**; **entities and value objects** use **string ids** on the class with **no arrow** to a foreign aggregate. **Intra-aggregate** links (e.g. entity → its root, enum/VO usage) keep **labeled** edges where shown.
- **Rendered export (when regenerated from PlantUML):** [`puml/dm.svg`](puml/dm.svg).

## Modeling Scope

- The model is requirements-first and focuses on concepts explicitly needed by the backlog and domain description.
- Forum clarifications were applied only when they add business meaning.
- `Leg` and `Segment` were intentionally omitted from the core DDD model, following customer guidance.
- **Primitives on entities:** **`String`**, **`Double`**, **`Integer`**, and **calendar/clock instants as `String`** (e.g. ISO-8601) stay as **attributes**. They are **not** modeled as separate classes.
- **Enums** and **`<<Value Object>>`** types are those shown in `DM.puml` (e.g. **`AircraftType`**, **`EngineType`**, **`GeoCoordinates`**, **`AirportCoordinates`**, **`RectangularExtent`**, **`DepartureSlot`**, **`DayOfWeek`**, company/flight enums). **`AirportCoordinates`** mirrors lat/long like **`GeoCoordinates`** but stays **inside the Airport aggregate** to avoid a root-to-foreign-VO link across boundaries.
- **Simulation / validation output** on a flight plan is **`simulationResult : String`** on **`FlightPlan`**. There is **no** separate simulation execution aggregate in the diagram.

## Aggregate Design Decisions

- **One aggregate root** per `<<Aggregate>>` package in `DM.puml`.
- **Cross-aggregate references** use **string identities** (and associations by id), not deep object graphs.
- **Composition** (`*--`) marks parts whose lifecycle is owned by that root; **dependency** (`..>`) marks references by id or associations **within** an aggregate or **root–root** across aggregates. **Enums** and value types also have **labeled** dependencies where they clarify the model beyond attributes alone.
- **Between aggregates:** **only aggregate roots** may appear as the **source or target** of a cross-package association. No **entity** or **value object** may link (dependency or composition) to another aggregate’s **root** (or to its entities/VOs). Foreign references are **`String` ids** on the class only. **`Airport`** uses its own **`AirportCoordinates`** instead of **`GeoCoordinates`** from Air Control Area. **`User`** does not compose roles from other aggregates; **`Pilot`**, **`CompanyCollaborator`**, **`FlightControlOperator`**, **`Collaborator`**, and **`WeatherPerson`** hold **`userId`** with **no** diagram edge to **`User`**—that is **identity-only** coupling across boundaries (resolve **`User`** in the application layer when needed, e.g. **`UserRepository.findById(userId)`**). **`AircraftModel`** → **`EngineModel`** (roots) documents certified engine types; the root’s **`certifiedEngines`** / **`engineModelIds`** list is the in-aggregate representation (see `DM.puml`).

## Core Invariants by Aggregate

### Manufacturer Aggregate

- **`Manufacturer`** is the root; **`manufacturerId`** is unique; **`countryId`** → **`Country`**.
- **`AircraftModel`** and **`EngineModel`** (separate aggregates) both reference the same **`Manufacturer`** type by **`manufacturerId`**.

### AircraftModel Aggregate

- **`AircraftModel`** is the root; **`modelID`** is unique; **`manufacturerId`** → **`Manufacturer`** (cross-aggregate, root–root on the diagram); **`type`** is composed enum **`AircraftType`**.
- Certified engine types are modeled on the root as **`certifiedEngines: List<engineModelIds>`** (see `DM.puml`). The diagram adds **`AircraftModel`** → **`EngineModel`** (root–root, edge label **`certifiedEngines (engineModelIds)`**) so the cross-boundary intent is visible **without** an entity-level arrow to **`EngineModel`**.

### EngineModel Aggregate

- **`EngineModel`** is the root; **`name`**, **`manufacturerId`** → **`Manufacturer`** (cross-aggregate), **`type`** (**`EngineType`**).

### Air Control Area Aggregate

- **Purpose (requirements):** A **subarea** of controlled airspace (spec §3: partition for scalability and per-area coordination; flights may cross several). Tied to **US050** (unique **`areaCode`**, valid geographic extent), **US052** (airport in exactly one area), **US041** / **US043** (weather per area), and **§3.1.4** (minimum fuel at destination tied to that airport’s area).
- **Boundary format (PO clarification):** In reality an air control area is a **polygon**; for this project it is simplified to a **rectangle**, modeled in `DM.puml` as **`RectangularExtent`**: two **`GeoCoordinates`** **`cornerOne`** and **`cornerTwo`** (**opposite corners** of the rectangle, each composed by the VO). **`AirControlArea`** composes exactly one **`RectangularExtent`** as **`geographicExtent`**. In code, treat the extent as the **axis-aligned bounding box** implied by those corners (min/max latitude and min/max longitude from the two points, in your chosen CRS)—unless you later adopt a rotated rectangle, which would need extra rules.
- **Validation (PO clarification):** (a) **Two different air control areas must not overlap** (register/update must reject overlaps). (b) An **airport’s coordinates must lie strictly inside** the geographic boundary of its associated **`AirControlArea`** (not outside; treat boundary as you define “strictly inside” vs on-edge in implementation). (c) **Many airports** may reference the **same** area.
- **`AirControlArea`** is the root: **`areaCode`** unique; **`geographicExtent`**: **`RectangularExtent`**; **`minFuelAtArrival`**: **`Double`** (align with flight-plan testing / **§3.1.4**).
- **Invariant (geometry):** **`cornerOne`** and **`cornerTwo`** must be **distinct** and use **valid** coordinates; they must **not collapse** to a degenerate rectangle (e.g. same lat and lon pair). On persist, enforce **non-overlap** with existing areas and (when linking airports) **strict containment** of each airport point inside that axis-aligned box.
- **References:** many **`Airport`** instances may point to the **same** **`AirControlArea`**; **`WeatherData`** references an area by **`airControlAreaId`** (**US041**, **US043**).

### Airport Aggregate

- **`Airport`** is its own aggregate root: **`coordinates`** is composed **`AirportCoordinates`** (**`latitude`** / **`longitude`**), not a reference to **`GeoCoordinates`** from another aggregate; **`airControlAreaId`** → **`AirControlArea`** (root–root on the diagram): **exactly one** area per airport; **many** airports may share the **same** area (**PO**). When assigning or changing **`airControlAreaId`**, validate that the airport point falls **strictly inside** that area’s rectangle (**PO**). IATA/ICAO codes are unique **`String`** values; the diagram also shows **`Airport`** → **`Country`** (**`located in`**).
- **Inbound references:** other aggregates (e.g. **`FlightRoute`** in the Air Transport Company aggregate) refer to **`Airport`** **only** by **`String`** ids (**`departureAirportId`**, **`arrivalAirportId`**), with **no** entity-to-**`Airport`** arrow.

### Country Aggregate

- **`Country`** is the root. On the diagram, **`Airport`**, **`AirTransportCompany`**, and **`Manufacturer`** (roots) link to **`Country`** where country placement applies. **`Aircraft`** carries **`countryId`** (**`String`**, registration country) **without** a cross-aggregate arrow to **`Country`**.

### User Identity Aggregate

- **`User`** is the root; **`email`** is unique; other fields as on the diagram (**`String`** dates where shown).
- **`Pilot`**, **`CompanyCollaborator`**, **`FlightControlOperator`**, **`Collaborator`**, and **`WeatherPerson`** (in other aggregates) store **`userId`** (**`String`**) for **identity only**—there is **no** UML dependency to **`User`**, by the same cross-aggregate rule. That is **appropriate for DDD**: aggregates reference each other by **id**, not by navigable object graphs. **`User`** does not compose those roles across boundaries; enforce clearance, deactivation, and orphan **`userId`** values in **application services** or **domain policies** when you harden the model.

### AirTransportCompany Aggregate

- **`AirTransportCompany`** is the root; company **IATA/ICAO** codes are unique.
- **`Aircraft`** (fleet): **`registration`** unique; **`modelId`** (**`String`**, **`AircraftModel`**) and **`countryId`** (**`String`**, **`Country`**) with **no** cross-aggregate arrows to those roots. **`cabinConfiguration`** is **`Map<SeatClass, Integer>`**; **`flightCrewCount`** is **`Integer`**; **`operationalStatus`** is enum **`OperationalStatus`**.
- **`Pilot`**: **`pilotId`** / **`userId`** as **`String`**; **`status`** enum **`PilotStatus`**; **`certifications`** as **`List<String>`** (e.g. aircraft model ids).
- **`CompanyCollaborator`**, **`FlightControlOperator`**, **`Collaborator`**: collaborator-style entities; **`CompanyCollaborator`**, **`FlightControlOperator`**, and **`Collaborator`** include **`userId`** (**`String`**) like **`Pilot`**, without a diagram link to **`User`**.
- **`FlightRoute`**: unique **`routeName`**; **`status`** enum **`RouteStatus`**; **`departureAirportId`** / **`arrivalAirportId`** (**`String`**, **`Airport`**) without a cross-aggregate arrow to **`Airport`**.
- **`Flight`**: **`type`** enum **`FlightType`**; **`1..*`** composed **`DepartureSlot`** value objects (**`DayOfWeek`** + hour/minute **`Integer`**) for recurring departure times—no separate “schedule” aggregate object; **`routeId`** as **`String`**.
- **`FlightPlan`**: unique **`planId`**; **`departureDateTime`** / **`scheduledArrival`** as **`String`**; **`status`** enum **`PlanStatus`**; **`aircraftId`** / **`pilotId`** as **`String`**; **`simulationResult`** as above. On the diagram, **`FlightPlan`** → **`Flight`** is **intra-aggregate** (labeled **`flightDesignator`** on the edge—the plan ties to a flight; align the attribute name with your API if you standardize on **`flightDesignator`** vs a separate FK name).

### WeatherData Aggregate

- **Modeled attributes (backlog / spec only):** **`WeatherData`** keeps only what **US041**, **US042**, **US043**, and **§3.2** give grounds for—no extra audit ids, altitude layers, or optional sample coordinates. Persistence may still use a **technical primary key** outside this conceptual model if the ORM needs one.
- **`airControlAreaId`** (**`String`** → **`AirControlArea`**): **US041** (weather for a **specific** air control area), **US043** (consult by area).
- **`observationDate`** (**`String`**, e.g. ISO-8601 date): **US043** (consult **in a given day** and in a specific area).
- **`dataSourceId`** (**`String`**): **US042** (data from **multiple** external weather service **providers**; distinguish source per record).
- **`windDirectionDegrees`** / **`windSpeedMetersPerSecond`** (**`Double`**): **§3.2** (*Segments*): wind **direction (angle relative to North)** and **speed (m/s)**.
- **`WeatherPerson`**: **`designation`**; **`userId`** (**`String`**, **`User`**) for an authenticated **Weather Person** per **US030**/**US044**, with **no** cross-aggregate arrow to **`User`**.

## Related Documentation

- Aggregate-level **scenarios and invariant narratives:** [`../us_011/readme.md`](../us_011/readme.md) (should stay consistent with this model).
