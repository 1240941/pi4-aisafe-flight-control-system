# US 060

## 1. Context

US060 introduces air transport company registration for the Backoffice Operator.
Each registered company is represented by an aggregate with a **company name** that must remain unique across the system.

### 1.1 List of issues

Analysis:
- Identify the aggregate root and attributes required to register an air transport company.
- Define uniqueness rules for the company name.

Design:
- Model `AirTransportCompany` and the uniqueness invariant for `companyName`.
- Define repository, service, and controller interactions for registration.

Implement:
- Add controller, service, domain, and repository contracts for US060.
- Enforce uniqueness before persistence (repository lookup or equivalent).
- Support H2 persistence, backoffice console flow, and optional bootstrap data.

Test:


## 2. Requirements

**US060** As a Backoffice Operator, I want to register an air transport company.

Additional clarifications:
- This user story focuses on **company name uniqueness** as the stated acceptance criterion.
- Other identifiers (for example IATA/ICAO codes) are **not** required by US060; historical artefacts such as `docs/US/us_011` may describe broader models but are out of scope unless explicitly extended.

**Acceptance Criteria:**
- US060.1 The company name must be unique.

## 3. Analysis

The **Air Transport Company** aggregate is rooted at `AirTransportCompany`. The uniqueness rule in US060.1 applies to the business name, modeled as **`AirTransportCompanyName`** (globally unique `name`). In line with **US010**, the root also composes **`CountryIsoCode`** for the company’s country—the **`Country`** aggregate is the canonical definition of that ISO code elsewhere in the model.

Main analysis decisions:
- Enforce global uniqueness of the company name before `save` (fail-fast if the name already exists).
- Keep registration orchestration in the application layer (controller → service → repository) consistent with other backoffice registration use cases.
- **Acceptance vs model:** US060.1 only *requires* demonstrating **name uniqueness**; including **country** in the registration flow and in the diagram matches the product’s `AirTransportCompany` structure (US010) and supports later use cases (e.g. US061) that reference a company. IATA/ICAO and other attributes remain out of scope for US060 unless extended.

![Domain Model](svg\DM.svg)

Sources:
- [Domain model](./analysis/DM.puml)
- [Class diagram source](./design/class-diagram.puml)
- [Sequence diagram source](./design/sequence-diagram.puml)

*(Optional: add rendered SVGs under `./svg/` and embed them here, following the US061 pattern.)*

## 4. Design

The use case is realized with clear layering:
- `RegisterAirTransportCompanyController`: backoffice entry point (delegates to the service).
- `RegisterAirTransportCompanyService`: validation flow, `existsByCompanyName`, entity construction, persistence.
- `AirTransportCompanyRepository`: domain persistence contract (`existsByCompanyName`, `save`).
- Concrete H2 (or other) implementation lives in the persistence module, wired like other repositories in this codebase.

### 4.1 Realization

![Class Diagram](svg\class-diagram.svg)
![Sequence Diagram](svg\sequence-diagram.svg)

Sources:
- [Class diagram source](./design/class-diagram.puml)
- [Sequence diagram source](./design/sequence-diagram.puml)

### 4.2 Acceptance Tests

**Test 1:** Reject duplicate company name registration.

**Refers to Acceptance Criteria:** US060.1

```java
@Test
void registerRejectsDuplicateCompanyName() {
    final AirTransportCompanyRepository repository = mock(AirTransportCompanyRepository.class);
    final RegisterAirTransportCompanyService service = new RegisterAirTransportCompanyService(repository);

    when(repository.existsByCompanyName("SkyLines")).thenReturn(true);

    assertThrows(IllegalArgumentException.class,
            () -> service.registerAirTransportCompany("SkyLines", "PT"));
    verify(repository, never()).save(any());
}
```

**Source:** `eapli.base/aicontrol.core/src/test/java/eapli/aicontrol/airtransportcompanymanagement/application/RegisterAirTransportCompanyServiceTest.java`

## 5. Implementation

*In this section, present—if needed—evidence that the implementation matches the design, and describe any other important artifacts (for example configuration files). It is also good practice to list the main commits related to this user story.*

## 6. Integration / Demonstration

*Describe how this functionality is integrated with the rest of the system, and provide scripts or instructions to run and demonstrate it.*

## 7. Observations

- Design diagrams use **proposed** package naming (`airtransportcompanymanagement`); align names with the final package layout in the repository when implementing.
- After generating PlantUML to SVG, consider mirroring US061 by placing previews under `docs/US/us_060/svg/` and embedding them in sections 3 and 4.
