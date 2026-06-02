# US042 — Import bulk weather data

## 1. Context

US042 allows a **Weather Person** to import **many weather observations in one operation** from a structured file (CSV as primary deliverable per AC2). The feature builds on **US041** (single registration), **US050** (air control areas must already exist), and **US030** (authentication and `WEATHER_PERSON` role).

The client provides **two example weather data sources** (different providers / feeds), each illustrated by an **Excel workbook**:

| Source name (informal) | Role |
|------------------------|------|
| **Happy Weather** | Example provider A — sample bulk file with “normal” observations |
| **Crazy Weather** | Example provider B — **another** provider, not “invalid file” |

Each workbook has **two sheets**:

1. **Air Control Area** — area id and geographic corners (bounding rectangle).
2. **Weather observations** — rows scoped to an ACA (`ACA` column), sub-region coordinates, altitude band, wind, calendar day, and time window.

### 1.1 List of issues (analysis backlog)

| # | Topic | Decision needed |
|---|--------|-----------------|
| A1 | **Excel vs CSV (AC2)** | AC2 mandates **CSV** for initial development; Excel is the **reference data shape** from the client — implement `CsvWeatherImportParser` first; add `ExcelWeatherImportParser` later or document “export Excel → CSV” for demos. |
| A2 | **Sheet 1 (ACA definition)** | Bulk import must **not** replace US050. Sheet 1 is used to **validate** that referenced ACA ids exist (AC4) and, optionally, that corner coordinates match the registered `RectangularExtent` within tolerance. |
| A3 | **Sheet 2 → `WeatherData`** | Excel rows carry **more attributes** than current US041 `WeatherData` (altitude band, sub-rectangle, time window, wind in **knots**). Team must either **extend the aggregate** or define a **canonical CSV mapping** into the current model (see §3.4). |
| A4 | **`dataSourceId` (US010 / US011)** | Global DM mentions `dataSourceId` for aggregation (AC3); US041 implementation does not persist it yet. US042 should introduce **`DataSourceId`** (e.g. `BULK_CSV`, file name, future provider code) on each imported row or on the import batch. |
| A5 | **TCP client (AC5)** | Same pattern as US041.3: dedicated **TCP presentation** is a separate adapter; **application API** (`BulkImportWeatherDataService`) must be reusable from console and from a future socket client without DB access on the client. |
| A6 | **Partial success** | Define policy: **all-or-nothing** vs **commit valid rows + report errors**. Recommendation: **no persist** if any row fails validation (transactional bulk), unless PO requests partial import. |
| A7 | **Happy vs Crazy Weather** | Treat as **two `dataSourceId` values** (e.g. `HAPPY_WEATHER`, `CRAZY_WEATHER`) when importing; same parser format, different provenance. Validation-error fixtures are **not** named after these providers. |

---

## 2. Requirements

**US042** As a Weather Person, I want to import bulk weather data into the system.

### Acceptance criteria (mapping)

| AC | Summary | Analysis conclusion |
|----|---------|---------------------|
| **AC1** | RBAC: only Weather Person; authenticated | Reuse `AuthorizationService.ensureAuthenticatedUserHasAnyOf(WEATHER_PERSON)` in `BulkImportWeatherDataController`; observer email from **session** (same as US041). |
| **AC2** | CSV primary; multiple records per operation | `WeatherImportParser` interface; `CsvWeatherImportParser` implementation; `BulkImportWeatherDataService.importFromCsv(path, observerEmail)`. |
| **AC3** | Extensible providers; aggregate sources | Parser + `WeatherDataProvider` (strategy) abstractions; `dataSourceId` on import; no hard-coded single vendor in domain. |
| **AC4** | Valid ACA; link to Weather Person | Per row: `AirControlAreaRepository.findByAreaCode`; set `WeatherPersonEmail` from authenticated user (not from file). |
| **AC5** | TCP client; no client DB | Application service in `aicontrol.core`; persistence only server-side; TCP module later calls same service. |
| **AC6** | Validate file; clear errors | `BulkWeatherImportResult` with `ImportIssue` list (line, column, code, message) — mirror `lprog-core-flight-dsl` / import patterns. |
| **AC7** | Persist; consistent with aggregate | Reuse `WeatherDataRepository`; optional `saveAll` or transactional loop; align with `WeatherData` invariants. |

