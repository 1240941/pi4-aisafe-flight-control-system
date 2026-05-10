# US 072

## 1. Context

US072 introduces listing operations over an Air Transport Company Collaborator's fleet.
The requirement is split into:

- US072: list the company's fleet;
- US072a: list fleet by model;
- US072b: list fleet by maker;
- US072c: list fleet by capacity (number of passengers);
- US072d: list fleet by age.

This document records analysis only. No implementation decisions are finalized here.

### 1.1 List of issues

Analysis:

- define normalized filters for model, maker, capacity and age;
- define how age is computed (current date minus aircraft build/manufacture date);
- define capacity source of truth (aircraft model capacity vs aircraft instance override);
- confirm whether "given capacity" and "given age" mean exact value or allow ranges.

Design:

- pending detailed realization after final requirement text is copied into this document.

Implement:

- pending.

Test:

- pending.

## 2. Requirements

Working interpretation from available client clarifications:

- **US072:** list all aircraft in the ATCC's company fleet.
- **US072a:** filter by aircraft model.
- **US072b:** filter by aircraft maker/manufacturer.
- **US072c:** filter by capacity (number of passengers).
- **US072d:** filter by age.

Interpretation choices for analysis:

- "given model" and "given maker" are treated as exact-match filters (normalized text match).
- "given capacity" and "given age" are treated as exact values for now, with optional future extension to ranges.
- all operations are scoped to the authenticated collaborator's company.

Because the complete wording of US072/US072a/US072b/US072c/US072d is not yet copied in this file, acceptance criteria are captured as analysis assumptions and must be confirmed against the official backlog text.

**Dependencies/References:**

- US055 Aircraft model registration (includes `maxPassengerSeats` and performance data);
- US070/US071 fleet management context and aircraft operational state;
- global domain model US010 and client clarifications already shared with the team.

## 3. Analysis

Main analysis conclusions:

- `model` maps to `AircraftModel.modelName`.
- `maker` maps to `AircraftModel.manufacturerName`.
- `capacity` maps to `AircraftModel.maxPassengerSeats`.
- `age` requires explicit date source on aircraft instance (e.g., manufacture date or entry-into-service date); current codebase does not expose an aircraft-instance aggregate with a date field in core modules.
- criteria use cases should remain query/filter oriented and avoid changing aircraft state.
- operational constraints from other stories still apply (e.g., decommissioned/retired aircraft may be excluded depending on final US072 wording).

![Domain Model](./svg/domain-model.svg)

Sources:
- [Domain model partial](./analysis/DM.puml)
- [Class diagram source](./design/puml/class-diagram.puml)
- [Sequence diagram source](./design/puml/sequence-diagram.puml)

Open points to close before implementation:

- exact actor and output expected in US072 base and each sub-story;
- whether filters are independent (one criterion per sub-story) or composable in one flow;
- whether US072c/US072d must support only exact values or also intervals.

## 4. Design

Adopted solution (analysis/design scope only):

- controller validates role `AIR_TRANSPORT_COMPANY_COLLABORATOR`;
- service resolves collaborator company scope and delegates read queries;
- repository provides one query per US072 variant (all, by model, by maker, by capacity, by age);
- use case is read-only over fleet data.

### 4.1 Realization

![Class Diagram](./svg/class-diagram.svg)
![Sequence Diagram](./svg/sequence-diagram.svg)

Direct SVG links:
- [Class diagram SVG](./svg/class-diagram.svg)
- [Sequence diagram SVG](./svg/sequence-diagram.svg)

### 4.2 Acceptance Tests (design-level scenarios)

- T1 (US072): list all aircraft belonging to collaborator company.
- T2 (US072a): list only aircraft with given model.
- T3 (US072b): list only aircraft with given maker.
- T4 (US072c): list only aircraft with given capacity.
- T5 (US072d): list only aircraft with given age.
- T6 (Auth): reject listing for users without ATCC role.

## 5. Implementation

Not started.

## 6. Integration/Demonstration

Not started.

## 7. Observations

- This analysis intentionally avoids locking implementation details while requirement text for the US072 family is still missing in project docs.
- The identified gap for age filtering (missing aircraft-instance date attribute in current core model) is the main modeling risk for implementation phase.