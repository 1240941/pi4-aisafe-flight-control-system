# US 082

## 1. Context

US082 allows a **Pilot** to **add weather data to a registered flight plan they own** (created via **US080**). Weather information supports pre-flight planning and feeds downstream validation/simulation (**US085**). When new weather is attached, any previous test outcome must be invalidated so the plan requires re-validation under the updated conditions.

The use case is available through the **Air Transport Company App** over **TCP** (server-side persistence only; no direct database access from the client).

### 1.1 List of issues

Analysis:

- Clarify **ownership**: only the **assigned pilot** (`FlightPlan.pilotEmail`) may add weather to a plan.
- Define how **WeatherData** is associated with **FlightPlan** per global DM (`WeatherDataRefs` / references to **WeatherData** aggregate).
- Support **two input modes** (AC3): reference an existing **WeatherData** record **or** supply wind parameters (area, date/time, direction, speed) consistent with existing value objects.
- Define **test voidance** (AC4): transition `PlanTestStatus` from `TESTED` → `VOIDED_BY_WEATHER`; if `PlanStatus` is `VALIDATED`, revert to `DRAFT` so **US085** must run again.
- Reuse **US080** registered plan persistence (`REGISTERED_FLIGHT_PLAN`); extend DTO/mapper for weather references.
- Enforce **PILOT** role and **active security clearance** (same pattern as **US074** / **US075** remote stories).
- Keep domain classes persistence-agnostic; **InMemory** dev/tests + **JPA/PostgreSQL** deploy via `RepositoryFactory`.

Design:

- `AddWeatherDataToFlightPlanController` + `AddWeatherDataToFlightPlanService` in `flightplanmanagement.application`.
- Extend **`FlightPlan`** with `WeatherDataRefs`, `associateWeather()`, `voidTestDueToWeatherChange()`.
- Repository extensions: `FlightPlanRepository.findRegisteredByFlightDesignator`, `WeatherDataRepository.findById`.
- **`RemoteAccessAuditLog`** at controller boundary (AC5), reused from **US074**.
- Persistence: **`FlightPlanWeatherRefDTO`** (join table) + extended **`RegisteredFlightPlanMapper`**; existing **`WeatherDataDTO`** unchanged.

Implement:

- Extend domain + application layer; persist weather refs on registered plans.
- Wire Air Transport Company App (TCP) / console UI for pilots.

Test:

- Service tests: happy path (by id and by params), not owner, plan not found, invalid weather, clearance missing, test voidance.
- Controller tests: PILOT auth, audit log, session.
- Domain tests: `associateWeather`, `voidTestDueToWeatherChange`, `WeatherDataRef` invariants.
- Persistence tests: InMemory/JPA plan+weather ref round-trip.

## 2. Requirements

**US082** As a **Pilot**, I want to **add weather data to a flight plan of mine**.

Additional clarifications:

- Targets **registered** `FlightPlan` instances (**US080**), not **US121** imported plan summaries.
- Weather shape follows the existing **`WeatherData`** aggregate (`AreaCode`, `ObservationDate`, `WindDirectionDegrees`, `WindSpeedMetersPerSecond`, …) as implemented in `weatherdatamanagement.domain`.
- Does **not** run the full validation pipeline (**US085**); it only updates the plan and invalidates prior test state.
- Remote access uses the **Air Transport Company App** and **TCP**; all persistence is server-side.

**Acceptance Criteria:**

- **US082.1** Only **`PILOT`** is authorized; the user must be authenticated with **active security clearance**.
- **US082.2** A pilot may only add weather to a **flight plan assigned to them** (`pilotEmail` match).
- **US082.3** The system allows associating an existing **WeatherData** record **or** valid wind parameters; data must respect **WeatherData** domain invariants.
- **US082.4** If the plan was previously **tested** (`PlanTestStatus.TESTED`), the test result is **voided** (`VOIDED_BY_WEATHER`); if `PlanStatus.VALIDATED`, revert to **`DRAFT`**.
- **US082.5** Available remotely via the **Air Transport Company App** over **TCP**; remote requests are **logged**; client has **no direct DB access**.
- **US082.6** The **FlightPlan ↔ WeatherData** relationship is maintained in the domain and **persisted** (InMemory or JPA per configuration).
- **US082.7** Clear errors when the plan **does not exist**, **does not belong to the pilot**, or weather input is **invalid**.

