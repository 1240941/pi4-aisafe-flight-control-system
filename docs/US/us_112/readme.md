# US 112

## 1. Context

US112 introduces **monthly statistics report generation** for **Flight Control Operators (FCO)**.
The design is **foundational**: future report types (compliance, incident, etc.) should reuse the same
**branding**, **section structure**, and **generator/renderer** ports while each type supplies its own
data collection, sections, and graphics.

The use case is **read-only**: it aggregates operational data from existing aggregates
(**registered flight plans** US080, **pilot roster** US075/US077, **flight routes** US010) and renders
a branded console report for a selected calendar month.

### 1.1 List of issues

Analysis:

- Define a **report aggregate** (`Report`, `ReportSection`, `ReportMetric`, `ReportChart`) independent of persistence.
- Introduce **`ReportGenerator`** / **`ReportRenderer`** ports so future report types plug in consistently.
- Centralize **branding** in **`ReportTemplate`** (organization name, logo resource, footer).
- Clarify statistics scope: **registered** plans with departures in the period (US080 table), current pilot roster snapshot, active routes count.
- Distinguish **US080 registered `FlightPlan`** from **US121 imported** summaries (only registered plans count).

Design:
- `GenerateMonthlyStatisticsReportController` + `GenerateMonthlyStatisticsReportService` in `reporting.application`.
- Domain: **`MonthlyStatisticsReportGenerator`** implements **`ReportGenerator`**; **`ConsoleReportRenderer`** implements **`ReportRenderer`**.
- Read-only **`MonthlyStatisticsRepository`** with aggregation queries over flight plans, pilots, and routes.
- **`MonthlyStatisticsRepositoryProvider`** resolves repository from configured **`RepositoryFactory`**.
- Persistence: **`InMemoryMonthlyStatisticsRepository`** (dev/tests) or **`JpaMonthlyStatisticsRepository`** (deploy) via **`RegisteredFlightPlanDTO`**, **`PilotDTO`**, **`FlightRouteDTO`**.
- Console UI under **Reports >** for `FLIGHT_CONTROL_OPERATOR`.

Implement:
- Collect year/month from UI; validate **`ReportPeriod`** (month 1–12, year 2000–2100).
- Build three sections: flight plan activity, network readiness, pilot roster snapshot.
- Apply shared branding before rendering; output formatted text to console.
- Reuse framework auth (`ensureAuthenticatedUserHasAnyOf(FLIGHT_CONTROL_OPERATOR)`).

Test:
- Domain tests for `ReportPeriod`, value objects, `ReportTemplate`, `ConsoleReportRenderer`, `MonthlyStatisticsReportGenerator`.
- Service tests for branding pipeline, invalid period, dependency validation.
- Controller tests for authorization.
- Integration tests with in-memory repositories (`GenerateMonthlyStatisticsReportServiceIntegrationTest`).
- Persistence tests: `InMemoryMonthlyStatisticsRepositoryTest`, `JpaMonthlyStatisticsRepositoryTest`, `MonthlyStatisticsRepositoryProviderIntegrationTest`.

## 2. Requirements

**US112** As a Flight Control Operator, I want to generate a monthly statistics report.

Each report type is expected to have its own data collection, sections, and graphics, while sharing
consistent branding and output structure.

**Acceptance Criteria:**

- US112.1 Only **`FLIGHT_CONTROL_OPERATOR`** may generate the monthly statistics report.
- US112.2 The operator supplies **year** and **month** for the reporting period.
- US112.3 Invalid period values are rejected (month outside 1–12 or year outside supported range).
- US112.4 The report uses **consistent AIControl branding** via **`ReportTemplate`** (header, footer, logo reference).
- US112.5 The report contains **three sections**: flight plan activity, network readiness, pilot roster snapshot.
- US112.6 Flight plan statistics count **registered** plans with departures in the selected month, grouped by **`PlanStatus`**.
- US112.7 Pilot statistics reflect the **current roster snapshot** (`PilotStatus.ACTIVE` / `INACTIVE`).
- US112.8 Route statistics count **`RouteStatus.ACTIVE`** flight routes.
- US112.9 The report is **rendered to console output** with metrics and bar-chart summaries.

**Dependencies:**

- `US030` (authentication/authorization).
- `US010` / route management (`FlightRoute`, `RouteStatus`).
- `US075` / `US077` (pilot roster, `PilotStatus`).
- `US080` (registered flight plans with `departureDateTime`, `PlanStatus`).

## 3. Analysis

US112 is a **read** use case: an **FCO** selects a calendar month and the system builds a
**`Report`** of type **`MONTHLY_STATISTICS`** by querying read-only statistics aggregates,
applying shared branding, and rendering console output.

Main analysis decisions:

