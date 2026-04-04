# US011 - Aggregate Justification

This document illustrates the core responsibilities of the primary AISafe aggregates through representative scenarios, demonstrating how Aggregate Roots enforce critical business invariants.

### 1. Aggregate: User
- **Scenario:**
- **Diagram:**
- **Explanation:**

### 2. Aggregate: Flight

- **Scenario:** Scheduling a **Flight** with root attributes **`flightDesignator`**, **`companyId`**, **`type`**, **`routeId`**, **`departureDateTime`**, **`scheduledArrival`**, **`aircraftId`**, **`passengerCount`**, **`cargoWeight`**, **`flightPlanIds`**, and at least one composed **`DepartureSlot`** (each with **`dayOfWeek`** and **`departureTime`**).
- **Invariant:** **`departureSlots`** must be **non-empty** (diagram multiplicity `1..*` on the root). **`flightDesignator`** is globally unique. **`type`** is **`FlightType`**. **`companyId`**, **`routeId`**, and **`aircraftId`** reference **`AirTransportCompany`**, **`FlightRoute`**, and **`Aircraft`** by id (US010). **`flightPlanIds`** holds **`FlightPlan.planId`** values; **at most one** referenced plan may be **`VALIDATED`** for that **`flightDesignator`** at a time, enforced outside this aggregate in application services (US010).
- **Diagram:** ![Flight](svg\Flight.svg)
- **Explanation:** The **`Flight`** root is built with **`flightDesignator`**, **`companyId`**, **`type`**, **`routeId`**, **`departureDateTime`**, **`scheduledArrival`**, **`aircraftId`**, **`passengerCount`**, **`cargoWeight`**, **`flightPlanIds`**, and **`departureSlots`**. **`validate()`** rejects an empty slot list and inconsistent **`FlightType`** before **`save`**. Repository persistence enforces uniqueness of **`flightDesignator`**. **`DepartureSlot`** remains a value object inside the **Flight** boundary only.

### 3. Aggregate: Aircraft
- **Scenario:** 
- **Invariant:** 
- **Diagram:** 
- **Explanation:** 

### 4. Aggregate: FlightPlan
- **Scenario:** Creating and validating a new **Flight Plan** before simulation.
- **Invariant:** A **Flight Plan** must have an assigned active **`pilot`**, an active **`aircraft`**, and a **`fuel`** load that meets or exceeds the minimum required for the **`route`**.
- **Diagram:** ![FlightPlan](svg\FlightPlan.svg)
- **Explanation:** The **FlightPlan** aggregate root centralizes the validation of all mandatory resources (**`pilot, aircraft, and fuel`**), preventing the persistence of incomplete or unsafe flight configurations.

### 5. Aggregate: FlightRoute
- **Scenario:** Registering a new **Flight Route** with **`routeName`**, **`companyId`**, **`departureAirportId`**, and **`arrivalAirportId`**. 
- **Invariant:** **`routeName`** must be unique and follow the format of 2 letters (company initials) followed by up to 4 numbers. **`departureAirportId`** and **`arrivalAirportId`** must be distinct (an airport cannot be visited twice in the same route). The **`status`** is automatically initialized as **ACTIVE** upon creation.
- **Diagram:** ![FlightRoute](svg\FlightRoute.svg)
- **Explanation:** The **FlightRoute** aggregate root serves as the template for individual flights. While the entity's state includes **`routeName`**, **`companyId`**, **`status`**, **`departureAirportId`**, and **`arrivalAirportId`**, the creation process only requires the route identification and the associated airport/company IDs. The **`status`** is set to **ACTIVE** by the domain logic during instantiation to ensure the route is immediately available for flight planning . The **`validate()`** method enforces the strict naming convention and ensures geographic coherence (distinct airports). Following DDD, the aggregate only stores the **identities** of related entities (Airports and Company) to maintain decoupling between aggregates. Global uniqueness of the route name is guaranteed by the repository during persistence. 

### 6. Aggregate: Pilot
- **Scenario:**
- **Invariant:**
- **Diagram:**
- **Explanation:**

### 7. Aggregate: AircraftModel

- **Scenario:** Creating a new **Aircraft Model** with its technical specifications.
- **Invariant:** An Aircraft Model must have at least one certified engine model associated with it (engines.size() >= 1).
- **Diagram:** ![AircraftModel](svg\AircraftModel.svg)
- **Explanation:** The AircraftModel root ensures the entity is never "motorless" by validating the engine list during creation.

### 8. Aggregate: EngineModel

- **Scenario:** Registering a new **Engine Model** with **`engineModelId`**, **`name`**, **`manufacturerId`**, and **`type`**.
- **Invariant:** **`manufacturerId`** is required and references **`Manufacturer`**. **`engineModelId`** is globally unique. **`name`** is required for catalog identity. **`type`** is **`EngineType`** (US010 **EngineModel** aggregate).
- **Diagram:** ![EngineModel](svg\EngineModel.svg)
- **Explanation:** The **`EngineModel`** root is built from **`engineModelId`**, **`name`**, **`manufacturerId`**, and **`type`**. **`validate()`** enforces a present **`manufacturerId`**, a valid **`EngineType`** for **`type`**, and consistency of **`name`** and **`engineModelId`** before **`save`**. Repository persistence enforces uniqueness of **`engineModelId`**. **`AircraftModel.certifiedEngineIds`** stores only **`engineModelId`** values, keeping **EngineModel** a separate aggregate from **AircraftModel**.

