# US075 – Add a Pilot

## 1. Context

US075 introduces the capability for an Air Transport Company Collaborator (ATCC) to register a new pilot in the system and associate that pilot with one or more certified aircraft models belonging to the collaborator’s company context.

A pilot is a system user and must exist within the User Identity Aggregate.  
The functionality is available through the Air Transport Company App and communicates with the server exclusively using a TCP-based connection.

---

## 1.1 List of Issues

### Analysis

- define mandatory pilot information and validation rules;
- define how aircraft model certifications are associated with pilots;
- confirm whether at least one aircraft model certification is mandatory;
- define validation strategy for collaborator security clearance;
- confirm if pilots are immediately ACTIVE after creation;
- confirm whether pilot email uniqueness is global across all users.

### Design

- controller must enforce authentication and role validation;
- service layer handles business validations and persistence;
- repositories required for Pilot, AircraftModel, and Collaborator aggregates;
- use case must remain fully server-side with no direct DB access from the client.

### Implementation

- pending.

### Test

- pending.

---

# 2. Requirements

## User Story

**US075**  
As an Air Transport Company Collaborator, I want to add a pilot to my company.

A pilot is a system user. A pilot is certified to pilot one or more aircraft models.

---

## Acceptance Criteria

### AC1 – Role-Based Access Control

- Only authenticated users with the role of Air Transport Company Collaborator may perform this operation;
- The collaborator may only add pilots to their own Air Transport Company;
- The collaborator must possess an active security clearance.

### AC2 – Pilot Identity and User Registration

A pilot must:

- be registered as a system user;
- have:
    - unique valid email;
    - name;
    - phone number;
- be created with an initial ACTIVE status.

### AC3 – Aircraft Model Certification

- The collaborator must associate the pilot with one or more aircraft models;
- Aircraft models must already exist in the system.

### AC4 – Company Association

- The pilot must be linked to the collaborator’s Air Transport Company;
- The pilot becomes part of the company roster.

### AC5 – Remote Access and Connectivity

- Functionality available through the Air Transport Company App;
- Communication with the server exclusively through TCP;
- No direct database interaction from the client.

### AC6 – Data Integrity and Persistence

- Email must be globally unique;
- Email domain must be valid;
- Data persistence must respect current system configuration.

### AC7 – Error Handling

The system must reject:

- duplicated emails;
- invalid aircraft models;
- unauthorized collaborators;
- invalid company associations.

Meaningful error messages must be returned.

---

# 3. Analysis

## Main Analysis Conclusions

- A Pilot belongs to the User Identity Aggregate;
- Pilot references exactly one Air Transport Company;
- Pilot certifications reference one or more Aircraft Models;
- Aircraft models must already exist before pilot creation;
- Email uniqueness is enforced globally;
- Pilot creation is a write operation only;
- Initial pilot status is ACTIVE;
- Security clearance validation is required before creation.

---

## Constraints

- all operations are scoped to the authenticated collaborator’s company;
- at least one certified aircraft model is required;
- aircraft models are validated before persistence;
- no partial persistence is allowed on validation failure.

---

# 4. Design

## Adopted Solution

- Controller validates authentication and collaborator role;
- Service validates business rules;
- Repository layer persists Pilot aggregate;
- AircraftModelRepository validates certifications;
- CollaboratorRepository resolves collaborator company context;
- Client communicates only through TCP with server-side application services.

---

# 4.1 Realization

## Class Diagram (CD)

```plantuml
@startuml
skinparam style strictuml
skinparam linetype ortho
hide empty members

title Class Diagram (CD) - US075 Add Pilot

package "eapli.aicontrol.usermanagement.domain" {

    class Pilot {
        - email: UserEmail
        - companyName: AirTransportCompanyName
        - certifiedAircraftModels: CertifiedAircraftModelNames
        - status: PilotStatus
        + Pilot(...)
    }

    enum PilotStatus {
        ACTIVE
        INACTIVE
    }

    class UserEmail
    class PhoneNumber
    class AirTransportCompanyName
    class CertifiedAircraftModelNames
    class AircraftModelName
    class SecurityClearance

    Pilot *-- "1" UserEmail
    Pilot *-- "1" AirTransportCompanyName
    Pilot *-- "1" CertifiedAircraftModelNames
}

package "eapli.aicontrol.aircraftmodelmanagement.domain" {

    class AircraftModel {
        + modelName(): AircraftModelName
    }

}

package "eapli.aicontrol.usermanagement.application" {

    class AddPilotController {
        - service: AddPilotService
        + AddPilotController(...)
        + addPilot(...): Pilot
    }

    class AddPilotService {
        - pilotRepository: PilotRepository
        - aircraftModelRepository: AircraftModelRepository
        - collaboratorRepository: AirTransportCompanyCollaboratorRepository
        + AddPilotService(...)
        + addPilot(...): Pilot
    }

}

package "eapli.aicontrol.usermanagement.repositories" {

    interface PilotRepository {
        + existsByEmail(email: String): boolean
        + save(pilot: Pilot): Pilot
    }

    interface AircraftModelRepository {
        + findByModelName(name: String): Optional<AircraftModel>
    }

    interface AirTransportCompanyCollaboratorRepository {
        + findByEmail(email: String): Optional<AirTransportCompanyCollaborator>
    }

}

package "eapli.aicontrol.usermanagement.domain" {

    class AirTransportCompanyCollaborator {
        + companyName(): AirTransportCompanyName
        + securityClearance(): SecurityClearance
    }

}

AddPilotController --> AddPilotService : delegates to >
AddPilotService --> PilotRepository : persists >
AddPilotService --> AircraftModelRepository : validates models >
AddPilotService --> AirTransportCompanyCollaboratorRepository : validates collaborator >
AircraftModelRepository ..> AircraftModel

@enduml