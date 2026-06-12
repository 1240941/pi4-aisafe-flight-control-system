# US 078

## 1. Context

US078 enables an **Air Transport Company Collaborator (ATCC)** to **remotely access the system** through the **Air Transport Company App** — a dedicated **TCP-based client** that talks only to the embedded server in the Java backoffice. The client must **never** access the database directly; all authentication, authorization, business rules, and persistence run **server-side**.

This is a **cross-cutting infrastructure** user story. It does not introduce a new domain aggregate; it exposes the existing ATCC use cases (**US070–US077**) over a stable remote channel and integrates with **US090** for external access logging.

### 1.1 List of issues

Analysis:

- Define the **remote access boundary**: TCP client ↔ embedded server ↔ application controllers ↔ repositories (no client-side persistence).
- Reuse the **User Identity** aggregate: only **`AirTransportCompanyCollaborator`** may authenticate; require **email**, **name**, **phone**, and **active security clearance** (**AC1**).
- Confirm **company scoping** is enforced in each downstream ATCC service (aircraft, routes, pilots belong to the collaborator’s **AirTransportCompany**) (**AC7**).
- Map the **functional scope** of the Air Transport Company App to existing controllers: fleet (**US070**, **US071**, **US072**), routes (**US073**, **US074**), pilots (**US075**, **US076**, **US077**) (**AC4**).
- Specify **UDP logging** contract for **US090**: timestamp, username, client IP/port, service code **US078**, events for login/logout/disconnect (**AC5**).
- Ensure **InMemory** dev/tests and **JPA/PostgreSQL** deploy share the same application entry points so remote operations respect the same domain invariants (**AC6**).

Design:

- Mirror the **US044** Weather Person TCP pattern: `AirTransportCompanyTcpServer`, `AirTransportCompanyTcpSessionHandler`, line-based `AirTransportCompanyTcpProtocol`.
- `AirTransportCompanyTcpGateway` delegates authenticated commands to existing ATCC **controllers** (no duplicate business logic).
- `AuthorizationService` + `CredentialHandler` for login; `DomainUserRepository.hasValidSecurityClearanceForUserEmail()` for clearance (**AC1**).
- `RemoteAccessUdpLogger` port for **US090** integration (successful/failed logins, logouts, disconnects).
- Per-use-case `RemoteAccessAuditLog` on individual controllers (pattern from **US074**) for operation-level audit in addition to session-level UDP logging.
- Configuration: `atcc.tcp.enabled`, `atcc.tcp.port` in `application.properties` (analogous to `weather.tcp.*`).

Implement:

- Embedded TCP server and session handler in `aicontrol.app.backoffice.console`.
- Protocol constants in `aicontrol.infrastructure.application`.
- C client in **RCOMP** (Air Transport Company App) connecting to the server.
- UDP logger adapter for **US090**.

Test:

- Session handler tests: login success/failure, role rejection, clearance expiry, command without auth.
- Gateway delegation tests per exposed command.
- UDP logger payload/format tests.
- Integration test with InMemory repositories end-to-end.

## 2. Requirements

**US078** As an **Air Transport Company Collaborator**, I want to **remotely access the system using the Air Transport Company App**.

Additional clarifications:

- The **Air Transport Company App** is a standalone **TCP client** (RCOMP C program) analogous to the Weather Person client (**US044**).
- Remote access is **exclusive** to ATCC role users; other roles (Pilot, Weather Person, …) use their own channels.
- All ATCC stories already implemented server-side remain the **source of truth** for business rules; US078 only adds the transport and session layer.
- Database isolation: the client sends **commands** and receives **responses**; it never receives connection strings, SQL, or direct repository access.

**Acceptance Criteria:**

- **US078.1** Only users with role **Air Transport Company Collaborator** may access via this application. Authentication requires a **unique valid email**, **name**, and **phone number**. Access is granted only with **active security clearance** not past its expiration date.
- **US078.2** Communication uses a **TCP-based** Air Transport Company App client; interaction is **strictly limited** to the TCP connection.
- **US078.3** The client is **prohibited** from direct database interaction; all requests, processing, and persistence are handled **exclusively** by the server.
- **US078.4** All ATCC user stories are available remotely:
  - **Fleet management:** add, decommission, list aircraft (**US070**, **US071**, **US072**).
  - **Route management:** create and deactivate flight routes (**US073**, **US074**).
  - **Pilot management:** add, list, deactivate pilots (**US075**, **US076**, **US077**).
- **US078.5** Every remote access event is logged externally at the **Remote Accesses Logging Server** (**US090**) via **UDP datagrams** including timestamp, username, client IP/port, and service code **US078** (successful/failed logins, logouts, disconnects).
- **US078.6** Remote operations respect domain invariants on **AirTransportCompany**, **Aircraft**, **FlightRoute**, and **User Identity** aggregates; data stays consistent across **InMemory** and **RDBMS** persistence modes.
- **US078.7** Meaningful error messages for failed authentication or unauthorized access; a collaborator may only view or manage data (pilots, routes, aircraft) belonging to **their** air transport company.

## 3. Analysis

US078 is an **infrastructure** story at the system boundary. The domain model itself is unchanged; analysis focuses on which aggregates are **touched remotely** and how **company scope** flows from the authenticated ATCC session into downstream services.