### 9. Aggregate: Manufacturer

- **Scenario:** Registering a new **Manufacturer** with **`manufacturerId`**, **`name`**, and **`countryId`**.
- **Invariant:** **`manufacturerId`** is globally unique. **`name`** and **`countryId`** are required (**`countryId`** references **Country**, US010).
- **Diagram:** ![Manufacturer](svg\Manufacturer.svg)
- **Explanation:** The **Manufacturer** root is built from **`manufacturerId`**, **`name`**, and **`countryId`**. **`validate()`** runs before **`save`**. The controller uses **`existsByManufacturerId`** to reject duplicates (**`errorDuplicateManufacturerId`**); persistence enforces uniqueness of **`manufacturerId`** as well. **`AircraftModel`** and **`EngineModel`** store only **`manufacturerId`**; this aggregate supplies **name** and **country** for both catalog types.

### 10. Aggregate: Country
- **Scenario:** Registering a new **Country** with **`isoCode`** and **`name`**. 
- **Invariant:** **`isoCode`** must be globally unique (as per the domain model <<unique>>) and serves as the primary identifier. **`name`** is mandatory for geographic identity.              
- **Diagram:**     
- ![Country](svg/Country.svg)   
- **Explanation:** The **`Country`** aggregate root is defined by its **`isoCode`** and **`name`**. The **`validate()`** method ensures that both fields are properly formatted and present before the object is created. Persistence in the repository enforces the global uniqueness of the **`isoCode`**. This design is critical for the system's integrity because the **`isoCode`** is used as a cross-aggregate reference (via **`countryId`**) by multiple other aggregates, such as **Manufacturer**, **Airport**, **AirTransportCompany**, and **Aircraft**, ensuring consistent geographic data across the entire AISafe platform.


### 11. Aggregate: AirTransportCompany
- **Scenario:**
- **Invariant:**
- **Diagram:**
- **Explanation:**

### 12. Aggregate: Airport

- **Scenario:** Creating a new **Airport** with **`name`**, **`town`**, **`iataCode`**, **`icaoCode`**, **`AirportCoordinates`** (latitude/longitude), **`altitude`**, **`airControlAreaId`**, and **`countryId`**.
- **Invariant:** The airport is linked to **exactly one** air control area via **`airControlAreaId`** (single mandatory reference, US010). **`iataCode`** and **`icaoCode`** are each **globally unique**. Coordinates must lie **inside** that area’s boundary (domain/application rule aligned with US010).
- **Diagram:** ![Airport](svg\Airport.svg)
- **Explanation:** The **Airport** root composes **`AirportCoordinates`** (lat/long) and holds **`altitude`** so location and elevation stay under one consistency boundary. **`validate()`** runs before **`save`** (one **`airControlAreaId`**, codes, containment policy). **`airportCodesInUse`** rejects duplicate **IATA/ICAO**; the repository enforces **unique** codes at persistence. **AirControlArea** and **Country** are referenced only by **id** (US010).

### 13. Aggregate: AirControlArea
- **Scenario:** Defining a **new controlled airspace** with specific safety thresholds.
- **Invariant:** An Air Control Area must define a valid **`geographic boundary`** and a minimum fuel safety margin (**`minFuelAtArrival`**) that all flights entering the area must respect. 
- **Diagram:** ![AirControlArea](svg\AirControlArea.svg)
- **Explanation:** The **AirControlArea** aggregate is the consistency boundary for regional airspace management. It encapsulates the **`geographic limits`**, the assigned **`FlightControlOperators`**, and the specific **`AirControlAreaCollaborators`**. By grouping these, the system ensures that any change in the area's safety rules or boundaries is immediately and consistently applied to all operators and collaborators assigned to that specific sector.

### 14. Aggregate: WeatherData
- **Scenario:** Registering or importing **Weather Data** with **`airControlAreaId`**, **`observationDate`**, **`dataSourceId`**, **`windDirectionDegrees`**, and **`windSpeedMetersPerSecond`**.
- **Invariant:** The **`airControlAreaId`** is mandatory and must reference an existing area. The combination of **`airControlAreaId`**, **`observationDate`**, and **`dataSourceId`** must be unique to prevent conflicting data from the same source at the same location and time. The **`windDirectionDegrees`** and **`windSpeedMetersPerSecond`** values must be positive and respect physical limits for simulation.
- **Diagram:** ![WeatherData](svg\WeatherData.svg)
- **Explanation:** The **WeatherData** aggregate root centralizes the atmospheric conditions necessary for realistic flight simulation. The **`validate()`** method ensures that each record is correctly linked to an **AirControlArea** by identity and that the physical wind parameters (direction and speed) are coherent for aircraft physics calculations, such as lift and drag. Following DDD principles, the aggregate maintains decoupling by storing only the IDs of the air control area (**`airControlAreaId`**) and the data source (**`dataSourceId`**), allowing the system to aggregate information from multiple external providers for better accuracy. This structure is fundamental for the weather service to provide reliable data for flight plan verification and the detection of safety violations.