- Only **`FLIGHT_CONTROL_OPERATOR`** may generate; enforce `ensureAuthenticatedUserHasAnyOf` before collection.
- **`Report`** is a domain aggregate (not persisted); reports are generated on demand.
- **`ReportGenerator`** collects type-specific data; **`ReportRenderer`** formats output — foundation for future `COMPLIANCE`, `INCIDENT` types.
- **`ReportTemplate.applyBranding`** ensures all report types share the same visual identity.
- Statistics repository queries **registered** flight plans only (US080); imported DSL plans (US121) are excluded.
- Pilot and route counts are **global snapshots** (not filtered by company) for operational overview.
- Repository contracts depend only on interfaces; storage is selected by **`RepositoryFactory`** configuration.

Supporting artifacts:

- Domain model: `docs/US/us_112/analysis/puml/US112-DM.puml`
- Full domain model reference: `docs/US/us_010/puml/DM.puml`

## 4. Design

The use case is realized with standard layering:

- `GenerateMonthlyStatisticsReportUI`: collects year and month; displays rendered report or error.
- `GenerateMonthlyStatisticsReportController`: enforces FCO role, delegates to the service.
- `GenerateMonthlyStatisticsReportService`: validates period, orchestrates collect → brand → render pipeline.
- `MonthlyStatisticsReportGenerator`: queries **`MonthlyStatisticsRepository`** and builds **`Report`** sections with metrics and charts.
- `ReportTemplate`: applies default **`ReportBranding`** to any report type.
- `ConsoleReportRenderer`: formats header, sections, metrics, charts, and footer for console output.
- `MonthlyStatisticsRepositoryProvider` → `PersistenceContext.repositories().monthlyStatistics()` (**InMemory** or **Jpa**).
- Deploy persistence: JPQL aggregates on **`RegisteredFlightPlanDTO`**, **`PilotDTO`**, **`FlightRouteDTO`** + PostgreSQL.

### 4.1 Realization

![Class Diagram](./design/svg/US112-CD.svg)
![Sequence Diagram](./design/svg/US112-SD.svg)

Direct links:
- [Domain model SVG](./analysis/svg/US112-DM.svg)
- [Class diagram SVG](./design/svg/US112-CD.svg)
- [Sequence diagram SVG](./design/svg/US112-SD.svg)

PlantUML sources:
- [Domain model source](./analysis/puml/US112-DM.puml)
- [Class diagram source](./design/puml/US112-CD.puml)
- [Sequence diagram source](./design/puml/US112-SD.puml)

### 4.2 Acceptance Tests

**Test 1:** Generator builds three sections from repository statistics.  
**Refers to:** US112.5, US112.6, US112.7, US112.8

```java
@Test
void collectBuildsThreeSectionsFromStatistics() {
    final Map<PlanStatus, Long> plans = new EnumMap<>(PlanStatus.class);
    plans.put(PlanStatus.DRAFT, 2L);
    plans.put(PlanStatus.VALIDATED, 1L);
    final Map<PilotStatus, Long> pilots = new EnumMap<>(PilotStatus.class);
    pilots.put(PilotStatus.ACTIVE, 5L);
    pilots.put(PilotStatus.INACTIVE, 1L);

    when(repository.countRegisteredPlansByStatusInPeriod(2026, 6)).thenReturn(plans);
    when(repository.countDeparturesInPeriod(2026, 6)).thenReturn(3L);
    when(repository.countPilotsByRosterStatus()).thenReturn(pilots);
    when(repository.countActiveRoutes()).thenReturn(4L);

    final Report report = generator.collect(new ReportPeriod(2026, 6));

    assertEquals(ReportType.MONTHLY_STATISTICS, report.type());
    assertEquals(3, report.sections().size());
    assertEquals("Flight plan activity", report.sections().get(0).title());
    assertEquals("Network readiness", report.sections().get(1).title());
    assertEquals("Pilot roster snapshot", report.sections().get(2).title());
}
```

**Test 2:** Service applies branding and renders output.  
**Refers to:** US112.4, US112.9

```java
@Test
void generateAppliesBrandingAndRendersOutput() {
    when(generator.collect(any(ReportPeriod.class))).thenReturn(draft);
    when(renderer.render(any(Report.class))).thenReturn("rendered-report");

    final String output = service.generate(2026, 6);

    assertTrue(output.contains("rendered-report"));
    final ArgumentCaptor<Report> captor = ArgumentCaptor.forClass(Report.class);
    verify(renderer).render(captor.capture());
    assertEquals(ReportTemplate.defaultBranding(), captor.getValue().branding());
}
```

**Test 3:** Rejects invalid reporting period.  
**Refers to:** US112.3

```java
@Test
void generateRejectsInvalidPeriod() {
    final GenerateMonthlyStatisticsReportService service =
            new GenerateMonthlyStatisticsReportService(mock(MonthlyStatisticsRepository.class));

    assertThrows(IllegalArgumentException.class, () -> service.generate(2026, 13));
}
```

**Test 4:** Controller enforces FCO authorization.  
**Refers to:** US112.1

