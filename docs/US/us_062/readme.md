# US 062

## 1. Context

This user story belongs to the AISafe backoffice configuration module. It builds on US061 (Add a
customer's collaborator) and requires that a Backoffice Operator can retrieve the list of active
collaborators associated with a given customer. A customer is either an Air Transport Company or
an Air Control Area, as established by the domain model.

It will list all costumers since US63 is extra and is not going to be implemented.

### 1.1 List of issues

Analysis:

* Identify what "customer" means in this context (Air Transport Company or Air Control Area or both).
* Determine which collaborator types exist per customer type.

Design:

* Model the query flow through controller, service, and repository.
* Define how the customer is selected before listing.

Implement:

* Create the list collaborators use case.
* Apply the active-only filter at the repository or service layer.

Test:

* Verify listing of active collaborators for an Air Transport Company.
* Verify listing of active collaborators for an Air Control Area.
* Verify that an empty list is returned when a customer has no active collaborators.

## 2. Requirements

**US062** As a Backoffice Operator, I want to list all collaborators of a given customer. It should not
list disabled collaborators.

**Acceptance Criteria:**

* US062.1 A Backoffice Operator can list all collaborators of a given Air Transport Company.
* US062.2 A Backoffice Operator can list all collaborators of a given Air Control Area.
* US062.3 An empty list is returned (not an error) when the customer has no active collaborators.

**Dependencies/References:**

* US061 — Add a customer's collaborator (collaborators must exist before they can be listed).
* US031 — Register users (user status management).
* US032 — Disable/enable users (the source of the disabled state that this US must respect).
* US060 — Register an Air Transport Company (customer entity).
* US050 — Register an Air Control Area (customer entity).

## 3. Analysis

A "customer" in this system can be one of two entities: an **Air Transport Company** or an **Air
Control Area**. Each has its own type of collaborator:

* `AirTransportCompanyCollaborator` — linked to an `AirTransportCompany` via
  `AirTransportCompanyName`.
* `AirControlAreaCollaborator` — linked to an `AirControlArea` via `AreaCode`.


The Backoffice Operator must first select or identify the target customer, then receive the filtered
list. No modifications to data occur in this use case — it is a pure query.

Main business rules:

* Only ACTIVE collaborators are returned.
* The customer must exist in the system; if it does not, an appropriate error is signalled.
* The result set is scoped strictly to the selected customer (no cross-customer leakage).

## 4. Design

### 4.1 Realization

Suggested components:

* **ListCustomerCollaboratorsController** — application controller; orchestrates the query.
* **ListCustomerCollaboratorsService** — (optional thin service layer) delegates to repositories.
* **AirTransportCompanyCollaboratorRepository** — queries collaborators by company name and
  active status.
* **AirControlAreaCollaboratorRepository** — queries collaborators by area code and active status.
* **AirTransportCompanyRepository** — used to validate that the selected company exists.
* **AirControlAreaRepository** — used to validate that the selected area exists.
* **CollaboratorDTO** — read-only projection returned to the UI layer (name, email, position,
  status).

Flow:

1. Backoffice Operator chooses a customer type (Air Transport Company or Air Control Area) and
   selects a specific customer.
2. Controller validates that the customer exists in its respective repository.
3. Controller calls the appropriate repository method.
4. The resulting collection of collaborators is presented to the operator.

### 4.2 Acceptance Tests

**Test 1:** Lists collaborators of an Air Transport Company.

**Refers to Acceptance Criteria:** US062.1, US062.3

```java
@Test
void listCollaboratorsOfCustomer() {

    final String customerRef = "TAP";

    when(repository.findByCustomer(CustomerType.AIR_TRANSPORT_COMPANY, customerRef))
            .thenReturn(Arrays.asList(
                    collaborator1,
                    collaborator2
            ));

    List<CustomerCollaboratorDTO> result =
            service.listCollaborators(CustomerType.AIR_TRANSPORT_COMPANY, customerRef);

    assertEquals(2, result.size());
}
```

**Test 2:** Lists collaborators of an Air Control Area.

**Refers to Acceptance Criteria:** US062.2, US062.3

```java
@Test
void listCollaboratorsOfAirControlArea() {

    final String areaRef = "PT01";

    when(repository.findByCustomer(CustomerType.AIR_CONTROL_AREA, areaRef))
            .thenReturn(Arrays.asList(
                    collaborator1
            ));

    List<CustomerCollaboratorDTO> result =
            service.listCollaborators(CustomerType.AIR_CONTROL_AREA, areaRef);

    assertEquals(1, result.size());
}
```

**Test 3:** Returns an empty list when the customer has no active collaborators.

**Refers to Acceptance Criteria:** US062.4

```java
@Test
void returnsEmptyListWhenNoCollaboratorsExist() {

    final String customerRef = "EMPTY";

    when(repository.findByCustomer(CustomerType.AIR_TRANSPORT_COMPANY, customerRef))
            .thenReturn(new ArrayList<>());

    List<CustomerCollaboratorDTO> result =
            service.listCollaborators(CustomerType.AIR_TRANSPORT_COMPANY, customerRef);

    assertNotNull(result);
    assertTrue(result.isEmpty());
}
```

**Test 4:** Throws an exception when the specified customer does not exist.

**Refers to Acceptance Criteria:** US062.1, US062.2

```java
@Test
void throwsWhenCustomerDoesNotExist() {
    final String companyName = "NonExistentAirline";
    when(companyRepo.existsByName(companyName)).thenReturn(false);

    assertThrows(IllegalArgumentException.class, () ->
        controller.listCollaboratorsOfCompany(companyName));

    verify(atcCollaboratorRepo, never()).findActiveByCompanyName(any());
}
```

## 5. Implementation

Implementation should include:

* Repository query methods scoped by customer identifier and filtered by `UserStatus.ACTIVE`:
    * `AirTransportCompanyCollaboratorRepository#findActiveByCompanyName(String companyName)`
    * `AirControlAreaCollaboratorRepository#findActiveByAreaCode(String areaCode)`
* `ListCustomerCollaboratorsController` exposing two public methods:
    * `listCollaboratorsOfCompany(String companyName)`
    * `listCollaboratorsOfArea(String areaCode)`
* Customer existence validation before any repository query.
* UI layer (console menu) allowing the operator to choose the customer type, select a specific
  customer from a list, and display the resulting collaborators.

The active-only filter should be enforced at the **repository query level** (via JPQL/HQL `WHERE`
clause on `User.status = ACTIVE`) rather than in-memory, so that large datasets are not fetched
unnecessarily.

## 6. Integration/Demonstration

This functionality integrates with:

* User management (US031/US032) — status of users is the source of truth for the filter.
* Collaborator registration (US061) — collaborators must have been previously added.
* Company and area registration (US060/US050) — customers must exist to be selectable.

Demonstration steps:

1. Login as Backoffice Operator.
2. Navigate to the "List Customer Collaborators" option.
3. Choose customer type: Air Transport Company.
4. Select a company from the available list.
5. Confirm that only ACTIVE collaborators are shown.
6. Disable one collaborator via US032 (or US064).
7. Re-run the listing and confirm the disabled collaborator no longer appears.
8. Repeat steps 2–5 choosing Air Control Area as customer type.

## 7. Observations

The domain model shows that both `AirTransportCompanyCollaborator` and
`AirControlAreaCollaborator` extend `User`. The "disabled" state maps to `UserStatus.INACTIVE`
on the `User` aggregate root. Care should be taken to ensure the repository queries join through
the `User` table correctly when applying the status filter.

The UI should present the customer selection step clearly, since the operator must first pick the
customer type and then choose a specific customer, before the collaborator list is shown. Re-using
the customer listing logic from other use cases (e.g. US060, US050) for the selection step is
advisable to avoid duplication.