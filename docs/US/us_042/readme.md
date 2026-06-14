# US042 — Import bulk weather data

## 1. Context

US042 extends **US041** (single weather registration) by allowing a **Weather Person** to import **many observations in one operation**. It builds on **US030** (authentication), **US031** (Weather Person users), and **US050** (air control areas must already exist).

Weather data may come from **multiple external providers** (e.g. **Happy Weather**, **Crazy Weather** as client examples). Each import is tagged with a **`dataSourceId`** so the system can later **aggregate** observations from different sources for better accuracy. **Aggregation logic itself** (combining or querying across sources) is out of scope for this user story; US042 **enables** it by persisting provenance on every row.

For **initial development**, imports use a **simple CSV** format. The design keeps a **`WeatherImportParser`** abstraction so new sources (Excel, API adapters, etc.) can be added without changing the bulk-import use case.

**Persistence** (aligned with project strategy `#216`, same as US041/US043):

- **`BulkImportWeatherDataService`** depends only on the **`WeatherDataRepository`** contract in `aicontrol.core` — no JDBC/JPA in application code.
- **`WeatherDataRepositoryProvider`** resolves the repository via **`PersistenceContext`** and the configured **`RepositoryFactory`**.
- **Local dev / tests:** **`InMemoryWeatherDataRepository`** (in-memory Java collections).
- **Deploy:** **`JpaWeatherDataRepository`** + **`WeatherDataDTO`** + **`WeatherDataMapper`** → PostgreSQL (`META-INF/persistence.xml`).

Each imported row persists **`data_source_id`** alongside the US041 weather fields.

---

## 2. Requirements

**US042** As a Weather Person, I want to import bulk weather data into the system.

Weather data might be from multiple external weather service providers, so the system can aggregate data from various sources for better accuracy. While a simple CSV file format will be available for initial system development, the system should be easy to expand to new weather data sources.

### Derived themes (from the user story)

| Theme | Meaning for this US |
|-------|---------------------|
| **Bulk import** | One operation imports many `WeatherData` rows from a file. |
| **Weather Person** | Only authenticated users with role `WEATHER_PERSON` may import. |
| **Multiple providers** | Each batch carries a **`dataSourceId`** (provider provenance); different providers can coexist in the same database. |
| **Future aggregation** | Stored rows are distinguishable by source; no aggregation/consultation feature is required in US042. |
| **CSV (initial)** | `CsvWeatherImportParser` is the first concrete parser. |
| **Extensibility** | `WeatherImportParser` interface; service and controller depend on the abstraction, not on CSV details. |

### Dependencies / references

| Reference | Use in US042 |
|-----------|----------------|
| **US030** | Authentication / authorization |
| **US031** | Weather Person users |
| **US041** | `WeatherData` aggregate, repository patterns, session observer email |
| **US043** | Same `WeatherDataRepository` stack (consult after import in demos) |
| **US050** | Air control area master data (ACA must exist before import) |
| **US010** `DM.puml` | Cross-aggregate rules (`WeatherData` → `AirControlArea`, `WeatherPerson`) |
| Fixtures | `happy-weather.csv`, `crazy-weather.csv` — two provider examples; `invalid-import-sample.csv` — validation errors |

---

## 3. Analysis

### 3.1 Use case summary

**Actor:** Weather Person (authenticated).

**Goal:** Import a CSV file containing many weather records for one or more air control areas.

**Preconditions:**

- User has role `WEATHER_PERSON`.
- Each `area_code` in the file already exists (`US050`).

**Postconditions (success):**

- All valid rows are persisted as `WeatherData`.
- Each record carries the **importer’s email** from the session (same rule as US041).
- Each record carries the supplied **`dataSourceId`** (provider provenance).

**Failure:**

- Invalid file structure or semantic errors → **no persist** (all-or-nothing); user receives a list of `ImportIssue` messages.

### 3.2 Difference from US041

| Aspect | US041 | US042 |
|--------|-------|-------|
| Granularity | One observation per interaction | Many observations per file |
| Input | Console form | CSV file |
| Service | `RegisterWeatherDataService` | `BulkImportWeatherDataService` |
| Provider provenance | Not in scope | `dataSourceId` on each row |

### 3.3 CSV schema (initial development)

UTF-8, header row, comma-separated:

```csv
area_code,observation_at,wind_direction_deg,wind_speed_mps
121,2026-06-22T05:00:00,90,12.86
121,2026-06-22T05:00:00,105,9.26
```

Notes:

- `observation_at`: ISO-8601 local date-time (consistent with US041).
- `wind_speed_mps`: metres per second (already metric in CSV fixtures).
- **`dataSourceId`** is **not** a CSV column; the Weather Person supplies it in the UI when starting the import (e.g. `HAPPY_WEATHER`, `CRAZY_WEATHER`).

### 3.4 Multiple providers and extensibility