```java
@Test
void generateDelegatesWhenAuthorized() {
    doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.FLIGHT_CONTROL_OPERATOR);
    when(service.generate(2026, 6)).thenReturn("report-output");

    assertEquals("report-output", controller.generate(2026, 6));
    verify(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.FLIGHT_CONTROL_OPERATOR);
    verify(service).generate(2026, 6);
}
```

**Test 5:** Console renderer includes branding, sections, and footer.  
**Refers to:** US112.4, US112.9

```java
@Test
void renderIncludesBrandingSectionsAndFooter() {
    final Report report = Report.builder(ReportType.MONTHLY_STATISTICS, new ReportPeriod(2026, 6))
            .generatedAt(Instant.parse("2026-06-15T10:00:00Z"))
            .branding(ReportTemplate.defaultBranding())
            .section(ReportSection.builder("Flight plan activity")
                    .narrative("Monthly activity.")
                    .metric("DEPARTURES", "Scheduled departures", "3")
                    .chart(new ReportChart("BAR", "Plans by status",
                            List.of("DRAFT", "VALIDATED"), List.of(2.0, 1.0)))
                    .build())
            .build();

    final String output = renderer.render(report);

    assertTrue(output.contains("AIControl"));
    assertTrue(output.contains("MONTHLY_STATISTICS"));
    assertTrue(output.contains("2026-06"));
    assertTrue(output.contains("operational reporting"));
}
```

**Test 6:** In-memory integration produces branded report from registered plans.  
**Refers to:** US112.4, US112.5, US112.6, US112.9

```java
@Test
void generateProducesBrandedConsoleReport() {
    flightPlans.saveRegistered(new FlightPlan(
            "AI112-INT", "AI101", "CS-ALS01",
            LocalDateTime.of(2026, 6, 12, 10, 0), 3000,
            "pilot@alsafe.com", PlanStatus.DRAFT, PlanTestStatus.NOT_TESTED));

    final String output = service.generate(2026, 6);

    assertTrue(output.contains("MONTHLY_STATISTICS"));
    assertTrue(output.contains("2026-06"));
    assertTrue(output.contains("AIControl"));
    assertTrue(output.contains("Flight plan activity"));
}
```

## 5. Implementation

Application (`aicontrol.core`):

- `GenerateMonthlyStatisticsReportController`, `GenerateMonthlyStatisticsReportService`, `MonthlyStatisticsRepositoryProvider`
- Domain (`reporting.domain`): `Report`, `ReportType`, `ReportPeriod`, `ReportBranding`, `ReportSection`, `ReportMetric`, `ReportChart`, `ReportGenerator`, `ReportRenderer`, `ReportTemplate`, `MonthlyStatisticsReportGenerator`, `ConsoleReportRenderer`
- `MonthlyStatisticsRepository` interface (`reporting.repositories`)

Persistence (`aicontrol.persistence.impl`):

- `InMemoryMonthlyStatisticsRepository` / `JpaMonthlyStatisticsRepository`
- Factory wiring: `InMemoryRepositoryFactory.monthlyStatistics()` / `JpaRepositoryFactory.monthlyStatistics()`
- JPA queries aggregate **`RegisteredFlightPlanDTO`** (by `departureDateTime` and `planStatus`), **`PilotDTO`** (by `pilotStatus`), **`FlightRouteDTO`** (active routes)

Presentation:

- `GenerateMonthlyStatisticsReportUI` (Reports menu)

## 6. Integration / Demonstration

Run from `eapli.base`:

```bash
mvn -B -pl aicontrol.app.backoffice.console -am verify
```

US112-focused tests:

```bash
mvn -B -pl aicontrol.core -am "-Dtest=eapli.aicontrol.reporting.**" test
mvn -B -pl aicontrol.persistence.impl -am "-Dtest=eapli.aicontrol.reporting.application.*,eapli.aicontrol.persistence.impl.inmemory.InMemoryMonthlyStatisticsRepositoryTest,eapli.aicontrol.persistence.impl.jpa.JpaMonthlyStatisticsRepositoryTest" test
```

Demo:

1. Login as FCO (`fco.lis@aicontrol.local` / `Password1`).
2. **Reports > Monthly statistics report**.
3. Enter year (e.g. `2026`) and month (e.g. `6`).
4. Console displays branded report with flight plan, route, and pilot sections.

## 7. Observations

- US112 establishes the **reporting foundation** (`ReportGenerator`, `ReportRenderer`, `ReportTemplate`); future types add new generators while reusing branding and rendering.
- Only **US080 registered** flight plans contribute to monthly departure statistics; **US121 imported** summaries are excluded.
- Pilot and route snapshots are **global** (all companies); company-scoped filtering may be added in future report types.
- Diagrams reflect **InMemory** dev + **JPA/PostgreSQL** deploy (same pattern as US073/US080/US077).
- JaCoCo gate in `aicontrol.core` applies to `**/domain/**` and `**/application/**`; US112 tests target the `reporting` package for >90% line coverage on this use case.
