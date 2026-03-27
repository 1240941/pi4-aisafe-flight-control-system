# US010 - Domain Model Notes

This document summarizes the invariants and modeling decisions reflected in `puml/DM.puml`.

## Modeling Scope

- The model is requirements-first and focuses on concepts explicitly needed by the backlog and domain description.
- Forum clarifications were applied only when they add business meaning.
- `Leg` and `Segment` were intentionally removed from the core DDD model, following customer guidance.
- Simulation remains represented in the domain because the system must send inputs and receive/store results.

## Aggregate Design Decisions

- One aggregate root per aggregate box in `DM.puml`.
- Cross-aggregate references use identity (IDs), not deep object traversal.
- Related data with common lifecycle/invariants is grouped in the same aggregate.

## Core Invariants by Aggregate

### AircraftModel Aggregate

- `modelID` is unique.
- An aircraft model has one or more certified engine references.
- Certified engine references must point to existing `EngineModel` entries.

### EngineModel Aggregate

- Engine model identity is unique by business key (name/manufacturer).

### Airspace Configuration Aggregate

- `AirControlArea.areaCode` is unique.
- Each airport belongs to exactly one `AirControlArea` aggregate instance.
- `Airport.iataCode` and `Airport.icaoCode` are globally unique.

### User Identity Aggregate

- `User.email` is unique.
- User roles are part of the same user aggregate and govern system access.

### AirTransportCompany Aggregate

- Company IATA/ICAO codes are unique.
- `FleetAircraft.registration` is unique.
- A route is owned by a company and identified by a unique route name (e.g., `TP123`).
- Route endpoints are airport identities (`departureAirportId`, `arrivalAirportId`).
- `Route 1:N Flight` and `Flight 1:N FlightPlan`.

### SimulationExecution Aggregate

- A simulation request has at most one produced report in the aggregate lifecycle.
- Simulation report stores validation result and safety violations.
- Report data is persisted for traceability.

### WeatherData Aggregate

- Weather data is always associated with an air control area (`airControlAreaId`).
- Weather can vary by location and altitude (`observedAt`, `altitudeLayer`).
