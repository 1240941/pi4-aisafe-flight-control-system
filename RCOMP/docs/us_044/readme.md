# US044 - Weather Person remote TCP access

> Backoffice context: US041 (register), US042 (bulk), US043 (consult) in [`docs/US/`](../../../docs/US/).

## 1. Context

US044 exposes weather operations to a **TCP network client** (C). The Java server enforces authentication (US030) and delegates to US041, US042, and US043.

**Status:** **Done** - `weather_client` + `RemoteAccessMain` on port **9000**.

## 2. Requirements (summary)

**US044** As a Weather Person, I want to use a specific TCP-based network client to register and consult weather data remotely.

- US044.1 TCP connection with line-based protocol.
- US044.2 `LOGIN;email;password` before any operation.
- US044.3 Only **WEATHER_PERSON** role.
- US044.4 Register / consult / bulk per US041–US043 rules.

## 3. Code locations

**C client** (`RCOMP/`):

| File               | Role                          |
|--------------------|-------------------------------|
| `src/main.c`       | `weather_client` entry + menu |
| `src/remote_tcp.c` | Socket session                |
| `src/protocol.c`   | Response parsing              |
| `src/client_ui.c`  | Terminal UI helpers           |
| `include/*.h`      | Headers                       |

**Java server**:

| File                                            | Role                              |
|-------------------------------------------------|-----------------------------------|
| `RemoteAccessMain.java`                         | Headless entry (TCP 9000 + 10100) |
| `remotetcp/RemoteAccessTcpServer.java`          | Accept loop                       |
| `remotetcp/RemoteTcpSessionHandler.java`        | Auth + command dispatch           |
| `remotetcp/RemoteTcpUseCases.java`              | US041/042/043 controllers         |
| `infrastructure/network/RemoteTcpProtocol.java` | Wire format                       |

Port **10100** (`WeatherTcpServer`) uses a different `|` protocol for SCOMP/US110 - not this client.

## 4. Test process

### Prerequisites

- Java server built (`mvn … package dependency:copy-dependencies`)
- C client built (`make` → `weather_client`)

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
./weather_client 127.0.0.1 9000
```

### Test user

| Email                  | Password     | Role           |
|------------------------|--------------|----------------|
| `weather@aisafe.local` | `Weather123` | WEATHER_PERSON |

Alternate: `weather@aicontrol.local` / `Password1`.

### Happy path

1. Menu **1** Login → `SUCCESS: SESSION;weather@aisafe.local`
2. Menu **2** Register → area `PT_NORTH`, time `2026-06-15T09:00`, wind `270` / `8.5` → `SUCCESS: WEATHER_REGISTERED;…`
3. Menu **5** Logout → `SUCCESS: LOGOUT`
4. Menu **0** Exit

### Protocol (port 9000)

Greeting: `SUCCESS: READY;AIControl Remote TCP v1`

| Command    | Example                                      |
|------------|----------------------------------------------|
| Login      | `LOGIN;weather@aisafe.local;Weather123`      |
| Register   | `REGISTER;PT_NORTH;2026-06-15T09:00;270;8.5` |
| Consult    | `CONSULT;PT_NORTH;2026-06-15T09:00`          |
| Bulk begin | `BULK_BEGIN` then CSV lines, then `BULK_END` |
| Logout     | `LOGOUT`                                     |

Responses: `SUCCESS: CODE;details`, `AUTH_FAILED`, or `FAILURE: …`.

### Automated tests

```bash
cd eapli.base
mvn -B -pl aicontrol.app.backoffice.console -am test -Dtest=WeatherTcpSessionHandlerTest
```

## 5. Related

- [RCOMP index](../readme.md)