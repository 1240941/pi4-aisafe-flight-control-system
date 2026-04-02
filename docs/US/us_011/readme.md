# US011 - Aggregate Justification

This document illustrates the core responsibilities of the primary AISafe aggregates through representative scenarios, demonstrating how Aggregate Roots enforce critical business invariants.

### 1. Aggregate: AircraftModel

- **Scenario:** Creating a new Aircraft Model with its technical specifications.
- **Invariant:** An Aircraft Model must have at least one certified engine model associated with it (engines.size() >= 1).
- **Diagram:** ![AircraftModel](svg\AircraftModel.svg)
- **Explanation:** The AircraftModel root ensures the entity is never "motorless" by validating the engine list during creation.

### 2. Aggregate: Country
- **Scenario:** Registering a new country in the system with a unique name. 
- **Invariant:** A Country must have a unique name.
- **Diagram:** ![Contry](svg\Country.svg)
- **Explanation:** The Country root ensures that no duplicate countries are created, maintaining a consistent reference for all aggregates that depend on it (Airports, Aircraft, Companies).

### 3. Aggregate: Air Control Area
- **Scenario:** Registering a new Air Control Area with a unique code and valid geographic boundaries.
- **Invariant:** An AirControlArea must have a unique area code, and its geographic boundaries must be valid.
- **Diagram:** ![AirControlArea](svg\AirControlArea.svg)
- **Explanation:** The AirControlArea root ensures no duplicate area codes exist and that the defined geographic extent is valid, maintaining consistency for all operations relying on airspace definitions.

### 4. Aggregate: AirTransportCompany
- **Scenario:** Registering a new Air Transport Company with unique codes. 
- **Invariant:** A company must have a unique IATA and ICAO code.
- **Diagram:** ![AirTransportCompany](svg\AirTransportCompany.svg)
- **Explanation:** The AirTransportCompany root ensures uniqueness of company codes during registration to prevent conflicts in the system.

### 5. Aggregate: User
- **Scenario:** Creating a new User with valid credentials and security requirements. 
- **Invariant:** A User must have a unique email from an approved domain, an active security clearance (not expired), and a valid skills assessment within the last 5 years.
- **Diagram:** ![User](svg\User.svg)
  - **Explanation:** The User root ensures only authorized and compliant users exist in the system by validating email domain, security clearance validity, and skills assessment during creation and updates.

### 6. Aggregate: EngineModel
- **Scenario:** Creating a new Engine Model with its type and associated manufacturer.
- **Invariant:** An Engine Model must always have a defined type and an associated manufacturer (type ≠ null ∧ manufacturerId ≠ null).
- **Diagram:** ![EngineModel](svg\EngineModel.svg)
- **Explanation:** The EngineModel root ensures the entity is always valid by requiring a defined engine type and manufacturer during creation.

### 7. Aggregate: Airport
- **Scenario:** Registering a new Airport within a specified Air Control Area with unique codes and valid location.
- **Invariant:** An Airport must have a unique ICAO and IATA code, valid geographic coordinates, an elevation value, and be associated with exactly one Air Control Area.
- **Diagram:** ![Airport](svg\Airport.svg)
- **Explanation:** The Airport root ensures the uniqueness of codes, validity of location and elevation, and that the airport is properly linked to a single Air Control Area, maintaining data integrity across the air transport system.

### 8. Aggregate: Manufacturer
- **Scenario:**
- **Invariant:**
- **Diagram:**
- **Explanation:** 

### 9. Aggregate: WeatherData
- **Scenario:**
- **Invariant:**
- **Diagram:**
- **Explanation:** 












