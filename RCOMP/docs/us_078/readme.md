# US078 - ATCC remote TCP access

> Backoffice context: **US070–US077** (fleet, routes, pilots) in [`docs/US/`](../../../docs/US/) and unified TCP stack [US044](../us_044/readme.md).

## 1. Context

**US078** exposes Air Transport Company Collaborator operations to a **TCP network client** (C). The Java server enforces authentication (US030) and delegates to US070–US077 application services on port **9000** (same unified server as US044/US086).

**Status:** **Done** - `atcc_client` + `RemoteAccessMain` on port **9000** for all ATCC remote operations.

## 2. Requirements (summary)

**US078** As an **Air Transport Company Collaborator**, I want to use the Air Transport Company App as a TCP network client.

- US078.1 TCP connection with line-based protocol on port **9000**.
- US078.2 `LOGIN;email;password` before any operation.
- US078.3 Only **AIR_TRANSPORT_COMPANY_COLLABORATOR** role may run ATCC commands.
- US078.4 No direct database access from the C client (TCP lines only).
- US078.5 All ATCC user stories (US070–US077) available remotely via TCP commands.

## 3. Code locations

**C client** (`RCOMP/`):

| File               | Role                        |
|--------------------|-----------------------------|
| `src/atcc_main.c`  | `atcc_client` entry + menu  |
| `src/remote_tcp.c` | Socket session              |
| `src/protocol.c`   | Response parsing            |
| `src/client_ui.c`  | Terminal UI helpers         |
| `include/*.h`      | Headers                     |

**Java server**:

| File                                            | Role                              |
|-------------------------------------------------|-----------------------------------|
| `RemoteAccessMain.java`                         | Headless entry (TCP 9000)         |
| `remotetcp/RemoteAccessTcpServer.java`          | Accept loop                       |
| `remotetcp/RemoteTcpSessionHandler.java`        | Auth + ATCC command dispatch      |
| `remotetcp/RemoteTcpUseCases.java`              | Fleet / route / pilot controllers |
| `infrastructure/network/RemoteTcpProtocol.java` | Wire format                       |

All remote clients (weather, ATCC, pilot, SCOMP/US110) share port **9000** and `RemoteTcpProtocol`.

## 4. Test process

### Prerequisites

- Java server built (`mvn … package dependency:copy-dependencies`)
- C client built (`cd RCOMP && make` → includes `atcc_client`)
- Bootstrap data loaded (`FlightRouteBootstrapper` route **AI101**, fleet **CS-AIS01**, airports **OPO/LIS**)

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

### Test user

| Email                      | Password    | Role                               |
|----------------------------|-------------|------------------------------------|
| `atcc.aisafe@aisafe.com`   | `Password1` | AIR_TRANSPORT_COMPANY_COLLABORATOR |

### Happy path

1. Menu **1** Login → `SUCCESS: SESSION;atcc.aisafe@aisafe.com`
2. Menu **5** List fleet → choose filter (entire / model / maker / capacity / age) → `SUCCESS: FLEET_LIST;count=…;…`
3. Menu **2** List pilot roster → `SUCCESS: PILOT_ROSTER;count=…;…`
4. Menu **8** Create route → e.g. `AI202`, `OPO`/`LPPR`, `LIS`/`LPPT` → `SUCCESS: ROUTE_CREATED;…`
5. Menu **9** Deactivate route → route `AI101`, date `2026-09-01` → `SUCCESS: ROUTE_DEACTIVATED;…`
6. Menu **6** Add aircraft → registration `CS-NEW1`, model `737-800`, engine `CFM56-7B`, seats → `SUCCESS: AIRCRAFT_ADDED;…`
7. Menu **7** Decommission aircraft → registration `CS-NEW1` → `SUCCESS: AIRCRAFT_DECOMMISSIONED;…`
8. Menu **3** Add pilot → email, clearance/skills dates, position, models `737-800` → `SUCCESS: PILOT_ADDED;…`
9. Menu **4** Deactivate pilot → pilot email → `SUCCESS: PILOT_DEACTIVATED;…`
10. Menu **10** Logout → `SUCCESS: LOGOUT`
11. Menu **0** Exit

Wrong password → `AUTH_FAILED`. Commands without login → authentication error.

### Protocol (port 9000)

Greeting: `SUCCESS: READY;AIControl Remote TCP v1`

| Command                | Example                                                                                         |
|------------------------|-------------------------------------------------------------------------------------------------|
| Login                  | `LOGIN;atcc.aisafe@aisafe.com;Password1`                                                        |
| List pilot roster      | `LIST_PILOT_ROSTER`                                                                             |
| Add pilot              | `ADD_PILOT;email;name;phone;2027-01-01;2026-06-01;Captain;737-800,A320`                         |
| Deactivate pilot       | `DEACTIVATE_PILOT;pilot.demo@aisafe.com`                                                        |
| List fleet             | `LIST_FLEET`                                                                                    |
| List fleet by model    | `LIST_FLEET;model;737-800`                                                                      |
| List fleet by maker    | `LIST_FLEET;maker;Boeing`                                                                       |
| List fleet by capacity | `LIST_FLEET;capacity;189`                                                                       |
| List fleet by age      | `LIST_FLEET;age;10`                                                                             |
| Add aircraft           | `ADD_AIRCRAFT;CS-NEW1;737-800;Boeing;2020-01-01;ACTIVE;PT;CFM56-7B;CFM International;150;20;10` |
| Decommission aircraft  | `DECOMMISSION_AIRCRAFT;CS-NEW1`                                                                 |
| Create route           | `CREATE_ROUTE;AI202;OPO;LPPR;LIS;LPPT`                                                          |
| Deactivate route       | `DEACTIVATE_ROUTE;AI101;2026-09-01`                                                             |
| Logout                 | `LOGOUT`                                                                                        |

Responses: `SUCCESS: CODE;details`, `AUTH_FAILED`, or `FAILURE: …`.

Session events are logged to UDP **5000** when US090 is enabled - see [us_090/readme.md](../us_090/readme.md).

### Automated tests

```bash
cd eapli.base
mvn -B -pl aicontrol.app.backoffice.console -am \
  -Dtest=RemoteTcpSessionHandlerTest \
  -Dsurefire.failIfNoSpecifiedTests=false test
```

## 5. Related

- [RCOMP index](../readme.md)
- [US044 - Weather Person TCP client](../us_044/readme.md)
- [US086 - Pilot TCP client](../us_086/readme.md)
- [US090 - Remote access audit (UDP)](../us_090/readme.md)
