# US010 - Domain Model Invariants

This document lists the main invariants associated with the current domain model (`puml/DM.puml`).

## Backoffice & Configuration Context

### AircraftModel

- `modelID` is unique.
- An aircraft model must have at least one certified engine model.
- Certified engine type must be compatible with the model motorization.

### EngineModel

- Combination `(name, maker)` is unique.

### Airport

- `iataCode` and `icaoCode` are globally unique.
- An airport belongs to exactly one `AirControlArea`.

## Airline Operations Context

### AirTransportCompany

- `iataCode` and `icaoCode` are unique.

### FlightRoute

- `routeName` is unique.
- A route cannot be deactivated if there are planned flights after the deactivation date.

### FleetAircraft

- `registration` is unique.
- Total seats cannot exceed model capacity.
- Retired aircraft cannot be used for new flight plans.

### Pilot

- A pilot is a system user.
- A pilot is certified for one or more aircraft models.
- A pilot cannot be made inactive while assigned to flight plans.

## Flight Management & Simulation Context

### FlightPlan

- Pilot must belong to the route company.
- Status starts as `Draft` and changes to `Validated` only after successful validation.

### Leg

- Each leg has exactly one departure and one arrival airport.
- Fuel load must be strictly positive.
- For leg `n` and `n+1`, arrival airport/time of `n` must match and precede departure airport/time of `n+1`.

### Segment

- Segment start and end coordinates must be different.
- Numeric values (altitudes, widths, wind speed) must be positive.
