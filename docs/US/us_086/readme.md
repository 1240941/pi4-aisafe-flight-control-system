# US086 — Pilot remote access (Air Transport Company App)

> Backoffice context: **US082** (add weather), **US080** (register), **US085** (validate), **US121** (import `.flight`), **US043** (consult weather) in [`docs/US/`](../).

## 1. Context

**US086** enables a **Pilot** to use the **Air Transport Company App** as a **TCP network client** against the server embedded in AIControl. The client must **not** access the database directly; all persistence goes through existing application services on the server (same constraint as **US044** for Weather Person).

**Status:** **Done** — unified remote TCP on port **9000** (`RemoteAccessMain` + `pilot_client`). All pilot-facing commands are implemented on server and C client: `ADD_WEATHER`, `IMPORT_FLIGHT_PLAN`, `VALIDATE`, `REGISTER_FLIGHT_PLAN`, `LIST_REGISTERED`, `LIST_IMPORTED`, `CONSULT_WEATHER`.

### 1.1 Reference — US044 (same socket, role routing)

US086 does **not** use a dedicated `PilotTcpServer` on a separate port. It reuses the **unified remote TCP stack** introduced for US044:

| Layer | US044 (Weather) | US086 (Pilot) — as implemented |
|-------|-----------------|--------------------------------|
| Protocol | `RemoteTcpProtocol` | same (`SUCCESS:` / `FAILURE:` / `AUTH_FAILED`) |
| Server | `RemoteAccessTcpServer` | same (port **9000**) |
| Session handler | `RemoteTcpSessionHandler` | same; dispatches by role |
| Gateway | `RemoteTcpGateway` / `RemoteTcpUseCases` | + `AddWeatherDataToFlightPlanController`, `ImportFlightPlanController` |
| C client | `weather_client` (`main.c`) | `pilot_client` (`pilot_main.c`) |
| Shared C lib | `remote_tcp.c`, `protocol.c` | same |
| Startup | `RemoteAccessMain` | same (`remote.tcp.enabled=true`) |
| Auth | `CredentialHandler` + `WEATHER_PERSON` | `CredentialHandler` + `PILOT` |
| Audit (US074/US090) | `RemoteAccessUdpNotifier` (session) + `UdpRemoteAccessAuditLog` (operations on controllers) | Done |

SCOMP/US110 uses the same port **9000** and `RemoteTcpProtocol` as RCOMP clients.

---

## 2. Requirements

**US086** As a **Pilot**, I want to **remotely access** the system using the **Air Transport Company App**.

### Acceptance criteria

| ID | Criterion | Status |
|----|-----------|--------|
| **AC1** | TCP-based network client required | Done — `pilot_client` |
| **AC2** | No direct database access from client | Done — TCP lines only |
| **AC3** | All Pilot user stories remotely available | **Done** — see §3.2 |
| **AC4** | Authentication and authorization enforced | Done — `LOGIN` + `PILOT` role per command |

### Dependencies

| Reference | Role in US086 |
|-----------|----------------|
| **US030** | Authentication (`CredentialHandler`, `AuthzRegistry`) |
| **US031** | Pilot users (`AiControlRoles.PILOT`) |
| **US044** | Unified remote TCP pattern (port 9000) |
| **US082** | Add weather to own flight plan → `ADD_WEATHER` |
| **US121** | Import flight plan from DSL → `IMPORT_FLIGHT_PLAN` |
| **US085** | Validate flight plan → `VALIDATE` | **Done** (TCP + backoffice; physics via US085 service) |
| **US080** | Register flight plan → `REGISTER_FLIGHT_PLAN` | **Done** |
| **US043** | Consult weather → `CONSULT_WEATHER` | **Done** |
| **US074 / US090** | Remote audit on session and selected operations | **Done** — UDP to `logging_server` |

---

## 3. Analysis

### 3.1 Actor and goal

**Primary actor:** Pilot (role `PILOT`).

**Goal:** Perform pilot-facing operations from the Air Transport Company App without local backoffice console or database access.

**Preconditions:**

- `RemoteAccessMain` running with `remote.tcp.enabled=true`.
- Pilot credentials in the system (**US031** / bootstrap).
- Network connectivity to port **9000**.

### 3.2 Pilot operations — remote availability

