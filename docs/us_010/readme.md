# US010 - Domain Model Notes

This document summarizes the invariants and modeling decisions reflected in `puml/DM.puml`. If this text and the diagram disagree, **the diagram is authoritative** until both are reconciled.

## Artifacts

- **Class diagram (source):** [`puml/DM.puml`](puml/DM.puml)  
- **Exported views:** any SVGs or images generated from that PlantUML (e.g. for reviews or `US011`).

## Modeling Scope

- The model is requirements-first and focuses on concepts explicitly needed by the backlog and domain description.
- Forum clarifications were applied only when they add business meaning.
- `Leg` and `Segment` were intentionally omitted from the core DDD model, following customer guidance.
- **Simulation / validation output** on a flight plan is modeled as a simple attribute **`simulationResult : String`** on **`FlightPlan`** (e.g. path, summary code, or serialized outcome—refine type when persistence format is fixed). There is **no** separate simulation execution aggregate in the diagram.

## Aggregate Design Decisions

- **One aggregate root** per `<<Aggregate>>` package in `DM.puml`.
- **Cross-aggregate references** use **identity** (`*Id`, unique business keys), not deep object graphs.
- **Composition** (`*--`) marks parts whose lifecycle is owned by that root; **dependency** (`..>`) marks references by id or associations across boundaries.

## Core Invariants by Aggregate

### AircraftModel Aggregate

- `modelID` is unique.
- An aircraft model has **one or more** certified engines (`CertifiedEngine`).
- Each certified engine references an existing **`EngineModel`** via **`engineModelId`**.

### EngineModel Aggregate

- Engine model identity is unique by business key (e.g. name + manufacturer), as captured on the root.

### Airspace Configuration Aggregate

- **`AirControlArea`** is the aggregate root: **`areaCode`** is unique; it owns polygon and **`minFuelAtArrival`** (and related airspace rules).
- **`Airport`** is a **child entity** of this aggregate (composition from **`AirControlArea`**).
- **`Airport.iataCode`** and **`Airport.icaoCode`** are globally unique in the model.
- **`FlightRoute`** still references endpoints by **`departureAirportId`** / **`arrivalAirportId`** (**`AirportId`**): other aggregates refer to airports **by id**, without embedding the airspace aggregate.

### Country Aggregate

- **`Country`** is the root; used as a **reference target** for “located in” / “registered in” style links (e.g. **`Airport`**, **`Aircraft`**, **`AirTransportCompany`** → **`Country`**), as shown in `DM.puml`.

### User Identity Aggregate

- **`User`** is the root; **`email`** is unique.
- The diagram also shows **`User`** associated with **`Pilot`**, **`FlightControlOperator`**, **`Collaborator`**, and **`WeatherPerson`** (see relationships at the bottom of `DM.puml`); align role boundaries with your access-control design when you harden the model.

### AirTransportCompany Aggregate

- **`AirTransportCompany`** is the root; company **IATA/ICAO** codes are unique.
- **`Aircraft`** (fleet): **`registration`** unique; **`modelId`** references **`AircraftModel`**; operational and cabin attributes as on the diagram.
- **`Pilot`**: references **`UserId`** (identity in the user bounded context).
- **`CompanyCollaborator`**, **`FlightControlOperator`**, **`Collaborator`**: collaborator-style entities as modeled.
- **`FlightRoute`**: unique **`routeName`**; **`departureAirportId`** / **`arrivalAirportId`**.
- **`Flight`** → **`FlightRoute`** by **`routeId`**; **`Flight` 1..* `FlightPlan`**.
- **`FlightPlan`**: unique **`planId`**; links to **`aircraftId`**, **`pilotId`**; **`simulationResult`** as above; plan status and schedule fields per diagram.

### WeatherData Aggregate

- **`WeatherData`** is the root; always tied to an area via **`airControlAreaId`**.
- Observations can vary by place and height: **`observedAt`**, **`altitudeLayer`**, plus wind and **`timestamp`** as modeled.
- **`WeatherPerson`** appears in the aggregate as modeled; keep responsibilities consistent with your weather-ingestion use cases.

## Related Documentation

- Aggregate-level **scenarios and invariant narratives:** [`../us_011/readme.md`](../us_011/readme.md) (should stay consistent with this model).
