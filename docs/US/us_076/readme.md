# US076 – List Pilot Roster

## 1. Context

US076 introduces the capability for an Air Transport Company Collaborator (ATCC) to view the pilot roster associated with their Air Transport Company.

The roster is composed of all pilots currently registered under the collaborator's company and must reflect the latest information stored in the system.

The functionality is available through the Air Transport Company App and communicates with the server exclusively through a TCP-based connection.

---

## 1.1 List of Issues

### Analysis

* determine which pilot information must be displayed;
* define how company scoping is enforced;
* define behavior when no pilots exist for the company;
* validate collaborator authorization and authentication;
* ensure roster reflects real-time updates.

### Design

* controller must enforce authentication and role validation;
* service layer retrieves pilots belonging only to the collaborator's company;
* repository must support querying pilots by company;
* functionality must remain server-side with no direct DB access from the client.

### Implementation

* Fully implemented.

### Test

* All variables tested.

---

# 2. Requirements

## User Story

**US076**

As an Air Transport Company Collaborator, I want to list my company’s pilot roster.

---

## Acceptance Criteria

### AC1 – Role-Based Access Control

* Only authenticated users with the role of Air Transport Company Collaborator may perform this operation;
* The collaborator must possess an active security clearance;
* Unauthorized users must not access the roster.

### AC2 – Scope of the Roster

* Only pilots belonging to the collaborator's company shall be displayed;
* Collaborators cannot access pilot rosters from other companies.

### AC3 – Information Displayed

For each pilot, the system shall display:

* full name;
* unique email;
* phone number;
* certified aircraft models;
* current status (ACTIVE or INACTIVE).

### AC4 – Remote Access and Connectivity

* Functionality available through the Air Transport Company App;
* Communication with the server exclusively through TCP;
* No direct database interaction from the client.

### AC5 – Data Integrity and Consistency

* Information must reflect the current persisted state;
* Recently added or deactivated pilots must be visible immediately;
* Data must remain consistent with User Identity and Air Transport Company aggregates.

### AC6 – Presentation and Usability

* If no pilots exist, the system must display a clear "No pilots found" message;
* The roster should be presented in an organized table format.

---

# 3. Analysis

## Main Analysis Conclusions

* Pilot remains part of the User Identity Aggregate;
* Each pilot belongs to exactly one Air Transport Company;
* Listing is a read-only operation;
* Collaborator company context is obtained from the authenticated session;
* Pilot data is filtered by company before presentation;
* No pilot data from other companies can be exposed.

---

## Constraints

* all operations are scoped to the authenticated collaborator's company;
* only authenticated collaborators may access the roster;
* listing is read-only and performs no persistence;
* information displayed must reflect the latest stored state.

---

# 4. Design

## Adopted Solution

* Controller validates authentication and collaborator role;
* Service resolves collaborator company context;
* Repository retrieves pilots belonging to the company;
* Client communicates only through TCP with server-side services;
* Returned pilots are presented in tabular format by the client.

---

# 4.1 Realization

## Class Diagram (CD)

```plantuml
@startuml
skinparam style strictuml
skinparam linetype ortho
hide empty members

title Class Diagram (CD) - US076 List Pilot Roster

package "eapli.aicontrol.pilotmanagement.domain" {

    enum PilotStatus {
        ACTIVE
        INACTIVE
    }

    class Pilot {
        + email(): UserEmail
        + name(): String
        + phoneNumber(): PhoneNumber
        + certifiedAircraftModels(): CertifiedAircraftModelNames
        + status(): PilotStatus
        + companyName(): String
    }

    class UserEmail
    class PhoneNumber
    class CertifiedAircraftModelNames

    Pilot *-- UserEmail
    Pilot *-- PhoneNumber
    Pilot *-- CertifiedAircraftModelNames
}

package "eapli.aicontrol.pilotmanagement.application" {

    class ListPilotRosterController {
        - service : ListPilotRosterService
        + ListPilotRosterController(...)
        + listRoster() : Iterable<Pilot>
    }

    class ListPilotRosterService {
        - pilotRepository : PilotRepository
        + ListPilotRosterService(...)
        + listRoster(companyName:String) : Iterable<Pilot>
    }
}

package "eapli.aicontrol.pilotmanagement.repositories" {

    interface PilotRepository {
        + findByCompany(company:String) : Iterable<Pilot>
    }
}

package "eapli.aicontrol.usermanagement.repositories" {

    class DomainUserRepositoryProvider {
        + airTransportCompanyNameForUserEmail(email:String)
    }
}

ListPilotRosterController --> ListPilotRosterService : delegates >
ListPilotRosterService --> PilotRepository : retrieves pilots >
ListPilotRosterController ..> DomainUserRepositoryProvider : resolves company >

@enduml
```

---

## Sequence Diagram (SD)

```plantuml
@startuml
skinparam shadowing false
skinparam monochrome true

actor "Air Transport Company\nCollaborator" as Atcc

participant ":ListPilotRosterController" as Ctrl
participant ":ListPilotRosterService" as Svc
participant ":AuthorizationService" as Authz
participant ":DomainUserRepository" as UserRepo
participant ":PilotRepository" as PilotRepo

Atcc -> Ctrl : listRoster()
activate Ctrl

Ctrl -> Authz : ensureAuthenticatedUserHasAnyOf(ATCC)
activate Authz
Authz --> Ctrl : authorized
deactivate Authz

Ctrl -> UserRepo : airTransportCompanyNameForUserEmail(email)
activate UserRepo
UserRepo --> Ctrl : companyName
deactivate UserRepo

Ctrl -> Svc : listRoster(companyName)
activate Svc

Svc -> PilotRepo : findByCompany(companyName)
activate PilotRepo
PilotRepo --> Svc : pilots
deactivate PilotRepo

alt no pilots found
    Svc --> Ctrl : empty collection
    Ctrl --> Atcc : display "No pilots found"
else pilots exist
    Svc --> Ctrl : pilot roster
    Ctrl --> Atcc : display roster table
end

deactivate Svc
deactivate Ctrl

@enduml
```

---

# 5. Testing

## Expected Test Scenarios

### Controller Tests

* collaborator can request roster successfully;
* unauthorized user is rejected;
* company context is resolved correctly;
* controller delegates to service.

### Service Tests

* retrieves pilots belonging to company;
* returns empty collection when no pilots exist;
* never returns pilots from another company;
* propagates repository exceptions.

### Integration Tests

* newly added pilots appear in roster;
* deactivated pilots remain listed with correct status;
* TCP client receives updated roster information.

---

# 6. Notes

US076 is a read-only use case.

No new domain entities are introduced.

The use case relies on:

* authenticated collaborator identity;
* company scoping derived from the authenticated user;
* retrieval of pilots through the PilotRepository.

The operation does not modify any aggregate and therefore preserves existing domain consistency rules established in US075.