| Story | TCP command | Server delegate | Remote status |
|-------|-------------|-----------------|---------------|
| Import flight plan (**US121**) | `IMPORT_FLIGHT_PLAN` … lines … `IMPORT_FLIGHT_PLAN_END` | `ImportFlightPlanController` | **Done** |
| Add weather to my plan (**US082**) | `ADD_WEATHER;designator;weatherDataId` | `AddWeatherDataToFlightPlanController` | **Done** |
| Validate flight plan (**US085**) | `VALIDATE;designator` | `ValidateFlightPlanController` | **Done** |
| Register flight plan (**US080**) | `REGISTER_FLIGHT_PLAN;route;designator;aircraft;departure;fuel;pilotEmail` | `RegisterFlightPlanController` | **Done** |
| List registered plans | `LIST_REGISTERED` | `ListRegisteredFlightPlansController` | **Done** |
| List imported plans | `LIST_IMPORTED` | `ListRegisteredFlightPlansController` | **Done** |
| Consult weather (**US043**) | `CONSULT_WEATHER;area;yyyy-MM-dd` | `ConsultWeatherDataController` | **Done** |

Session:

| Command | Purpose |
|---------|---------|
| `LOGIN;email;password` | Authenticate (accepts `PILOT` among roles) |
| `LOGOUT` / `BYE` | Clear session and close |

### 3.3 Difference from US044

| Aspect | US044 (Weather) | US086 (Pilot) |
|--------|-----------------|---------------|
| Role | `WEATHER_PERSON` | `PILOT` |
| Port | **9000** (unified) | **9000** (same server) |
| Commands | `REGISTER`, `CONSULT`, `BULK_*` | `ADD_WEATHER`, `IMPORT_FLIGHT_PLAN`, `VALIDATE`, `REGISTER_FLIGHT_PLAN`, `LIST_*`, `CONSULT_WEATHER` |
| C client | `weather_client` | `pilot_client` |

### 3.4 Architectural constraints (AC2)

```text
Air Transport Company App (RCOMP pilot_client)
        │  TCP lines only
        ▼
RemoteTcpSessionHandler  →  RemoteTcpGateway  →  *Controller  →  *Service  →  Repository
                                                                                    │
                                                                                    ▼
                                                                              InMemory / PostgreSQL
```

- **Forbidden:** JDBC/JPA in RCOMP client or direct `PersistenceContext` on client.
- **Allowed:** DSL file content streamed line-by-line; server writes temp `.flight` then calls controller.

### 3.5 Flight identifier (LPROG)

Imported `.flight` files must use a **valid LPROG flight id** (`CoreFlightDSL.g4`):

```text
FLIGHT_ID : LETTER LETTER [0-9] [0-9] [0-9] [0-9]?
```

Examples: `UX1144`, `TP123`. Invalid: `DEMO01` (four letters). US085 demo uses **`UX1144`**.

### 3.6 Protocol (port 9000 — implemented)

Greeting on connect:

```text
SUCCESS: READY;AIControl Remote TCP v1
```

Login:

```text
LOGIN;pilot.testeus@aisafe.com;Password1
SUCCESS: SESSION;pilot.testeus@aisafe.com
```

Add weather (**US082**):

```text
ADD_WEATHER;UX1144;2
SUCCESS: WEATHER_ADDED;UX1144;DRAFT;VOIDED_BY_WEATHER
```

Import flight plan (**US121**):

```text
IMPORT_FLIGHT_PLAN
flight UX1144 regular {
  leg { ... }
}
IMPORT_FLIGHT_PLAN_END
SUCCESS: FLIGHT_IMPORTED;flightId=UX1144
```

Failures: `AUTH_FAILED` or `FAILURE: message`.

### 3.7 Domain model scope

US086 adds **no new business aggregates**. See [`analysis/puml/US086-DM.puml`](./analysis/puml/US086-DM.puml):

- **Reused:** `FlightPlan`, `ImportedFlightPlan`, `Pilot`, `WeatherData`
- **Infrastructure (non-persisted):** `RemoteTcpSession`, protocol command vocabulary

![DM](./analysis/svg/US086-DM.svg)

---

## 4. Design

### 4.1 Adopted solution

Extend the **US044 unified adapter** (`infrastructure.remotetcp`):

1. **`RemoteAccessTcpServer`** — `ServerSocket` on `remote.tcp.port` (default **9000**).
2. **`RemoteTcpSessionHandler`** — read loop; `LOGIN` accepts `PILOT`; role check per command.
3. **`RemoteTcpGateway`** — implemented by **`RemoteTcpUseCases`** (existing weather + pilot controllers).
4. **`RemoteTcpProtocol`** — wire constants and `success()` / `failure()` helpers.
5. **`RemoteAccessMain`** — headless bootstrap + start TCP (no backoffice menu).
6. **RCOMP `pilot_main.c`** — menu: login, add weather, import, validate, register, list plans, consult weather, logout.

### 4.2 Layering

