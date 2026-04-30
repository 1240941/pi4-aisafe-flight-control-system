# US031 - Register Backoffice Users

## 1. Context

This is the first time this task has been assigned to be developed, and it is part of the Sprint 2 development cycle. 
US031 is a foundational requirement for the AISafe backoffice, providing the administrative mechanism to populate the system with authorized users .
It is categorized as a mandatory requirement for all team sizes.

### 1.1 List of issues

Analysis: **#60**

Design: **#61**

Implement: **#62**

Test: **#63**


## 2. Requirements

**US031** As Administrator, I want to be able to register users of the backoffice to allow them access to the system.
- This functionality allows the system Administrator to manually register backoffice users. 
- These users are essential for managing system configurations such as aircraft models, airports, and air control areas.
- Users must be identified by a **unique valid email** belonging to a list of allowed domains, and the record must include their full name and phone number


**Acceptance Criteria:**

- US031.1. User identification by unique valid email.
- US031.2. Include name and phone number.
- US031.3. Implement a bootstrap process to pre-load users.

**Dependencies/References:**

*Regarding this requirement we understand that it relates to:*
- US030 (Authentication and Authorization): This is a mandatory dependency as users created in US031 must be able to authenticate and be authorized to perform specific system functions.
- NFR08 (Database by configuration): The bootstrap process must support pre-loading data into either in-memory or relational databases.

## 3. Analysis

The User Identity Aggregate was analyzed following Domain-Driven Design (DDD) principles, identifying the User as the Aggregate Root to ensure transactional consistency for identity and security data.
Key domain insights integrated into this model include:

- **Identification and Contact:** Users are globally identified by a unique *`UserEmail`*. The use of **Value Objects** for email and *`PhoneNumber`* ensures that contact information is validated and immutable upon creation.
- **AISafe Compliance and Security:** To meet strict aviation safety standards, the *`User`* entity encapsulates *`SecurityClearance`* (with a mandatory expiry date) and *`SkillsAssessment`* (tracking the last assessment date to comply with the 5-year periodic review rule).

- **Specialized User Roles:** The model employs inheritance to distinguish between different actors, allowing each to hold specific business attributes:
  - **Pilot:** Managed with a dedicated *`PilotStatus`* and a list of *`CertifiedAircraftModelNames`*, reflecting their technical qualifications.
  - **Operational Collaborators:** Roles like *`FlightControlOperator`* and *`AirControlAreaCollaborator`* are defined by an *`AreaCode`* and a *`Position`*, linking them to specific jurisdictions.
  - **Company Management:** Collaborators from air transport companies are associated with an *`AirTransportCompanyName`* to maintain organizational context.

- **Lifecycle Management:** The system tracks the operational state of users via the *`UserStatus`* enum (`ACTIVE`/`INACTIVE`), ensuring only authorized personnel can access back-office functions.
  
### 3.1 Domain Model
The following diagram represents the internal structure of the *`User`* Identity Aggregate, detailing the specialized entities and the **Value Objects** used to enforce domain invariants.

![Domain Model](analysis/svg/US031-DM.svg)


## 4. Design

The design for US031 strictly follows the EAPLI layered architecture and **Domain-Driven Design (DDD)** principles to ensure that business rules and invariants are strictly enforced within the Domain Layer.
A central design decision was to adopt the **Application Service pattern**  introducing the *`RegisterUserService`* to orchestrate the business logic. This keeps the *`RegisterUserController`* thin and focused on application flow coordination. The design also utilizes **Value Objects** (e.g., *`UserEmail`*, *`SecurityClearance`*) to encapsulate validation logic and ensure that the *`User`* aggregate is "always constructed in a valid state".
Furthermore, the design realizes the full specialization hierarchy found in the domain model (*`Pilot`*, *`AdminUser`*, *`WeatherPerson`*, etc.), ensuring that role-specific data (like *`companyId`* for *`Pilots`* or *`adminScope`* for *`Admins`*) is handled by the appropriate subclass.


### 4.1. Realization

The functionality is realized through a structured collaboration between the **Presentation**, **Application**, **Domain**, and **Infrastructure** layers. Unlike the initial draft, the creation logic and uniqueness checks are now centralized in the **Application Service**.
Key design decisions include:
- **Service Orchestration:** The *`RegisterUserController`* no longer creates the entity or queries the repository directly. Instead, it delegates the entire process to the *`RegisterUserService`*, which coordinates the cross-layer interaction.
- **Uniqueness Validation:** Before any creation takes place, the *`RegisterUserService`* queries the *`UserRepository`* using *`existsByEmail(email)`* to verify that the global identifier (*`email`*) is unique, fulfilling **Acceptance Criterion US031.1**.
- **Invariant Protection via Value Objects:** The service creates common **Value Objects** (*`UserEmail`*, *`PhoneNumber`*, *`SecurityClearance`*, and *`SkillsAssessment`*) to enforce domain rules (e.g., valid email domains and the 5-year periodic assessment rule) before instantiating the entity.
- **Role-Based Specialization:** Based on the input role, the service instantiates the specific subclass (e.g., *`Pilot`*, *`AdminUser`*, *`FlightControlOperator`*) rather than a generic *`User`*. This allows for the inclusion of mandatory role-specific data such as *`companyName`* or *`code`*, following the rules of reference by identity to keep aggregates decoupled.
- **Aggregate Root Construction:** The specific *`User`* subclass is constructed in a valid state, with its internal *`validate()`* method ensuring compliance with all aeronautical safety invariants.
- **Infrastructure & Bootstrap:** Persistence is handled through the *`UserRepository`* interface. Additionally, a *`UserBootstrapper`* is included in the infrastructure layer to fulfill **Acceptance Criterion US031.3**, allowing for automated user pre-loading.

## **Class Diagram**
![Class Diagram](design/svg/US031-CD.svg)

## **Sequence Diagram**
![Sequence Diagram](design/svg/US031-SD.svg)
