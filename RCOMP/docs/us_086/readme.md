# US086 - Pilot remote TCP access

> Backoffice context: **US082** (add weather), **US080** (register), **US085** (validate), **US121** (import `.flight`) in [`docs/US/`](../../../docs/US/) and unified TCP stack [US044](../us_044/readme.md).

## 1. Context

**US086** exposes pilot flight-plan operations to a **TCP network client** (C). The Java server enforces authentication (US030) and delegates to US082, US080, US085, and US121 application services on port **9000** (same unified server as US044/US078).

**Status:** **Done** - `pilot_client` + `RemoteAccessMain` on port **9000**.

## 2. Requirements (summary)

**US086** As a **Pilot**, I want to use a TCP-based network client to manage my flight plans remotely.

- US086.1 TCP connection with line-based protocol on port **9000**.
- US086.2 `LOGIN;email;password` before any operation.
- US086.3 Only **PILOT** role may run pilot commands.
- US086.4 No direct database access from the C client (TCP lines only).
- US086.5 Remote commands: add weather, import plan, validate, register, list plans, consult weather (US082/US080/US085/US121/US043 rules on server).

## 3. Code locations

**C client** (`RCOMP/`):

| File               | Role                        |
|--------------------|-----------------------------|
| `src/pilot_main.c` | `pilot_client` entry + menu |
| `src/remote_tcp.c` | Socket session              |
| `src/protocol.c`   | Response parsing            |
| `src/client_ui.c`  | Terminal UI helpers         |
| `include/*.h`      | Headers                     |

**Java server**:

| File                                            | Role                              |
|-------------------------------------------------|-----------------------------------|
| `RemoteAccessMain.java`                         | Headless entry (TCP 9000)         |
| `remotetcp/RemoteAccessTcpServer.java`          | Accept loop                       |
| `remotetcp/RemoteTcpSessionHandler.java`        | Auth + pilot command dispatch     |
| `remotetcp/RemoteTcpUseCases.java`              | Flight-plan / weather controllers |
| `infrastructure/network/RemoteTcpProtocol.java` | Wire format                       |

All remote clients (weather, ATCC, pilot, SCOMP/US110) share port **9000** and `RemoteTcpProtocol`.

## 4. Test process

### Prerequisites

- Java server built (`mvn … package dependency:copy-dependencies`)
- C client built (`cd RCOMP && make` → `pilot_client`)
- Demo bootstrap loaded (`Us085DemoBootstrapper` provides plan `UX1144` when using full backoffice bootstrap)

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

### Test user

| Email                      | Password    | Role  |
|----------------------------|-------------|-------|
| `pilot.testeus@aisafe.com` | `Password1` | PILOT |

Alternate: `pilot.demo@aisafe.com` / `Password1`.

### Happy path

1. Menu **1** Login → `SUCCESS: SESSION;pilot.testeus@aisafe.com`
2. Menu **3** Import flight plan → path to `.flight` file (valid LPROG id, e.g. `UX1144`) → `SUCCESS: FLIGHT_IMPORTED;…`
3. Menu **2** Add weather → designator `UX1144`, weather data id `1` → `SUCCESS: WEATHER_ADDED;…`
4. Menu **4** Validate → designator `UX1144` → `SUCCESS: FLIGHT_VALIDATED;…`
5. Menu **6** List registered → `SUCCESS: FLIGHT_PLANS_REGISTERED;…`
6. Menu **7** List imported → `SUCCESS: FLIGHT_PLANS_IMPORTED;…`
7. Menu **8** Consult weather → area `PT_NORTH`, day `2026-06-15` → `SUCCESS: WEATHER_CONSULT;…`
8. Menu **9** Logout → `SUCCESS: LOGOUT`
9. Menu **0** Exit

Wrong password → `AUTH_FAILED`. Commands without login → `FAILURE: Authentication required`.

### Protocol (port 9000)

Greeting: `SUCCESS: READY;AIControl Remote TCP v1`

| Command         | Example                                                                                    |
|-----------------|--------------------------------------------------------------------------------------------|
| Login           | `LOGIN;pilot.testeus@aisafe.com;Password1`                                                 |
| Add weather     | `ADD_WEATHER;UX1144;1`                                                                     |
| Import begin    | `IMPORT_FLIGHT_PLAN` then DSL lines, then `IMPORT_FLIGHT_PLAN_END`                         |
| Validate        | `VALIDATE;UX1144`                                                                          |
| Register        | `REGISTER_FLIGHT_PLAN;AI101;TP999;CS-AIS01;2026-07-01T10:00;3000;pilot.testeus@aisafe.com` |
| List registered | `LIST_REGISTERED`                                                                          |
| List imported   | `LIST_IMPORTED`                                                                            |
| Consult weather | `CONSULT_WEATHER;PT_NORTH;2026-06-15`                                                      |
| Logout          | `LOGOUT`                                                                                   |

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
- [US090 - Remote access audit (UDP)](../us_090/readme.md)
