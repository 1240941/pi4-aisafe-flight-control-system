# US011 - Aggregate Justification

This document illustrates the core responsibilities of the primary AISafe aggregates through representative scenarios, demonstrating how Aggregate Roots enforce critical business invariants.

### 1. Aggregate: AircraftModel

- **Scenario:** Creating a new Aircraft Model with its technical specifications.
- **Invariant:** An Aircraft Model must have at least one certified engine model associated with it (engines.size() >= 1).
- **Diagram:** ![AircraftModel](svg\AircraftModel.svg)
- **Explanation:** The AircraftModel root ensures the entity is never "motorless" by validating the engine list during creation.

### 2. Aggregate: FleetAircraft
- **Scenario:** 
- **Invariant:** 
- **Diagram:** 
- **Explanation:**

### 3. Aggregate: FlightPlan
- **Scenario:**
- **Invariant:** 
- **Diagram:** 
- **Explanation:** 

### 4. Aggregate: AirTransportCompany
- **Scenario:** 
- **Invariant:** 
- **Diagram:** 
- **Explanation:** 

### 5. Aggregate: User
- **Scenario:** 
- **Invariant:** 
- **Diagram:**
- **Explanation:**

### 6. Aggregate: FlightRoute
- **Scenario:**
- **Invariant:**
- **Diagram:**
- **Explanation:** 

### 7. Aggregate: EngineModel
- **Scenario:**
- **Invariant:**
- **Diagram:**
- **Explanation:** 

### 8. Aggregate: Airport
- **Scenario:**
- **Invariant:**
- **Diagram:**
- **Explanation:** 

### 9. Aggregate: AirControlArea
- **Scenario:**
- **Invariant:**
- **Diagram:**
- **Explanation:** 

### 10. Aggregate: WeatherData
- **Scenario:**
- **Invariant:**
- **Diagram:**
- **Explanation:** 

### 11. Aggregate: Flight
- **Scenario:**
- **Invariant:**
- **Diagram:**
- **Explanation:** 











