# US011 - Aggregate Justification

This document illustrates the core responsibilities of the primary AISafe aggregates through representative scenarios, demonstrating how Aggregate Roots enforce critical business invariants.

### 1. Aggregate: User
- **Scenario:** A **Backoffice Operator** registers a **User** via **`UserController.createUser`**, providing the root attributes **`userId`**, **`email`**, **`name`**, **`phone`**, **`securityClearanceExpiry`**, and **`skillsAssessmentDate`**. The controller queries the repository to ensure both **`userId`** and **`email`** are not already in use before invoking **`UserFactory.build`**.
- **Invariant:** **`userId`** and **`email`** must be globally unique. **`email`** must belong to one of the allowed domains. A **User** must have a valid **`securityClearanceExpiry`** date and a **`skillsAssessmentDate`** that complies with periodic assessment rules (e.g., within 5 years).
- **Diagram:** ![User](svg\User.svg)
- **Explanation:** The controller first calls **`existsByUserId(userId)`** and **`existsByEmail(email)`**. If either returns true, the flow stops with an error (e.g., errorDuplicateUser) and no factory build or save occurs - fail-fast at the edge. If both identifiers are unique, **`UserFactory.build`** constructs the aggregate root. The **`validate()`** method enforces in-aggregate rules (valid email domain, required attributes, and temporal validity of clearance and assessment dates). The **`save(user)`** operation persists the aggregate; the repository enforces unique constraints on **`userId`** and **`email`** as a final safeguard against race conditions. The **User** is modeled as its own aggregate to centralize identity and security-related information, allowing independent updates to credentials and compliance data without impacting other aggregates.

### 2. Aggregate: Flight

- **Scenario:** A **Backoffice Operator** schedules a **Flight** via **`FlightController.scheduleFlight`**, passing every root attribute: **`flightDesignator`**, **`companyId`**, **`type`**, **`routeId`**, **`departureDateTime`**, **`scheduledArrival`**, **`aircraftId`**, **`passengerCount`**, **`cargoWeight`**, **`flightPlanIds`**, and **`departureSlots`** (a non-empty collection of value objects, each with **`dayOfWeek`** and **`departureTime`**). The controller queries the repository to ensure **`flightDesignator`** is not already in use before **`FlightFactory.build`** runs.
- **Invariant:** **`departureSlots`** must be **non-empty** (multiplicity `1..*` on the root in US010). Each slot carries **`dayOfWeek`** (**`DayOfWeek`**) and **`departureTime`**. **`flightDesignator`** is **globally unique** in the system. **`type`** is **`FlightType`**. **`companyId`**, **`routeId`**, and **`aircraftId`** reference **`AirTransportCompany`**, **`FlightRoute`**, and **`Aircraft`** by id only (US010). **`flightPlanIds`** lists **`FlightPlan.planId`** values; **at most one** plan referenced for that **`flightDesignator`** may be **`VALIDATED`** at a time, and **`FlightPlan.flightDesignator`** must align with **`Flight.flightDesignator`**—those rules span aggregates and are enforced in **application services**, not inside the **`Flight`** root’s single transaction.
- **Diagram:** ![Flight](svg\Flight.svg)
- **Explanation:** The controller first calls **`existsByFlightDesignator(flightDesignator)`**. If the repository returns **true**, the flow stops with **`errorDuplicateFlightDesignator`** and **no** factory build or **`save`** - fail-fast at the edge, matching the **`alt`** branch in the diagram. If the designator is **new**, **`FlightFactory.build`** constructs the root with the full parameter list; **`validate()`** on **`Flight`** enforces in-aggregate rules (non-empty slots, valid **`FlightType`**, and any further domain checks the team adds). **`save(flight)`** persists the aggregate; the diagram’s note on the repository states the **unique constraint on `flightDesignator`** as a **final safeguard** against races or bypassed checks. Uniqueness is therefore enforced both by an explicit **`existsBy`** check and by persistence. **`DepartureSlot`** stays a **value object** composed only inside **Flight**; cross-aggregate links remain **ids** on the root.

### 3. Aggregate: Aircraft