### Dependencies / references

| Reference | Use in US042 |
|-----------|----------------|
| **US030** | AuthN / AuthZ |
| **US031** | Weather Person users |
| **US041** | `WeatherData` aggregate, `RegisterWeatherDataService` patterns |
| **US050** | Air control area master data |
| **US010** `DM.puml` | Cross-aggregate rules (`WeatherData` → `AirControlArea`, `WeatherPerson`) |
| **US011** | Richer weather registration narrative (`dataSourceId`, duplicate rules) |
| Excel samples | **Happy Weather** and **Crazy Weather** provider examples (add `.xlsx` under `fixtures/` when available); CSV placeholders in repo |

---

## 3. Analysis

### 3.1 Use case summary

**Actor:** Weather Person (authenticated).

**Goal:** Upload/import a file containing many weather records for one or more air control areas.

**Preconditions:**

- User has role `WEATHER_PERSON`.
- Each `ACA` / area code referenced in the file already exists (`US050`).

**Postconditions (success):**

- All valid rows are persisted as `WeatherData` (or extended model agreed in §3.4).
- Each record carries the **importer’s email** for audit (AC4).
- Each record is associated with a **data source** identifier for future aggregation (AC3).

**Failure:**

- File structure invalid → no persist; user receives structured errors (AC6).

### 3.2 Difference from US041

| Aspect | US041 | US042 |
|--------|-------|-------|
| Granularity | One observation per interaction | Many observations per file |
| Input | Console form | CSV file (Excel as reference) |
| Validation | Per-field UI | Schema + semantic batch validation |
| Service | `RegisterWeatherDataService` | New `BulkImportWeatherDataService` (orchestration) |
| Auth | Controller | Same role; same session email rule |

US041 remains the **single-record** API; US042 **reuses** its domain invariants and area lookup, but must not duplicate business rules in the parser.

### 3.3 Excel reference layout (informal specification)

#### Sheet 1 — Air Control Area

| Column | Meaning |
|--------|---------|
| `ID` | Air control area code (e.g. `121`) — maps to `AreaCode` / `AirControlArea.areaCode` |
| `Lat.`, `Long.` (×2) | Two corners of the control rectangle (same semantics as `RectangularExtent` / US050) |

**Analysis:** Treat as **optional validation sheet** when present in Excel imports. For **CSV-only** phase, either:

- omit sheet 1 (ACA must already exist in DB), or
- supply a separate one-row CSV `area-metadata.csv` in a later iteration.

Do **not** auto-create ACA during US042 (out of scope; conflicts with US050 ownership).

#### Sheet 2 — Weather rows (core data)

| Column (Excel) | Interpretation |
|----------------|----------------|
| `ACA` | Area code — must exist |
| `Lat.`, `Long.` (×2) | Sub-region within ACA (geographic cell for the observation) |
| `Alt_inf (ft)`, `Alt_Sup (ft)` | Altitude band for the observation |
| `Direction (degree)` | Wind direction → `WindDirectionDegrees` |
| `Value (knot)` | Wind speed in knots → convert to `WindSpeedMetersPerSecond` (× 0.514444) |
| `Day` | Calendar date (e.g. `6/22/2026`) |
| `Star`, `End` | Time window start/end on that day |

**Analysis:** One Excel row = **one logical weather observation** with spatial and temporal scope richer than US041’s single `LocalDateTime`.

### 3.4 Mapping Excel / CSV → `WeatherData` (team decision)

**Current implementation** (`US041`):

- `areaCode`, `observationDate` (`LocalDateTime`), `windDirection` [0,360], `windSpeed` (m/s), `weatherPersonEmail`.

