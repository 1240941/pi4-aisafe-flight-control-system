# US078 — ATCC remote access (Air Transport Company App)

> Backoffice context: fleet (**US070–US072**), routes (**US073–US074**), pilots (**US075–US077**) in [`docs/US/`](../). Shared remote stack with **US044** / **US086** on port **9000**.

## 1. Context

**US078** enables an **Air Transport Company Collaborator (ATCC)** to use the **Air Transport Company App** as a **TCP network client** against the server embedded in AIControl. The client must **not** access the database directly; all persistence goes through existing application services on the server (same constraint as **US044** / **US086**).

**Status:** **Done** — unified remote TCP on port **9000** (`RemoteAccessMain` + `RemoteTcpSessionHandler`). All ATCC operations US070–US077 are exposed via `atcc_client` and Java gateway.

### 1.1 Reference — US044 / US086 (same socket, role routing)

US078 does **not** use a dedicated TCP server on a separate port. It reuses the **unified remote TCP stack**:

| Layer | US044 (Weather) | US078 (ATCC) — target |
|-------|-----------------|------------------------|
| Protocol | `RemoteTcpProtocol` | same (`SUCCESS:` / `FAILURE:` / `AUTH_FAILED`) |
| Server | `RemoteAccessTcpServer` | same (port **9000**) |
| Session handler | `RemoteTcpSessionHandler` | same; dispatches by role |
| Gateway | `RemoteTcpGateway` / `RemoteTcpUseCases` | + fleet/route/pilot controllers |
| C client | `weather_client` (`main.c`) | `atcc_client` (`atcc_main.c`) |
| Shared C lib | `remote_tcp.c`, `protocol.c`, `client_ui.c` | same |
| Startup | `RemoteAccessMain` | same (`remote.tcp.enabled=true`) |
| Auth | `CredentialHandler` + `WEATHER_PERSON` | `CredentialHandler` + `AIR_TRANSPORT_COMPANY_COLLABORATOR` |
| UDP audit (**US090**) | `RemoteAccessUdpNotifier` | same; service code **`US78`** on ATCC session |

Port **10100** (`WeatherTcpServer`) is a **different** protocol for SCOMP/US110 — not used by RCOMP `atcc_client`.

---

## 2. Requirements

**US078** As an **Air Transport Company Collaborator**, I want to **remotely access the system using the Air Transport Company App**.

### Acceptance criteria

| ID | Criterion | Status |
|----|-----------|--------|
| **AC1** | Only ATCC role; auth with email, name, phone; active security clearance | **Done** — login + clearance in services |
| **AC2** | TCP-based client; interaction limited to TCP | **Done** — `atcc_client` |
| **AC3** | No direct database access from client | **Done** — TCP lines only |
| **AC4** | US070–US077 available remotely | **Done** — see §3.2 |
| **AC5** | UDP logging (**US090**); service code US078 | **Done** — `US78` on ATCC session events |
| **AC6** | Domain invariants; InMemory / JPA consistency | Done on server (existing services) |
| **AC7** | Meaningful errors; company-scoped data | **Done** — `FAILURE: …` via TCP |

### Dependencies

| Reference | Role in US078 |
|-----------|----------------|
| **US030** | Authentication (`CredentialHandler`, `AuthzRegistry`) |
| **US031** | ATCC users (`AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR`) |
| **US044** | Unified remote TCP pattern (port 9000) |
| **US070–US072** | Fleet → `ADD_AIRCRAFT`, `DECOMMISSION_AIRCRAFT`, `LIST_FLEET` | Done |
| **US073–US074** | Routes → `CREATE_ROUTE`, `DEACTIVATE_ROUTE` | Done |
| **US075–US077** | Pilots → `ADD_PILOT`, `LIST_PILOT_ROSTER`, `DEACTIVATE_PILOT` | Done |
| **US074** | `RemoteAccessAuditLog` on controllers | Done (deactivate route, list roster) |
| **US090** | `RemoteAccessUdpNotifier` — wired; ATCC sessions | Done |

---

## 3. Analysis

### 3.1 Actor and goal

**Primary actor:** Air Transport Company Collaborator (role `AIR_TRANSPORT_COMPANY_COLLABORATOR`).

**Goal:** Manage company fleet, routes, and pilot roster from the Air Transport Company App without local backoffice console or database access.

**Preconditions:**

- `RemoteAccessMain` running with `remote.tcp.enabled=true`.
- ATCC credentials in the system (**US031** / bootstrap).
- Active security clearance not expired (**AC1**).
- Network connectivity to port **9000**.

### 3.2 ATCC operations — remote availability