The **User Identity** aggregate provides `AirTransportCompanyCollaborator` (subtype of `User`) with `UserEmail`, `PhoneNumber`, `SecurityClearance`, and `AirTransportCompanyName`. Login validates credentials and role; the service layer re-checks clearance before mutating state (same pattern as **US074** / **US075**).

**AirTransportCompany** is the scope root for fleet, routes, and pilot roster:

- **Aircraft** references `AirTransportCompanyName` (owning company).
- **FlightRoute** references `AirTransportCompanyName`.
- **Pilot** references `AirTransportCompanyName` (company roster).

Remote commands never bypass these references: each ATCC controller delegates to a service that resolves `airTransportCompanyNameForUserEmail(authenticatedEmail)` and rejects cross-company access (**US078.7**).

Main analysis decisions:

- **Single TCP server** embedded in `AiControlBackoffice`, started when `atcc.tcp.enabled=true` (parallel to `WeatherTcpServer` for **US044**).
- **One session per TCP connection** on a dedicated thread; `AuthzRegistry` session is thread-local (same as Weather TCP handler).
- **Line-based protocol**: `LOGIN|email|password`, then authenticated commands; responses `OK|payload` or `ERR|message` (consistent with **US044**).
- **Command catalogue** maps 1:1 to existing controllers — no new application services for business logic.
- **Persistence path**: TCP handler → controller → service → `RepositoryFactory` (`InMemoryRepositoryFactory` or `JpaRepositoryFactory`) — client never sees this stack (**US078.3**).
- **Session logging (US090)**: UDP emitter invoked on login attempt (success/fail), explicit logout, and socket disconnect; payload includes service code **`US078`**.
- **Operation logging**: retain per-request `RemoteAccessAuditLog` on ATCC controllers for traceability inside the server (complements UDP external log).

![Domain Model](svg/DM.svg)

Sources:

- [Domain model (analysis)](./analysis/DM.puml) — excerpt from the [global domain model](../../global-artifacts/puml/DM.puml)
- Weather Person TCP pattern (**US044**): `WeatherTcpServer.java`, `WeatherTcpSessionHandler.java`, `WeatherTcpProtocol.java`
- [US074 remote audit pattern](../us_074/readme.md)
- ATCC functional stories: [US070](../us_070/readme.md) … [US077](../us_077/readme.md)

## 4. Design

The remote channel is realized as an **adapter** around existing application controllers:

| TCP command (illustrative) | Controller | User story |
|----------------------------|------------|------------|
| `ADD_AIRCRAFT\|…` | `AddAircraftToFleetController` | US070 |
| `DECOMMISSION_AIRCRAFT\|…` | `DecommissionFleetAircraftController` | US071 |
| `LIST_FLEET\|…` | `ListFleetController` | US072 |
| `CREATE_ROUTE\|…` | `CreateFlightRouteController` | US073 |
| `DEACTIVATE_ROUTE\|…` | `DeactivateFlightRouteController` | US074 |
| `ADD_PILOT\|…` | `AddPilotController` | US075 |
| `LIST_PILOTS` | `ListPilotRosterController` | US076 |
| `DEACTIVATE_PILOT\|…` | `DeactivatePilotController` | US077 |

Infrastructure components:

- **`AirTransportCompanyTcpServer`**: accepts connections, dispatches `AirTransportCompanyTcpSessionHandler` per socket.
- **`AirTransportCompanyTcpSessionHandler`**: parses lines, handles `LOGIN` / `LOGOUT` / `BYE`, enforces authenticated session, logs access events.
- **`AirTransportCompanyTcpProtocol`**: greeting, command constants, `ok()` / `err()` helpers.
- **`AirTransportCompanyTcpGateway`** (or `AirTransportCompanyTcpUseCases`): thin facade wiring TCP commands to controllers.
- **`RemoteAccessUdpLogger`**: port for **US090**; `UdpRemoteAccessLogger` implementation sends datagrams.
- **`AuthorizationService`** + **`CredentialHandler`**: `authenticatedAnyOf(email, password, AIR_TRANSPORT_COMPANY_COLLABORATOR)`.
- **`DomainUserRepository`**: clearance validation; company name resolution for downstream services.

Persistence (server-only, **US078.3**, **US078.6**):

- `PersistenceContext` → `RepositoryFactory` → InMemory or JPA repositories.
- Domain classes remain persistence-agnostic; DTO + Mapper for JPA deploy.

### 4.1 Realization

![Class Diagram](svg/class-diagram.svg)
![Sequence Diagram](svg/sequence-diagram.svg)

Sources:

- [Class diagram source](./design/class-diagram.puml)
- [Sequence diagram source](./design/sequence-diagram.puml)

### 4.2 Acceptance Tests (business rules)

> To be completed after implementation.

## 5. Implementation

> To be completed after implementation.

## 6. Integration / Demonstration

> To be completed after implementation.

## 7. Observations

- US078 is **orthogonal** to individual ATCC stories: implementing US070–US077 server-side is a prerequisite; US078 adds transport and session management.
- The **Weather Person** remote channel (**US044**) is a separate TCP server/port and role — do not merge protocols.
- **US090** owns the Remote Accesses Logging Server; US078 defines *what* to log and *when*; US090 defines transport/receiver details.
- Console backoffice UI remains available for local demos; the Air Transport Company App is the remote counterpart for ATCC collaborators.
- RCOMP delivers the C **Air Transport Company App** client (build/run instructions to be added under `RCOMP/` alongside `weather_client`).