**Gap:** Excel adds altitude band, sub-rectangle, time interval, and knots.

**Recommended phased approach (TDD-friendly):**

| Phase | Scope | Mapping |
|-------|--------|---------|
| **P1 — CSV MVP (AC2)** | Columns aligned with **persisted** model | `area_code,observation_at,wind_direction_deg,wind_speed_mps` (+ optional `data_source_id`); wind already in m/s in CSV |
| **P2 — Excel parity** | Extend aggregate | Add VOs: `AltitudeBand`, `GeoCell` (or reuse `RectangularExtent`), `ObservationTimeWindow`; extend H2 table |
| **P3 — Sheet 1 validation** | Import workbook | Validate ACA corners vs `AirControlArea.geographicExtent` |

**Provisional mapping for full Excel row (P2 target):**

```text
observationDate  := Day + Star (or midpoint of Star–End)
windDirection    := Direction (degree)
windSpeed (m/s)  := Value (knot) × 0.514444
areaCode         := ACA
weatherPersonEmail := session user (never from file)
dataSourceId     := "BULK_EXCEL:" + fileName (or batch id)
// P2 extensions:
altitudeBand     := Alt_inf .. Alt_Sup
geoCell          := four lat/long columns
validUntil       := Day + End (optional)
```

Until P2, each provider’s Excel (Happy Weather, Crazy Weather) may be converted to **P1 CSV** for automated tests, tagging imports with the matching **`dataSourceId`**.

### 3.5 Proposed CSV schema (initial development — AC2)

UTF-8, header row, comma-separated:

```csv
area_code,observation_at,wind_direction_deg,wind_speed_mps
121,2026-06-22T05:00:00,90,12.86
121,2026-06-22T05:00:00,105,9.26
```

Notes:

- `observation_at`: ISO-8601 local date-time (consistent with US041 console).
- `wind_speed_mps`: already metric (convert from Excel knots when building fixtures).
- Multiple rows per area and timestamp allowed unless product defines uniqueness (US011 suggests uniqueness on area + date + **source** — enforce in P1 via `dataSourceId` + `observation_at` + `area_code` if required).

### 3.6 Validation layers (AC6)

| Layer | Responsibility | Examples |
|-------|----------------|----------|
| **Lexical / file** | Parser | Missing header, wrong delimiter, empty file |
| **Structural** | Schema validator | Unknown columns, wrong types, unparseable date |
| **Semantic** | Domain + repositories | Unknown ACA; wind out of range; ACA not in DB; optional corner mismatch (sheet 1) |
| **Persistence** | Repository / transaction | SQL errors wrapped as import failure |

Each issue → `ImportIssue(row, column, phase, message)`.

### 3.6b Weather data sources (client clarification)

Per client Q&A on AC3:

- A **weather data source** is primarily the **provenance** of a batch (e.g. **Happy Weather** vs **Crazy Weather** as different providers), stored as **`dataSourceId`** on each observation.
- The **import channel** (CSV file now, API later) is separate: two providers can both use the same CSV schema.
- **Mandatory:** support client-provided **files**; **optional later:** API adapters calling external systems.

```text
Happy Weather Excel/CSV  ──► dataSourceId = HAPPY_WEATHER  ──► WeatherData rows
Crazy Weather Excel/CSV  ──► dataSourceId = CRAZY_WEATHER  ──► WeatherData rows
Future MetOffice API     ──► dataSourceId = MET_OFFICE     ──► same bulk import service
```

### 3.7 Architecture sketch (AC3, AC5, AC7)

```text
[TCP client | Console UI] 
        → BulkImportWeatherDataController  (AC1)
        → BulkImportWeatherDataService
              → WeatherImportParser (interface)     ← AC3: CSV now, Excel/API later
              → CsvWeatherImportParser
              → SemanticValidator (bulk rules)
              → AirControlAreaRepository          ← AC4 cross-aggregate
              → WeatherDataRepository.save*       ← AC7
        → BulkWeatherImportResult (issues | count | ok)
```

