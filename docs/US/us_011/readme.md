# US011 - Aggregate Justification

This document illustrates the core responsibilities of the primary AISafe aggregates through representative scenarios, demonstrating how Aggregate Roots enforce critical business invariants.

### 1. Aggregate: User
- **Scenario:**
- **Diagram:**
- **Explanation:**

### 2. Aggregate: Flight
- **Scenario:**
- **Invariant:**
- **Diagram:**
- **Explanation:**

### 3. Aggregate: Aircraft
- **Scenario:** 
- **Invariant:** 
- **Diagram:** 
- **Explanation:** 

### 4. Aggregate: FlightPlan
- **Scenario:**
- **Invariant:**
- **Diagram:**
- **Explanation:**

### 5. Aggregate: FlightRoute
- **Scenario:**
- **Invariant:**
- **Diagram:**
- **Explanation:**

### 6. Aggregate: Pilot
- **Scenario:**
- **Invariant:**
- **Diagram:**
- **Explanation:**

### 7. Aggregate: AircraftModel

- **Scenario:** Creating a new Aircraft Model with its technical specifications.
- **Invariant:** An Aircraft Model must have at least one certified engine model associated with it (engines.size() >= 1).
- **Diagram:** ![AircraftModel](svg\AircraftModel.svg)
- **Explanation:** The AircraftModel root ensures the entity is never "motorless" by validating the engine list during creation.

### 8. Aggregate: EngineModel

- **Scenario:** Registering a new **Engine Model** with **`engineModelId`**, **`name`**, **`manufacturerId`**, and **`type`**.
- **Invariant:** **`manufacturerId`** is required and references **`Manufacturer`**. **`engineModelId`** is globally unique. **`name`** is required for catalog identity. **`type`** is **`EngineType`** (US010 **EngineModel** aggregate).
- **Diagram:** ![EngineModel](svg\EngineModel.svg)
- **Explanation:** The **`EngineModel`** root is built from **`engineModelId`**, **`name`**, **`manufacturerId`**, and **`type`**. **`validate()`** enforces a present **`manufacturerId`**, a valid **`EngineType`** for **`type`**, and consistency of **`name`** and **`engineModelId`** before **`save`**. Repository persistence enforces uniqueness of **`engineModelId`**. **`AircraftModel.certifiedEngineIds`** stores only **`engineModelId`** values, keeping **EngineModel** a separate aggregate from **AircraftModel**.

### 9. Aggregate: Manufacturer
- **Scenario:**
- **Invariant:**
- **Diagram:**
- **Explanation:**

### 10. Aggregate: Country
- **Scenario:**  
- **Invariant:** 
- **Diagram:** 
- **Explanation:** 

### 11. Aggregate: AirTransportCompany
- **Scenario:**
- **Invariant:**
- **Diagram:**
- **Explanation:**

### 12. Aggregate: Airport
- **Scenario:**
- **Invariant:**
- **Diagram:**
- **Explanation:**

### 13. Aggregate: AirControlArea
- **Scenario:** 
- **Invariant:** 
- **Diagram:** 
- **Explanation:** 

### 14. Aggregate: WeatherData
- **Scenario:**
- **Invariant:**
- **Diagram:**
- **Explanation:** 
