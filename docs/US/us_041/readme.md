# US 041

*This is an example template*

## 1. Context

This is the first time this task is being developed. It is assigned to Sprint 2 as a mandatory requirement for teams with 4 or 5 EAPLI students . The goal is to allow the system to record environmental conditions necessary for subsequent flight simulations and plan validations

### 1.1 List of issues

Analysis:

* Define the attributes required for weather data (e.g., wind speed, direction) based on simulation needs.
* Identify the connection between the Weather Person and the Air Control Area.

Design:

* Design the WeatherData Aggregate.
* Ensure the persistence layer supports both "in memory" and RDBMS.

Implement:

* Create the WeatherData domain entity and repository.
* Implement the service/controller to handle the registration logic.

Test:

* Develop unit tests for the WeatherData entity and its invariants.
* Ensure 90% code coverage for the domain and controller packages.


## 2. Requirements

**US 041** As a Weather Person, I want to register weather data in the system for a specific air control area.


**Acceptance Criteria:**

* **US041.1:** The data must be associated with a valid and previously registered Air Control Area.
* **US041.2:** Only users with the Weather Person role are authorized to register this data.
* **US041.3:** If remote access is used, the interaction must be via a specific TCP-based network client.
* **US041.4:** Authentication and authorization must be strictly enforced before the registration is processed.

**Dependencies/References:**

* **US050** (Register an air control area): This US is a direct dependency because weather data must be linked to an existing area.
* **US031** (Register users): Necessary to have a user with the "Weather Person" role in the system.
* This requirement relates to the Weather Service module of the AISafe system.

## 3. Analysis

The analysis of this requirement focuses on the WeatherData Aggregate as defined in the domain model. The system must capture data that will later be used to calculate air drag, lift, and wind impact on flight segments.

**Key Domain Concepts:**

* **WeatherData (Aggregate Root):** The central entity that stores the registered atmospheric conditions.
* **Air Control Area:** The geographical context for which the weather data is relevant.
* **Weather Person:** The specific actor (specialization of User) responsible for the input.
* **Domain Model Snippet (Weather Data):** According to the sources, the WeatherData entity maintains a "many-to-one" relationship with the AirControlArea and is registered by a WeatherPerson.

## 4. Design

The design for this functionality follows a layered architecture and **Domain-Driven Design (DDD)** principles to ensure a clear separation of concerns and maintainability. The solution is centered on the **WeatherData Aggregate**, which encapsulates all the information related to atmospheric conditions.

### 4.1. Realization

![a class diagram](./design/svg/US041-CD.svg "A Class Diagram")
![a sequence diagram](./design/svg/US041-SD.svg "A Sequence Diagram")

Direct links:
- [Domain model SVG](./analysis/svg/US041-DM.svg)
- [Class diagram SVG](./design/svg/US041-CD.svg)
- [Sequence diagram SVG](./design/svg/US041-SD.svg)

PlantUML sources:
- [Domain model source](./analysis/puml/US041-DM.puml)
- [Class diagram source](./design/puml/US041-CD.puml)
- [Sequence diagram source](./design/puml/US041-SD.puml)



### 4.2. Acceptance Tests

Include here the main tests used to validate the functionality. Focus on how they relate to the acceptance criteria. May be automated or manual tests.

**Test 1:** *Verifies that it is not possible to ...*

**Refers to Acceptance Criteria:** US666.1


```
@Test(expected = IllegalArgumentException.class)
public void ensureXxxxYyyy() {
	...
}
````

## 5. Implementation

*In this section the team should present, if necessary, some evidencies that the implementation is according to the design. It should also describe and explain other important artifacts necessary to fully understand the implementation like, for instance, configuration files.*

*It is also a best practice to include a listing (with a brief summary) of the major commits regarding this requirement.*

## 6. Integration/Demonstration

*In this section the team should describe the efforts realized in order to integrate this functionality with the other parts/components of the system*

*It is also important to explain any scripts or instructions required to execute an demonstrate this functionality*

## 7. Observations

*This section should be used to include any content that does not fit any of the previous sections.*

*The team should present here, for instance, a critical prespective on the developed work including the analysis of alternative solutioons or related works*

*The team should include in this section statements/references regarding third party works that were used in the development this work.*