- **Scenario:** Adding an **Aircraft** to a company fleet with **`companyId`**, **`modelId`**, **`registration`**, **`countryId`**, **`cabinConfiguration`** (**`Map<SeatClass, Integer>`**), and **`flightCrewCount`**.
- **Invariant:** Sum of seats in **`cabinConfiguration`** must be **≤** the **AircraftModel**’s **maximum passenger capacity** for the given **`modelId`** (read from the catalog). **`registration`** and **`aircraftId`** are **globally unique** (US010).
- **Diagram:** ![Aircraft](svg\Aircraft.svg)
- **Explanation:** **Aircraft** as **AR** centralises **operational** lifecycle (**`operationalStatus`**) and **identity** of each airframe (**unique** **`registration`** / **`aircraftId`**). **`cabinConfiguration`** and **`flightCrewCount`** stay on the root next to **`validate()`** and catalog checks. **`AircraftModelRepository`** reads **`maxPassengerSeats`** from **`AircraftModel`** (US010 DM) for the US070 cabin cap. **Company**, **model**, and **country** are **id** references only.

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
- **Scenario:** A **Backoffice Operator** registers a **Pilot** via **`PilotController.createPilot`**, providing the root attributes **`collaboratorId`**, **`userId`**, **`position`**, **`companyId`**, **`status`**, and **`certifiedAircraftModelIds`**. The controller queries the repository to ensure **`collaboratorId`** is not already in use before invoking **`PilotFactory.build`**.
- **Invariant:** **`collaboratorId`** must be globally unique. A **Pilot** must be associated with exactly one **`userId`** and one **`companyId`**. status must be a valid **`PilotStatus`**. **`certifiedAircraftModelIds`** may be empty but must contain only valid identifiers.
- **Diagram:** ![Pilot](svg\Pilot.svg)
- **Explanation:** The controller first calls **`existsByCollaboratorId(collaboratorId)`**. If the repository returns true, the flow stops with errorDuplicateCollaboratorId and no factory build or save occurs - fail-fast at the edge. If the identifier is new, **`PilotFactory.build`** constructs the aggregate root. The **`validate()`** method enforces in-aggregate rules (valid status, required associations, and identifier integrity). The **`save(pilot)`** operation persists the aggregate; the repository enforces a unique constraint on **`collaboratorId`** as a final safeguard against race conditions. The **Pilot** is modeled as its own aggregate to allow independent lifecycle management, particularly of **`PilotStatus`**, without requiring changes to the **`AirTransportCompany`**, reducing coupling and enabling more flexible operational updates.

### 7. Aggregate: AircraftModel

- **Scenario:** Creating a new **Aircraft Model** with its technical specifications.
- **Invariant:** An Aircraft Model must have at least one certified engine model associated with it (engines.size() >= 1).
- **Diagram:** ![AircraftModel](svg\AircraftModel.svg)
- **Explanation:** The AircraftModel root ensures the entity is never "motorless" by validating the engine list during creation.

### 8. Aggregate: EngineModel

- **Scenario:** A **Backoffice Operator** registers a catalog **Engine Model** through **`EngineModelController.registerEngineModel`**, supplying all root fields explicitly: **`engineModelId`**, **`name`**, **`manufacturerId`**, and **`type`** (**`EngineType`**). 
- **Invariant:** **`engineModelId`** is **globally unique** (US010 **`<<unique>>`**). **`manufacturerId`** is **required** (non-null / non-blank) and must resolve to an existing maker in reference data (US010). **`name`** is required so the engine model is identifiable in backoffice and reporting. **`type`** must be a defined **`EngineType`**. **`validate()`** on the root asserts these rules before the instance leaves the factory; persistence repeats uniqueness at the database as a safety net.
- **Diagram:** ![EngineModel](svg\EngineModel.svg)
- **Explanation:** The flow opens with **`existsByEngineModelId(engineModelId)`**. The **`alt`** fragment in the diagram splits **duplicate** from **new** id: if **true**, the controller returns **`errorDuplicateEngineModelId`** and **deactivates** the repository interaction without calling **`EngineModelFactory.build`**. If **false**, **`build(engineModelId, name, manufacturerId, type)`** creates the root; the note on **`EngineModel`** documents invariants (**`manufacturerId`**, global uniqueness of **`engineModelId`**, valid **`EngineType`**). After **`validate()`**, **`save(engineModel)`** runs; the note **right of Repository** records the **unique constraint on `engineModelId`** as the **final safeguard** against duplicate rows or concurrent creates. **Downstream**, **`AircraftModel.certifiedEngineIds`** holds only **`engineModelId`** strings, so **EngineModel** remains its **own aggregate** with a separate lifecycle from **AircraftModel** - no composition across that boundary.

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
- **Scenario:** A **Backoffice Operator** registers an **Air Transport Company** via **`AirTransportCompanyController.createCompany`**, providing the root attributes **`name`**, **`iataCode`**, and **`icaoCode`**. The controller queries the repository to ensure that both **`iataCode`** and **`icaoCode`** are not already in use before invoking **`AirTransportCompanyFactory.build`**.
- **Invariant:** **`iataCode`** and **`icaoCode`** must be globally unique in the system. Both are mandatory attributes of the aggregate root and must not conflict with any existing **AirTransportCompany**.
- **Diagram:** ![AirTransportCompany](svg\AirTransportCompany.svg)
- **Explanation:** The controller first calls **`existsByIataCode(iataCode)`** and **`existsByIcaoCode(icaoCode)`**. If either returns true, the flow stops with an error (e.g., errorDuplicateCompanyCode) and no factory build or save occurs - fail-fast at the edge. If both codes are unique, **`AirTransportCompanyFactory.build`** constructs the root. The **`validate()`** method enforces in-aggregate rules (presence and correctness of codes). The **`save(company)`** operation persists the aggregate; the repository enforces unique constraints on **`iataCode`** and **`icaoCode`** as a final safeguard against race conditions. The AirTransportCompany acts as the root for managing its fleet, personnel, and operations, ensuring all associated entities (e.g., aircraft, pilots, and routes) reference a valid company.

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