- **No** JDBC / JPA on client (AC5).
- **Parser interface** allows new external providers (AC3) without changing controller.
- **Aggregation** (future): query by `dataSourceId` and area/time; out of scope for import itself.

### 3.8 Domain model (analysis)

See [`analysis/puml/US042-DM.puml`](analysis/puml/US042-DM.puml).

Main points:

- **`WeatherData`** remains the aggregate root (US010 / US041).
- **`BulkWeatherImport`** is an **application process**, not necessarily an aggregate — unless we model `ImportBatch` for audit (optional record: `importId`, `importedAt`, `fileName`, `importerEmail`, `recordCount`).
- Cross-aggregate references by **id only** (`areaCode`, `weatherPersonEmail`), per US010 G2/G6.

### 3.9 Cross-aggregate rules (AC4)

| Rule | Enforcement |
|------|-------------|
| ACA must exist | `areaRepository.findByAreaCode(code).isPresent()` before building `WeatherData` |
| Importer traceability | `weatherPersonEmail` = authenticated session email; **ignore** any email column in file |
| Weather Person role | Controller `ensureAuthenticatedUserHasAnyOf(WEATHER_PERSON)` |
| Consistency with ACA geography (optional P2) | If file includes corners, check point/cell inside `AirControlArea.geographicExtent` |

### 3.10 Test strategy (TDD — next steps)

Write failing tests **before** production code, in this order:

1. **Domain / VO** — knot→m/s converter; extended VOs if P2 approved.
2. **`CsvWeatherImportParserTest`** — import from Happy Weather CSV; import from Crazy Weather CSV; structural errors via `invalid-import-sample.csv`.
3. **`BulkImportWeatherDataServiceTest`** — mocks: unknown ACA, invalid wind, success saves N rows.
4. **`BulkImportWeatherDataControllerTest`** — forbidden role, session email passed to service.
5. **`H2WeatherDataRepositoryTest`** — bulk insert or repeated `save` (if `saveAll` added).
6. Integration (optional) — import CSV against H2 with bootstrapped ACA `121` or `PT_NORTH`.

Fixtures under `docs/US/us_042/fixtures/`:

| File | Meaning |
|------|---------|
| `happy-weather.csv` | **Happy Weather** provider — valid rows (P1 columns; replace when client CSV arrives) |
| `crazy-weather.csv` | **Crazy Weather** provider — valid rows from the other source (not invalid data) |
| `invalid-import-sample.csv` | Deliberately bad rows for AC6 (unknown ACA, bad date, invalid wind) |
| `*.xlsx` (optional) | Client Excel per provider |

### 3.11 Acceptance test outline (for §4.2 later)

| Test | AC |
|------|-----|
| Weather Person can import valid CSV; N rows persisted | AC2, AC7 |
| Non–Weather Person rejected | AC1 |
| Unauthenticated rejected | AC1 |
| Unknown `area_code` → error, zero persist (all-or-nothing) | AC4, AC6 |
| Invalid wind direction/speed → row-level message | AC6 |
| Malformed CSV → structural error | AC6 |
| Each saved row has session user email | AC4 |
| Import two provider files (Happy + Crazy) with distinct `dataSourceId`; records coexist | AC3, AC7 |
| Parser interface allows second stub implementation (extensibility smoke test) | AC3 |

---

## 4. Design

### 4.1. Realization

![class diagram](./design/svg/US042-CD.svg "Class Diagram")
![sequence diagram](./design/svg/US042-SD.svg "Sequence Diagram")

Direct links:

- [Domain model SVG](./analysis/svg/US042-DM.svg) — *generate from* [`analysis/puml/US042-DM.puml`](analysis/puml/US042-DM.puml) if missing
- [Class diagram SVG](./design/svg/US042-CD.svg)
- [Sequence diagram SVG](./design/svg/US042-SD.svg)

PlantUML sources:

