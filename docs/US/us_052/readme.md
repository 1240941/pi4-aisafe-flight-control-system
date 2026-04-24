# US 052

*This is an example template*

## 1. Context

This is the first implementation of the airport registration functionality. The task involves creating the domain model, application services, and bootstrap data for registering airports in air control areas.

### 1.1 List of issues

Analysis:

Design:

Implement:

Test:


## 2. Requirements

**US G052** As a Backoffice Operator, I want to register an airport in a given air control area.

**Acceptance Criteria:**

- US052.1 The airport must be associated with exactly one air control area.
- US052.2 ICAO and IATA codes must be unique worldwide.
- US052.3 Coordinates and elevation (meters) must be valid.
- US052.4 Bootstrap support is required.

**Dependencies/References:**

*Regarding this requirement we understand that it relates to...*

## 3. Analysis

*In this section, the team should report the study/analysis/comparison that was done in order to take the best design decisions for the requirement. This section should also include supporting diagrams/artifacts (such as domain model; use case diagrams, etc.),*

## 4. Design

*In this sections, the team should present the solution design that was adopted to solve the requirement. This should include, at least, a diagram of the realization of the functionality (e.g., sequence diagram) and the specification of the main tests used to validade the functionality. A class diagram may be useful to describe the classes involved.*

### 4.1. Realization

![a class diagram](class-diagram-01.svg "A Class Diagram")


### 4.2. Acceptance Tests

**Test 1:** Verifies that an airport can be registered when codes are unique and coordinates are inside the area.

**Refers to Acceptance Criteria:** US052.1, US052.2, US052.3


**Test 2:** Verifies that registration fails if IATA code is already used.

**Refers to Acceptance Criteria:** US052.2



**Test 3:** Verifies that registration fails if coordinates are outside the air control area.

**Refers to Acceptance Criteria:** US052.1, US052.3



**Test 4:** Verifies that registration fails for invalid elevation.

**Refers to Acceptance Criteria:** US052.3



## 5. Implementation

*In this section the team should present, if necessary, some evidencies that the implementation is according to the design. It should also describe and explain other important artifacts necessary to fully understand the implementation like, for instance, configuration files.*

*It is also a best practice to include a listing (with a brief summary) of the major commits regarding this requirement.*

## 6. Integration/Demonstration

*In this section the team should describe the efforts realized in order to integrate this functionality with the other parts/components of the system*

*It is also important to explain any scripts or instructions required to execute an demonstrate this functionality*

## 7. Observations

The design ensures data integrity through domain validations and repository checks. The "strictly contains" check for coordinates ensures airports are properly inside areas, not on boundaries. Bootstrap support allows for initial system setup.