## 3. Analysis

US082 is a **write** use case on an existing **registered `FlightPlan`**. The pilot identifies the plan (by **flight designator**) and supplies weather either as a **reference** to persisted observations or as **inline parameters** that instantiate a `WeatherData` value consistent with the global DM.

Main analysis decisions:

- Only **`PILOT`** may execute the use case; enforce `ensureAuthenticatedUserHasAnyOf(AiControlRoles.PILOT)` in the controller and `DomainUserRepository.hasValidSecurityClearanceForUserEmail()` in the service (**US082.1**).
- **Ownership** is determined by comparing the authenticated pilot email with `FlightPlan.pilotEmail()` (case-insensitive trim) (**US082.2**). No company-collaborator scope is required — the assigned pilot is the owner.
- Load the plan via **`FlightPlanRepository.findRegisteredByFlightDesignator`**; reject if absent (**US082.7**).
- **Weather association** (**US082.3**):
  - **Mode A — reference:** select an existing **`WeatherData`** observation (by persisted id) already linked to an **`AirControlArea`** via **`AreaCode`**.
  - **Mode B — inline:** supply parameters that instantiate a **`WeatherData`** consistent with the global aggregate (`AreaCode`, `ObservationDate`, `WindDirectionDegrees`, wind speed, …); validate through existing domain value objects.
  - Append to **`WeatherDataRefs.listOfReferences`** on the **`FlightPlan`** (global DM shape).
- **Test voidance** (**US082.4**): domain method `voidTestDueToWeatherChange()`:
  - if `testStatus == TESTED` → `VOIDED_BY_WEATHER`;
  - if `status == VALIDATED` → `DRAFT`;
  - `NOT_TESTED` / already `VOIDED_BY_WEATHER` → test status unchanged except new weather appended.
- **`FlightPlan`** is currently immutable in **US080**; US082 introduces **`associateWeather`** returning a **new** `FlightPlan` instance with updated refs and status (immutable update pattern).
- **Remote audit** at controller: `RemoteAccessAuditLog.logRemoteRequest(pilotEmail, "addWeatherDataToFlightPlan", …)` (**US082.5**), same port as **US074**.
- **Persistence** (**US082.6**): extend `RegisteredFlightPlanDTO` / mapper or add **`FLIGHT_PLAN_WEATHER_REF`** join entity keyed by `flight_designator` + sequence/`weather_data_id`. Reuse **`WeatherDataDTO`** table for referenced or newly saved observations.
- Repository contracts depend only on interfaces; **`InMemoryRepositoryFactory`** vs **`JpaRepositoryFactory`** selected by configuration.

Open decisions (to confirm during design review):

- Whether inline weather (Mode B) must reference an existing **AirControlArea** (as in `RegisterWeatherDataService`) or only validate value-object ranges.
- Whether **`weatherPersonEmail`** on inline snapshots uses the pilot email, a system placeholder, or remains mandatory from an existing record only.
- Maximum number of weather entries per plan (single latest vs list per `WeatherDataRefs`).

![Domain Model](svg/DM.svg)

Sources:

- [Domain model (analysis)](./analysis/DM.puml) — excerpt from the [global domain model](../../global-artifacts/puml/DM.puml)
- [US080 register plan](../us_080/readme.md)
- [US085 validate plan](../us_085/design/puml/US085-CD.puml) (downstream re-validation)
- [US074 remote audit pattern](../us_074/readme.md)

## 4. Design

The use case is realized with standard layering:

- **`AddWeatherDataToFlightPlanUI`**: collects flight designator and weather input (existing record id **or** area/date/wind parameters).
- **`AddWeatherDataToFlightPlanController`**: enforces **`PILOT`** role, logs remote request, delegates to service with authenticated pilot email.
- **`AddWeatherDataToFlightPlanService`**: clearance check, load plan, ownership check, resolve/create weather, void test, associate weather, persist via `FlightPlanRepository.saveRegistered`.
- **`FlightPlanRepository`** + **`FlightPlanRepositoryProvider`**: load/save registered plans with weather refs.
- **`WeatherDataRepository`** + **`WeatherDataRepositoryProvider`**: resolve or persist weather observations.
- **`DomainUserRepository`**: active security clearance.
- **`RemoteAccessAuditLog`**: audit port (reuse `LoggingRemoteAccessAuditLog` from **US074**).
- Deploy persistence: **`RegisteredFlightPlanDTO`**, **`FlightPlanWeatherRefDTO`**, **`WeatherDataDTO`**, mappers, Hibernate, **`persistence.xml`**.

### 4.1 Realization

![Class Diagram](svg/class-diagram.svg)
![Sequence Diagram](svg/sequence-diagram.svg)

Sources:

- [Class diagram source](./design/class-diagram.puml)
- [Sequence diagram source](./design/sequence-diagram.puml)

### 4.2 Acceptance Tests (business rules)

The tests below document **business rules** mapped to acceptance criteria, exercised in the **application service** and **domain** layers. Controller tests (auth/audit) and persistence integration tests are listed in §5.

**Test 1:** Add weather by reference to an own tested plan — voids prior test, reverts validated status, and stores the weather reference.

**Refers to Acceptance Criteria:** US082.1, US082.2, US082.3, US082.4, US082.6

```java
@Test
void addWeatherByReferenceForOwnTestedPlan() {
    when(userRepo.hasValidSecurityClearanceForUserEmail(PILOT)).thenReturn(true);
    final FlightPlan plan = testedPlan();
    when(planRepo.findRegisteredByFlightDesignator(DESIGNATOR)).thenReturn(Optional.of(plan));
    when(weatherRepo.findById(7L)).thenReturn(Optional.of(sampleWeather()));
    when(planRepo.saveRegistered(any())).thenAnswer(inv -> inv.getArgument(0));

    final FlightPlan result = service.addWeatherByReference(DESIGNATOR, 7L, PILOT);

    assertEquals(PlanStatus.DRAFT, result.status());
    assertEquals(PlanTestStatus.VOIDED_BY_WEATHER, result.testStatus());
    assertEquals(List.of(7L), result.weatherDataIds());
    verify(planRepo).saveRegistered(any());
}
```

**Source:** `eapli.base/aicontrol.core/src/test/java/eapli/aicontrol/flightplanmanagement/application/AddWeatherDataToFlightPlanServiceTest.java`

**Test 2:** Reject when the pilot has no active security clearance.

**Refers to Acceptance Criteria:** US082.1

```java
@Test
void rejectsWithoutSecurityClearance() {
    when(userRepo.hasValidSecurityClearanceForUserEmail(PILOT)).thenReturn(false);
    assertThrows(IllegalArgumentException.class,
            () -> service.addWeatherByReference(DESIGNATOR, 1L, PILOT));
    verify(planRepo, never()).saveRegistered(any());
}
```

**Source:** `eapli.base/aicontrol.core/src/test/java/eapli/aicontrol/flightplanmanagement/application/AddWeatherDataToFlightPlanServiceTest.java`

**Test 3:** Reject when the flight plan belongs to another pilot.

**Refers to Acceptance Criteria:** US082.2, US082.7

```java
@Test
void rejectsWhenPlanBelongsToOtherPilot() {
    when(userRepo.hasValidSecurityClearanceForUserEmail(PILOT)).thenReturn(true);
    when(planRepo.findRegisteredByFlightDesignator(DESIGNATOR)).thenReturn(Optional.of(
            new FlightPlan(DESIGNATOR, "AI101", "CS-AIS01", LocalDateTime.now(), 100,
                    "other@aisafe.com", PlanStatus.DRAFT, PlanTestStatus.NOT_TESTED)));
    assertThrows(IllegalArgumentException.class,
            () -> service.addWeatherByReference(DESIGNATOR, 1L, PILOT));
}
```