- [Domain model source](./analysis/puml/US042-DM.puml)
- [Class diagram source](./design/puml/US042-CD.puml)
- [Sequence diagram source](./design/puml/US042-SD.puml)

Regenerate design SVG: `java -jar libs/plantuml.jar -tsvg -o docs/US/us_042/design/svg docs/US/us_042/design/puml/US042-CD.puml docs/US/us_042/design/puml/US042-SD.puml`

US042 realization (same layering as **US041**):

- `BulkImportWeatherDataUI` — console I/O (provider id + CSV path).
- `BulkImportWeatherDataController` — `WEATHER_PERSON` + observer email from `AuthorizationService.session()`.
- `BulkImportWeatherDataService` — parse, validate ACA per row, build `WeatherData`, all-or-nothing persist.
- `WeatherImportParser` / `CsvWeatherImportParser` — file structure and row extraction (AC2, AC3).
- `BulkWeatherImportResult` + `ImportIssue` — import outcome (AC6); not a domain aggregate.
- Reuse `WeatherDataRepository`, `AirControlAreaRepository`; extend aggregate with `DataSourceId` (AC3).

**SSD highlights:**

- Console path: `BulkImportWeatherDataUI` → `BulkImportWeatherDataController` → `BulkImportWeatherDataService`.
- **AC1:** `ensureAuthenticatedUserHasAnyOf(WEATHER_PERSON)`; **observer email** from session.
- **AC2/AC3:** `WeatherImportSource` / `CsvWeatherImportParser`; `dataSourceId` (provider) on each row.
- **AC4:** `AirControlAreaRepository.findByAreaCode` per row.
- **AC6:** `BulkWeatherImportResult` + `ImportIssue`; all-or-nothing on semantic failure.
- **AC7:** `WeatherDataRepository.save` for each valid row.
- **AC5:** not in SD (deferred); same `BulkImportWeatherDataController` / service reused later by a TCP adapter — documented in §3.7 / §7.

### 4.2. Acceptance Tests

*To be written during implementation (TDD). See §3.11.*

---

## 5. Implementation

*Not started — follow TDD after design sign-off.*

Expected packages (preview):

- `eapli.aicontrol.weatherdatamanagement.application` — `BulkImportWeatherDataController`, `BulkImportWeatherDataService`, `BulkWeatherImportResult`, `ImportIssue`
- `eapli.aicontrol.weatherdatamanagement.imports` — `WeatherImportParser`, `CsvWeatherImportParser`
- Reuse `WeatherData`, `WeatherDataRepository`, `AirControlAreaRepository`

---

## 6. Integration / demonstration

*Pending.*

Preview:

1. Login as `weather@aicontrol.local` (bootstrap).
2. Ensure ACA `121` or `PT_NORTH` exists.
3. Run bulk import for **Happy Weather** (`happy-weather.csv`, `dataSourceId = HAPPY_WEATHER`).
4. Run bulk import for **Crazy Weather** (`crazy-weather.csv`, `dataSourceId = CRAZY_WEATHER`).
5. Verify rows in `WEATHER_DATA` (H2), distinguishable by `data_source_id` when persisted.

---

## 7. Observations

- **US041** already documents TCP as future work; US042 AC5 follows the same split: **core first**, TCP adapter later.
- Excel **knots** vs domain **m/s** must be explicit in conversion to avoid simulation bugs.
- Align with US011 duplicate rule when introducing `dataSourceId`.
- Add Excel binaries per provider (Happy Weather, Crazy Weather) when available from the client.
- Do **not** use “Crazy Weather” as a synonym for invalid test data — use `invalid-import-sample.csv` for AC6 negative cases.

---

## See also

- [`docs/US/us_041/readme.md`](../us_041/readme.md) — single weather registration
- [`docs/US/us_010/puml/DM.puml`](../us_010/puml/DM.puml) — global aggregates
- [`analysis/puml/US042-DM.puml`](analysis/puml/US042-DM.puml) — US042 analysis domain view