```text
Happy Weather CSV  ──► dataSourceId = HAPPY_WEATHER  ──► WeatherData rows
Crazy Weather CSV  ──► dataSourceId = CRAZY_WEATHER  ──► WeatherData rows
Future parser/API  ──► dataSourceId = <provider>     ──► same BulkImportWeatherDataService
```

- A **weather data source** is the **provenance** of a batch, not the file format.
- Two providers can share the same CSV layout; only `dataSourceId` differs.
- New sources = new `WeatherImportParser` implementation (or future adapter), wired into the service without changing domain rules.

### 3.5 Validation

| Layer | Responsibility | Examples |
|-------|----------------|----------|
| **File / parser** | `CsvWeatherImportParser` | Missing header, empty file, unparseable date |
| **Semantic** | Service + repositories | Unknown ACA; wind out of range (domain VOs) |
| **Outcome** | `BulkWeatherImportResult` | Success with count, or failure with `ImportIssue(row, column, message)` |

### 3.6 Architecture

```text
BulkImportWeatherDataUI (console)
        → BulkImportWeatherDataController   (WEATHER_PERSON + session email)
        → BulkImportWeatherDataService
              → WeatherImportParser           ← extensibility
              → CsvWeatherImportParser        ← initial CSV format
              → AirControlAreaRepository      ← ACA must exist
              → WeatherDataRepository.save    ← persist each row (interface only)
        → BulkWeatherImportResult

WeatherDataRepositoryProvider → PersistenceContext → RepositoryFactory
        ├─ InMemoryRepositoryFactory → InMemoryWeatherDataRepository   (dev/test)
        └─ JpaRepositoryFactory      → JpaWeatherDataRepository        (deploy)
                                              → WeatherDataMapper → WeatherDataDTO → PostgreSQL
```

### 3.7 Domain model

See [`analysis/puml/US042-DM.puml`](analysis/puml/US042-DM.puml).

- **`WeatherData`** remains the aggregate root; extended with optional **`DataSourceId`**.
- Bulk import is an **application process**, not a separate aggregate.
- Cross-aggregate references by id only (`areaCode`, `weatherPersonEmail`), per US010.

### 3.8 Fixtures

| File | Meaning |
|------|---------|
| `fixtures/happy-weather.csv` | **Happy Weather** provider — valid rows |
| `fixtures/crazy-weather.csv` | **Crazy Weather** provider — valid rows (another source, not invalid data) |
| `fixtures/invalid-import-sample.csv` | Deliberately bad rows (unknown ACA, bad date, invalid wind) |

---

## 4. Design

### 4.1. Realization

![class diagram](./design/svg/US042-CD.svg "Class Diagram")
![sequence diagram](./design/svg/US042-SD.svg "Sequence Diagram")

Direct links:

- [Class diagram SVG](./design/svg/US042-CD.svg)
- [Sequence diagram SVG](./design/svg/US042-SD.svg)
- [Domain model source](./analysis/puml/US042-DM.puml)

Regenerate design SVG:

```bash
java -jar libs/plantuml.jar -tsvg -o "docs/US/us_042/design/svg" "docs/US/us_042/design/puml/US042-CD.puml" "docs/US/us_042/design/puml/US042-SD.puml"
```

Layering (same style as **US041** / **US043** / **US080**):

- `BulkImportWeatherDataUI` — asks for `dataSourceId` and CSV path.
- `BulkImportWeatherDataController` — `WEATHER_PERSON` check; observer email from session; resolves repositories via providers.
- `BulkImportWeatherDataService` — parse, validate ACA per row, build `WeatherData`, all-or-nothing persist.
- `WeatherImportParser` / `CsvWeatherImportParser` — file parsing (CSV now; other formats later).
- `BulkWeatherImportResult` + `ImportIssue` — import outcome.
- `WeatherDataRepositoryProvider` → **`InMemoryWeatherDataRepository`** or **`JpaWeatherDataRepository`** (see CD/SD for DTO/Mapper/PostgreSQL path).

### 4.2. Acceptance Tests

| Test | Story theme |
|------|-------------|
| Weather Person imports valid CSV; N rows persisted | Bulk import |
| Non–Weather Person / unauthenticated rejected | Weather Person |
| Unknown `area_code` → failure, zero persist | Bulk import + validation |
| Invalid wind → row-level error message | Validation |
| Malformed CSV → structural error | CSV (initial) |
| Session user email on every saved row | Weather Person |
| Happy + Crazy imports with distinct `dataSourceId`; records coexist | Multiple providers |
| Service accepts injected `WeatherImportParser` (stub in test) | Extensibility |

Implemented test classes:

- `CsvWeatherImportParserTest`
- `BulkImportWeatherDataServiceTest`
- `BulkImportWeatherDataControllerTest`
- `BulkImportWeatherDataValueTypesTest`
- `WeatherDataDomainTest` (updated for `dataSourceId`)
- `InMemoryWeatherDataRepositoryTest` (save + `dataSourceId`)
- `JpaWeatherDataRepositoryTest`, `WeatherDataMapperTest` (DTO mapping incl. `data_source_id`)
- `WeatherDataRepositoryProviderIntegrationTest` (provider → configured factory)

Run (from `eapli.base`):

```bash
mvn -B -pl aicontrol.core,aicontrol.persistence.impl,aicontrol.app.backoffice.console -am verify
```

---

## 5. Implementation

**Status:** implemented for console + CSV and remote TCP via `weather_client` menu 4; persistence via in-memory (dev) or JPA/DTO (deploy).

### Application (`aicontrol.core`)

| Class | Role |
|-------|------|
| `BulkImportWeatherDataController` | AuthZ + delegate to service |
| `BulkImportWeatherDataService` | Orchestration: parse → validate → persist |
| `WeatherDataRepositoryProvider` | Resolves `WeatherDataRepository` from `PersistenceContext` |
| `BulkWeatherImportResult` | Success count or failure issues |
| `ImportIssue` | Row/column/message for failed imports |

### Imports (`aicontrol.core`)

| Class | Role |
|-------|------|
| `WeatherImportParser` | Extensibility interface |
| `CsvWeatherImportParser` | CSV implementation (initial format) |
| `WeatherParseOutcome`, `ParsedWeatherRow` | Parser result types |

### Domain (`aicontrol.core`)

| Class | Role |
|-------|------|
| `DataSourceId` | Value object for provider provenance |
| `WeatherData` | Extended with optional `dataSourceId()` |

### Persistence (`aicontrol.persistence.impl`)

| Class | Role |
|-------|------|
| `InMemoryRepositoryFactory` | Default factory for local dev/tests |
| `InMemoryWeatherDataRepository` | In-memory `save` / queries; stores `dataSourceId` on domain objects |
| `JpaRepositoryFactory` | Deploy factory (PostgreSQL via `persistence.xml`) |
| `JpaWeatherDataRepository` | JPA persistence for bulk `save` loop |
| `WeatherDataDTO` | JPA entity; table `WEATHER_DATA`, column `data_source_id` |
| `WeatherDataMapper` | Maps between `WeatherData` (domain) and `WeatherDataDTO` |

### UI (`aicontrol.app.backoffice.console`)

| Class | Role |
|-------|------|
| `BulkImportWeatherDataUI` | Console import flow |
| `MainMenu` | **Weather Data → Import bulk weather data** |

### Out of scope (future work)

- **Aggregation/consultation** across providers (enabled by `dataSourceId`, not implemented here).
- **Excel** import and richer Excel columns (altitude band, geo cell, knots).
- **API** adapters for live external weather services.
- Additional parsers beyond CSV (plug in via `WeatherImportParser`).

---

## 6. Integration / demonstration

1. Build: `mvn -B -pl aicontrol.app.backoffice.console -am package` (from `eapli.base`).
2. Run backoffice (`run-backoffice.bat` or equivalent).
3. Login as Weather Person (e.g. `weather@aicontrol.local` from bootstrap).
4. Menu: **Weather Data → Import bulk weather data**.
5. Import **Happy Weather**: `dataSourceId = HAPPY_WEATHER`, file `docs/US/us_042/fixtures/happy-weather.csv`.
6. Import **Crazy Weather**: `dataSourceId = CRAZY_WEATHER`, file `docs/US/us_042/fixtures/crazy-weather.csv`.
7. Confirm success message with imported row count. With default in-memory mode, re-import or use **US043** consult to verify rows coexist with distinct provenance (`HAPPY_WEATHER` vs `CRAZY_WEATHER`). In deploy mode, rows appear in PostgreSQL table `WEATHER_DATA` (`data_source_id` column).
8. Retry with `invalid-import-sample.csv` — expect failure listing row errors and **no** new rows persisted.

---

## 7. Observations

- **Happy Weather** and **Crazy Weather** are two **provider examples**, not synonyms for valid vs invalid data; use `invalid-import-sample.csv` for negative tests.
- Client Excel workbooks (when available) remain a **reference shape**; P1 CSV fixtures cover the persisted US041 model.
- Bulk import logic lives in **`aicontrol.core`**; switching between in-memory and JPA requires only factory configuration — no change to `BulkImportWeatherDataService` or parser abstractions.

---

## See also

- [`docs/US/us_041/readme.md`](../us_041/readme.md) — single weather registration
- [`docs/US/us_043/readme.md`](../us_043/readme.md) — consult weather data (same `WeatherDataRepository` stack)
- [`docs/US/us_010/puml/DM.puml`](../us_010/puml/DM.puml) — global aggregates
- [`analysis/puml/US042-DM.puml`](analysis/puml/US042-DM.puml) — US042 analysis domain view