| Story | TCP command | Server delegate | Remote status |
|-------|-------------|-----------------|---------------|
| Deactivate route (**US074**) | `DEACTIVATE_ROUTE;routeName;yyyy-MM-dd` | `DeactivateFlightRouteController` | **Done** |
| List pilot roster (**US076**) | `LIST_PILOT_ROSTER` | `ListPilotRosterController` | **Done** |
| Add aircraft (**US070**) | `ADD_AIRCRAFT;registration;model;maker;yyyy-MM-dd;status;country;engineModel;engineMaker;economy;business;first` | `AddAircraftToFleetController` | **Done** |
| Decommission aircraft (**US071**) | `DECOMMISSION_AIRCRAFT;registration` | `DecommissionFleetAircraftController` | **Done** |
| List fleet (**US072**) | `LIST_FLEET` | `ListFleetController` | **Done** |
| Create route (**US073**) | `CREATE_ROUTE;routeName;depIata;depIcao;arrIata;arrIcao` | `CreateFlightRouteController` | **Done** |
| Add pilot (**US075**) | `ADD_PILOT;email;name;phone;securityExpiry;skillsDate;position;modelsCsv` | `AddPilotController` | **Done** |
| Deactivate pilot (**US077**) | `DEACTIVATE_PILOT;email` | `DeactivatePilotController` | **Done** |

Session:

| Command | Purpose |
|---------|---------|
| `LOGIN;email;password` | Authenticate (accepts `AIR_TRANSPORT_COMPANY_COLLABORATOR`) |
| `LOGOUT` / `BYE` | Clear session and close |

### 3.3 Difference from US044 / US086

| Aspect | US044 (Weather) | US086 (Pilot) | US078 (ATCC) |
|--------|-----------------|---------------|--------------|
| Role | `WEATHER_PERSON` | `PILOT` | `AIR_TRANSPORT_COMPANY_COLLABORATOR` |
| Port | **9000** (unified) | **9000** | **9000** |
| C client | `weather_client` | `pilot_client` | `atcc_client` |
| Scope | Weather data | Own flight plans | **Company** fleet/routes/pilots |

### 3.4 Architectural constraints (AC2, AC3)

```text
Air Transport Company App (RCOMP atcc_client)
        │  TCP lines only
        ▼
RemoteTcpSessionHandler  →  RemoteTcpGateway  →  *Controller  →  *Service  →  Repository
                                                                                    │
                                                                                    ▼
                                                                              InMemory / PostgreSQL
```

- **Forbidden:** JDBC/JPA in RCOMP client or direct `PersistenceContext` on client.
- **Allowed:** Prompt user for command parameters; server enforces company scope via `airTransportCompanyNameForUserEmail`.

### 3.5 Protocol (port 9000 — target)

Greeting on connect:

```text
SUCCESS: READY;AIControl Remote TCP v1
```

Login:

```text
LOGIN;atcc.aisafe@aisafe.com;Password1
SUCCESS: SESSION;atcc.aisafe@aisafe.com
```

List pilot roster (**US076** — planned):

```text
LIST_PILOT_ROSTER
SUCCESS: PILOT_ROSTER;count=2;name;email;…
```

Deactivate route (**US074** — planned):

```text
DEACTIVATE_ROUTE;AI101;2026-09-01
SUCCESS: ROUTE_DEACTIVATED;AI101;DEACTIVATION_SCHEDULED
```

Failures: `AUTH_FAILED` or `FAILURE: message`.

### 3.6 Domain model scope

US078 adds **no new business aggregates**. See [`analysis/puml/US078-DM.puml`](./analysis/puml/US078-DM.puml):

- **Reused:** `AirTransportCompanyCollaborator`, `AirTransportCompany`, `Aircraft`, `FlightRoute`, `Pilot`
- **Infrastructure (non-persisted):** `RemoteTcpSession`, protocol command vocabulary

![DM](./analysis/svg/US078-DM.svg)

---

## 4. Design

### 4.1 Adopted solution

Extend the **US044 unified adapter** (`infrastructure.remotetcp`):

1. **`RemoteAccessTcpServer`** — `ServerSocket` on `remote.tcp.port` (default **9000**).
2. **`RemoteTcpSessionHandler`** — read loop; `LOGIN` accepts ATCC; role check per command; UDP notify with **`US78`**.
3. **`RemoteTcpGateway`** — implemented by **`RemoteTcpUseCases`** (existing + ATCC controllers).
4. **`RemoteTcpProtocol`** — wire constants and `success()` / `failure()` helpers.
5. **`RemoteAccessMain`** — headless bootstrap + start TCP.
6. **RCOMP `atcc_main.c`** — menu: login, fleet/routes/pilots operations, logout.

### 4.2 Layering

See [`design/puml/US078-CD.puml`](./design/puml/US078-CD.puml).

![CD](./design/svg/US078-CD.svg)

```text
RCOMP atcc_client (atcc_main.c + remote_tcp.c)
    → RemoteTcpSessionHandler
        → RemoteTcpGateway (RemoteTcpUseCases)
            → ListFleetController              (US072)
            → AddAircraftToFleetController     (US070)
            → DecommissionFleetAircraftController (US071)
            → CreateFlightRouteController      (US073)
            → DeactivateFlightRouteController  (US074)
            → AddPilotController               (US075)
            → ListPilotRosterController        (US076)
            → DeactivatePilotController        (US077)
```