**Source:** `eapli.base/aicontrol.core/src/test/java/eapli/aicontrol/flightplanmanagement/application/AddWeatherDataToFlightPlanServiceTest.java`

**Test 4:** Reject when the flight plan or weather reference does not exist.

**Refers to Acceptance Criteria:** US082.7

```java
@Test
void rejectsWhenPlanNotFound() {
    when(userRepo.hasValidSecurityClearanceForUserEmail(PILOT)).thenReturn(true);
    when(planRepo.findRegisteredByFlightDesignator(DESIGNATOR)).thenReturn(Optional.empty());
    assertThrows(IllegalArgumentException.class,
            () -> service.addWeatherByReference(DESIGNATOR, 1L, PILOT));
}

@Test
void rejectsUnknownWeatherReference() {
    when(userRepo.hasValidSecurityClearanceForUserEmail(PILOT)).thenReturn(true);
    when(planRepo.findRegisteredByFlightDesignator(DESIGNATOR)).thenReturn(Optional.of(draftPlan()));
    when(weatherRepo.findById(5L)).thenReturn(Optional.empty());
    assertThrows(IllegalArgumentException.class,
            () -> service.addWeatherByReference(DESIGNATOR, 5L, PILOT));
}
```

**Source:** `eapli.base/aicontrol.core/src/test/java/eapli/aicontrol/flightplanmanagement/application/AddWeatherDataToFlightPlanServiceTest.java`

**Test 5:** Domain — void prior test result and revert validated plan to draft when weather changes.

**Refers to Acceptance Criteria:** US082.4

```java
@Test
void voidTestDueToWeatherChangeVoidsTestedPlanAndRevertsValidatedStatus() {
    final FlightPlan tested = new FlightPlan(
            "AI9001", "AI101", "CS-AIS01", LocalDateTime.now(), 100,
            "pilot@aisafe.com", PlanStatus.VALIDATED, PlanTestStatus.TESTED);
    final FlightPlan updated = tested.voidTestDueToWeatherChange();

    assertEquals(PlanStatus.DRAFT, updated.status());
    assertEquals(PlanTestStatus.VOIDED_BY_WEATHER, updated.testStatus());
}
```

**Source:** `eapli.base/aicontrol.core/src/test/java/eapli/aicontrol/flightplanmanagement/domain/FlightPlanTest.java`

**Test 6:** Domain — associate weather reference on the plan aggregate.

**Refers to Acceptance Criteria:** US082.3, US082.6

```java
@Test
void associateWeatherDataIdAppendsReference() {
    final FlightPlan plan = new FlightPlan(
            "AI9003", "AI101", "CS-AIS01", LocalDateTime.now(), 100,
            "pilot@aisafe.com", PlanStatus.DRAFT, PlanTestStatus.NOT_TESTED);
    final FlightPlan updated = plan.associateWeatherDataId(42L);

    assertEquals(List.of(42L), updated.weatherDataIds());
    assertEquals(List.of(), plan.weatherDataIds());
}
```

**Source:** `eapli.base/aicontrol.core/src/test/java/eapli/aicontrol/flightplanmanagement/domain/FlightPlanTest.java`

**Test 7:** Controller — authorized pilot request is audited and delegated to the service.

**Refers to Acceptance Criteria:** US082.1, US082.5

```java
@Test
void addWeatherByReferenceDelegatesWhenAuthorized() {
    // ... authz session with PILOT role ...
    final FlightPlan result = controller.addWeatherByReference("AI9001", 3L);
    verify(auditLog).logRemoteRequest("pilot@aisafe.com", "addWeatherDataToFlightPlan",
            "designator=AI9001, weatherDataId=3");
}
```

**Source:** `eapli.base/aicontrol.core/src/test/java/eapli/aicontrol/flightplanmanagement/application/AddWeatherDataToFlightPlanControllerTest.java`

## 5. Implementation

Main classes and paths in the repository:

| Layer | Files |
|--------|-------|
| UI (console) | `eapli.base/aicontrol.app.backoffice.console/.../flightplan/AddWeatherDataToFlightPlanUI.java` |
| Menu | `eapli.base/aicontrol.app.backoffice.console/.../presentation/MainMenu.java` (Flight Plans submenu) |
| Application | `AddWeatherDataToFlightPlanController.java`, `AddWeatherDataToFlightPlanService.java`, `FlightPlanRepositoryProvider.java` |
| Domain | `FlightPlan.java` (`associateWeatherDataId`, `voidTestDueToWeatherChange`, `weatherDataIds`) |
| Repository contracts | `FlightPlanRepository` (`findRegisteredByFlightDesignator`, `saveRegistered`), `WeatherDataRepository` (`findById`, `saveReturningId`), `DomainUserRepository` (`hasValidSecurityClearanceForUserEmail`) |
| Remote audit | `RemoteAccessAuditLog`, `LoggingRemoteAccessAuditLog` (reused from **US074**) |
| Persistence (InMemory) | `InMemoryFlightPlanRepository`, `InMemoryWeatherDataRepository` via `InMemoryRepositoryFactory` |
| Persistence (JPA) | `JpaFlightPlanRepository`, `JpaWeatherDataRepository` via `JpaRepositoryFactory` |
| DTO / Mapper | `RegisteredFlightPlanDTO` + `RegisteredFlightPlanMapper`; `FlightPlanWeatherRefDTO` + `FlightPlanWeatherRefId`; `WeatherDataDTO` + `WeatherDataMapper` |
| JPA config | `META-INF/persistence.xml` — registers `FlightPlanWeatherRefDTO` |

**Input mode implemented:** reference to an existing **`WeatherData`** record by id (UI browses observations via **US043** `ConsultWeatherDataController`).

**Unit / integration tests:**

| Scope | Files |
|--------|-------|
| Service | `AddWeatherDataToFlightPlanServiceTest.java` |
| Controller | `AddWeatherDataToFlightPlanControllerTest.java` |
| Domain | `FlightPlanTest.java` |
| InMemory integration | `AddWeatherDataToFlightPlanIntegrationTest.java` |
| Persistence | `JpaWeatherDataRepositoryTest.java`, `RegisteredFlightPlanMapperTest.java` |

## 6. Integration / Demonstration

Run from `eapli.base`:

```bash
mvn -B -pl aicontrol.app.backoffice.console -am verify
```

JaCoCo gate (domain + application ≥ 90%) is enforced on `aicontrol.core`; quick local check:

```bash
mvn -B -pl aicontrol.core -am verify -Dmaven.javadoc.skip=true
```

**Console demo (backoffice):**

1. Start the backoffice console application.
2. Authenticate as a **Pilot** with active security clearance (bootstrap example: see project bootstrap data).
3. Register a flight plan (**US080**) where you are the assigned pilot, or use an existing plan.
4. Optionally consult weather data (**US043**) to obtain a valid observation id.
5. Open **Flight Plans > Add weather to my flight plan**.
6. Enter your flight designator and select an existing weather observation id.
7. Confirm `PlanTestStatus` becomes **VOIDED_BY_WEATHER** (if previously tested) and `weatherDataIds` includes the selected id.

**Remote (TCP / Air Transport Company App):** `AddWeatherDataToFlightPlanController` is the use-case entry point; remote requests are logged via `RemoteAccessAuditLog` before delegation to the service.

## 7. Observations

- US082 **extends** the **US080** `FlightPlan` aggregate; it does not apply to **US121** `ImportedFlightPlan` file-import summaries.
- **`PlanTestStatus.VOIDED_BY_WEATHER`** already exists in the domain model — US082 is the story that transitions into this state.
- Re-validation after weather change belongs to **US085**; US082 only resets plan/test status and stores the association.
- Weather references are persisted in **`FLIGHT_PLAN_WEATHER_REF`** (JPA) alongside **`REGISTERED_FLIGHT_PLAN`**; domain classes stay persistence-agnostic.
- Related: **US080** (registered plans), **US043** (consult weather), **US074** (remote audit pattern), **US085** (downstream validation).