See [`design/puml/US086-CD.puml`](./design/puml/US086-CD.puml).

![CD](./design/svg/US086-CD.svg)

```text
RCOMP pilot_client (pilot_main.c + remote_tcp.c)
    → RemoteTcpSessionHandler
        → RemoteTcpGateway (RemoteTcpUseCases)
            → AddWeatherDataToFlightPlanController   (US082)
            → ImportFlightPlanController             (US121)
            → ValidateFlightPlanController           (US085)
            → RegisterFlightPlanController           (US080)
            → ListRegisteredFlightPlansController
            → ConsultWeatherDataController           (US043)
```

### 4.3 Main interaction

See [`design/puml/US086-SD.puml`](./design/puml/US086-SD.puml) — import flight plan over TCP (implemented path).

![SD](./design/svg/US086-SD.svg)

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
| `src/pilot_main.c` | `pilot_client` menu |
| `src/remote_tcp.c` | Socket + multi-line send (import) |
| `src/protocol.c` | Response parsing |
| `Makefile` | `pilot_client` target |

**Java server** (`eapli.base/aicontrol.app.backoffice.console/`):

| File | Role |
|------|------|
| `RemoteAccessMain.java` | Headless entry |
| `infrastructure/remotetcp/RemoteAccessTcpServer.java` | Accept loop |
| `infrastructure/remotetcp/RemoteTcpSessionHandler.java` | Auth + dispatch |
| `infrastructure/remotetcp/RemoteTcpUseCases.java` | Controller adapter |
| `infrastructure/bootstrap/RemoteAccessUserBootstrapper.java` | `pilot@aisafe.local` |
| `infrastructure/bootstrap/Us085DemoBootstrapper.java` | `pilot.testeus@aisafe.com`, plan `UX1144` |
| `aicontrol.infrastructure.application/.../RemoteTcpProtocol.java` | Wire format |

**Tests:**

| File | Role |
|------|------|
| `RemoteTcpSessionHandlerTest.java` | Mock gateway: login, all pilot commands |

---

## 5. Test process

### Prerequisites

- Java server built: `mvn -B -pl aicontrol.app.backoffice.console -am package dependency:copy-dependencies -DskipTests`
- C client built on Linux/WSL: `cd RCOMP && make`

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
./pilot_client 127.0.0.1 9000
```

### Test users

| Email | Password | Notes |
|-------|----------|-------|
| `pilot.testeus@aisafe.com` | `Password1` | US085 demo — registered plan **`UX1144`**, route AI101 |
| `pilot@aisafe.local` | `Password1` | Remote access bootstrap only (no demo plan) |

### Happy path (US085 demo)

| Step | Action | Expected |
|------|--------|----------|
| 1 | Menu **1** Login | `SUCCESS: SESSION;pilot.testeus@aisafe.com` |
| 2 | Menu **2** Add weather | Designator `UX1144`, weather id `2` (PT_NORTH on 2026-06-15) |
| 3 | Menu **3** Import `.flight` | Path to `us085-demo.flight` (or copy with new valid id if duplicate) |
| 4 | Menu **4** Validate | Designator `UX1144` |
| 5 | Menu **5** Register | Route, designator, aircraft, departure, fuel, pilot (optional demo) |
| 6 | Menus **6–7** List plans | Registered / imported |
| 7 | Menu **8** Consult weather | Area `PT_NORTH`, day `2026-06-15` |
| 8 | Menu **9** Logout | `SUCCESS: LOGOUT` |

Demo flight resource:

`eapli.base/aicontrol.app.backoffice.console/src/main/resources/bootstrap/us085-demo.flight`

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
| `AUTH_FAILED` | Use credentials above after fresh bootstrap |
| Import lexical error | Flight id must match LPROG (`UX1144`, not `DEMO01`) |
| Duplicate flight id | Bootstrap already imported `UX1144` — use another valid id or fresh in-memory DB |

---

## 6. Rendering diagrams

SVG copies live under `analysis/svg/` and `design/svg/`. Regenerate:

```bash
java -jar libs/plantuml.jar -tsvg -o ../svg docs/US/us_086/analysis/puml/US086-DM.puml
java -jar libs/plantuml.jar -tsvg -o ../svg docs/US/us_086/design/puml/US086-SD.puml
java -jar libs/plantuml.jar -tsvg -o ../svg docs/US/us_086/design/puml/US086-CD.puml
```

---

## 7. Related user stories

- **US044** — Weather Person TCP (same port 9000, shared handler)
- **US082, US121, US080, US085, US043** — Implemented pilot commands
- **US074 / US090** — Remote audit via UDP (`logging_server`)