### 4.3 Main interaction

See [`design/puml/US078-SD.puml`](./design/puml/US078-SD.puml) — list pilot roster over TCP (target path for **US076**).

![SD](./design/svg/US078-SD.svg)

### 4.4 Configuration

```properties
# application.properties
remote.tcp.enabled=true
remote.tcp.port=9000
```

### 4.5 Code locations

**C client** (`RCOMP/`):

| File | Role |
|------|------|
| `src/atcc_main.c` | `atcc_client` menu |
| `src/remote_tcp.c` | Socket + line exchange (shared) |
| `src/protocol.c` | Response parsing (shared) |
| `src/client_ui.c` | Prompts (shared) |
| `Makefile` | `atcc_client` target (included in `make all`) |

**Java server** (`eapli.base/aicontrol.app.backoffice.console/`):

| File | Role |
|------|------|
| `RemoteAccessMain.java` | Headless entry |
| `infrastructure/remotetcp/RemoteAccessTcpServer.java` | Accept loop |
| `infrastructure/remotetcp/RemoteTcpSessionHandler.java` | Auth + ATCC dispatch |
| `infrastructure/remotetcp/RemoteTcpUseCases.java` | Fleet, route, and pilot controllers |
| `infrastructure/bootstrap/UserBootstrapper.java` | `atcc.aisafe@aisafe.com` |
| `aicontrol.infrastructure.application/.../RemoteTcpProtocol.java` | Wire format + `US_ATCC` |

**Tests:**

| File | Role |
|------|------|
| `RemoteTcpSessionHandlerTest.java` | ATCC commands (fleet, routes, pilots) |

---

## 5. Test process

### Prerequisites

- Java server built: `mvn -B -pl aicontrol.app.backoffice.console -am package dependency:copy-dependencies -DskipTests`
- C client built on Linux/WSL: `cd RCOMP && make` (includes `atcc_client`)

### Run (two terminals)

**Server:**

```bash
cd eapli.base/aicontrol.app.backoffice.console
java -cp "target/aicontrol.app.backoffice.console-1.4.0-SNAPSHOT.jar:target/dependency/*" \
  eapli.aicontrol.app.backoffice.console.RemoteAccessMain
```

**Client:**

```bash
cd RCOMP
./atcc_client 127.0.0.1 9000
```

### Test users

| Email | Password | Notes |
|-------|----------|-------|
| `atcc.aisafe@aisafe.com` | `Password1` | Bootstrap ATCC — company **AISafe** |
| `collaborator@aisafe.local` | `Password1` | Planned in `RemoteAccessUserBootstrapper` (TODO) |

### Happy path (target demo)

| Step | Action | Expected |
|------|--------|----------|
| 1 | Menu **1** Login | `SUCCESS: SESSION;atcc.aisafe@aisafe.com` |
| 2 | Menu **5** List fleet | `SUCCESS: FLEET_LIST;…` |
| 3 | Menu **2** List pilots | `SUCCESS: PILOT_ROSTER;…` |
| 4 | Menu **8** Create route | New route e.g. `AI202` |
| 5 | Menu **9** Deactivate route | Route `AI101`, date `2026-09-01` |
| 6 | Menu **6** Add aircraft | New registration with certified engine |
| 7 | Menu **3** Add pilot | New pilot with certified models |
| 8 | Menu **10** Logout | `SUCCESS: LOGOUT` |

### Automated tests

```bash
cd eapli.base
mvn -B -pl aicontrol.app.backoffice.console -am \
  -Dtest=RemoteTcpSessionHandlerTest -Dsurefire.failIfNoSpecifiedTests=false test
```

### Troubleshooting

| Symptom | Fix |
|---------|-----|
| `Connection refused` on 9000 | Start `RemoteAccessMain`; free port 9000 |
| `AUTH_FAILED` | Use `atcc.aisafe@aisafe.com` / `Password1` after bootstrap |
| `FAILURE: Role not authorized` | Wrong role logged in (e.g. pilot trying ATCC command) |
| `FAILURE: …` on deactivate | Route name / date invalid or route not in ATCC company scope |

---

## 6. Rendering diagrams

SVG copies live under `analysis/svg/` and `design/svg/`. Regenerate:

```bash
java -jar libs/plantuml.jar -tsvg -o ../svg docs/US/us_078/analysis/puml/US078-DM.puml
java -jar libs/plantuml.jar -tsvg -o ../svg docs/US/us_078/design/puml/US078-SD.puml
java -jar libs/plantuml.jar -tsvg -o ../svg docs/US/us_078/design/puml/US078-CD.puml
```

---

## 7. Related user stories

- **US044, US086** — Same unified TCP server (port 9000)
- **US070–US077** — Business operations exposed via TCP
- **US074** — `RemoteAccessAuditLog` pattern on controllers
- **US090** — UDP remote access logging (`RemoteAccessUdpNotifier`)
