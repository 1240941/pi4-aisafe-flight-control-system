# US090 - External logging of remote accesses

> Backoffice context: remote TCP clients **US044**, **US078**, **US086** on port **9000** in [`docs/US/`](../../../docs/US/) and [US044](../us_044/readme.md).

## 1. Context

**US090** provides **UDP audit logging** for every remote access to AIControl. The Java backoffice forwards session and operation events to the **Remote Accesses Logging Server** (`logging_server`), a C application that listens for UDP datagrams.

**Status:** **Done** - `logging_server` on UDP **5000** (default) + Java notifiers (`RemoteAccessUdpNotifier`, `UdpRemoteAccessAuditLog`).

Point `remote.udp.logging.host` in `application.properties` to the logging node (localhost for dev, cloud VM for DEI).

## 2. Requirements (summary)

**US090** As an **Administrator**, I want logs for every remote access to the system.

- US090.1 Remote access events use **UDP datagrams** to the logging server.
- US090.2 **Successful logins**, **failed logins**, **logouts**, and **disconnects** are registered.
- US090.3 Each entry includes **timestamp**, **username**, **client IP**, **client port**, **service** (`US44`, `US78`, `US86`), and **event**.
- US090.4 Selected remote operations are logged via controller audit (e.g. `deactivateFlightRoute`, `listPilotRoster`).
- US090.5 The logging server runs on a **dedicated network node** in the cloud (or localhost for local test).

## 3. Code locations

**C logging server** (`RCOMP/`):

| File                   | Role                                       |
|------------------------|--------------------------------------------|
| `src/logging_server.c` | UDP receiver; stdout + `remote_access.log`; US091 HTTP UI (same binary) |
| `Makefile`             | `logging_server` build target              |

**Java UDP senders** (`eapli.base/`):

| File                                                               | Role                                     |
|--------------------------------------------------------------------|------------------------------------------|
| `flightroutemanagement/application/RemoteAccessUdpNotifier.java`   | Session events (login/logout/disconnect) |
| `flightroutemanagement/application/UdpRemoteAccessAuditLog.java`   | Operation-level audit                    |
| `flightroutemanagement/application/RemoteAccessUdpWireFormat.java` | Shared 6-field wire format               |
| `flightroutemanagement/application/RemoteAccessServiceCodes.java`  | `US44` / `US78` / `US86` mapping         |
| `remotetcp/RemoteTcpSessionHandler.java`                           | Triggers session events on TCP port 9000 |
| `AppSettings.java`                                                 | `remote.udp.logging.*` properties        |
| `application.properties`                                           | Host, port, enabled flag                 |

**Service codes** (from `RemoteTcpProtocol`):

| Service | Code | Remote client US |
|---------|------|------------------|
| Weather Person | `US44` | US044 |
| ATCC | `US78` | US078 |
| Pilot | `US86` | US086 |

## 4. Test process

### Prerequisites

- Java server built (`mvn … package dependency:copy-dependencies`)
- C binaries built (`cd RCOMP && make` → `logging_server` + `weather_client`)
- `remote.udp.logging.enabled=true` in `application.properties` (default)
- For cloud: set `remote.udp.logging.host` to the logging VM and restart `RemoteAccessMain`

### Run (three terminals)

**Terminal 1 - logging server:**

```bash
cd RCOMP
./logging_server 5000
```

Optional log file: `./logging_server 5000 /tmp/remote_access.log`

**Terminal 2 - Java remote TCP server:**

```bash
cd eapli.base/aicontrol.app.backoffice.console
java -cp "target/aicontrol.app.backoffice.console-1.4.0-SNAPSHOT.jar:target/dependency/*" \
  eapli.aicontrol.app.backoffice.console.RemoteAccessMain
```

**Terminal 3 - remote client** (US044 example):

```bash
cd RCOMP
./weather_client 127.0.0.1 9000
```

### Test user

| Email                      | Password     | Role                               | Service code |
|----------------------------|--------------|------------------------------------|--------------|
| `weather@aisafe.local`     | `Weather123` | WEATHER_PERSON                     | US44         |
| `atcc.aisafe@aisafe.com`   | `Password1`  | AIR_TRANSPORT_COMPANY_COLLABORATOR | US78         |
| `pilot.testeus@aisafe.com` | `Password1`  | PILOT                              | US86         |

### Happy path

1. Terminal 1 shows `US090 logging_server listening on UDP 5000`.
2. Client menu **1** Login → `SUCCESS: SESSION;…`
3. Terminal 1 receives a datagram ending with `;US44;LOGIN_SUCCESS` (or `US78` / `US86` for other clients).
4. Client menu **5** Logout (weather) or **9** Logout (pilot) → `SUCCESS: LOGOUT`
5. Terminal 1 receives `;US44;LOGOUT_SUCCESS` (matching service code).
6. Client menu **0** Exit.

Wrong password → `AUTH_FAILED`; terminal 1 receives `LOGIN_FAILED` with inferred service code (`US78` for ATCC email, `US86` for pilot, `US44` default for unknown).

Close client without logout → terminal 1 receives `DISCONNECT`.

### Protocol (UDP wire format)

UTF-8 text, semicolon-separated (6 fields):

```
{timestamp};{username};{clientIp};{clientPort};{service};{event}
```

| Field          | Example                                                                                                                    |
|----------------|----------------------------------------------------------------------------------------------------------------------------|
| `{timestamp}`  | `2026-06-14T09:15:30.123Z`                                                                                                 |
| `{username}`   | `weather@aisafe.local`                                                                                                     |
| `{clientIp}`   | `127.0.0.1`                                                                                                                |
| `{clientPort}` | `54321`                                                                                                                    |
| `{service}`    | `US44`, `US78`, or `US86`                                                                                                  |
| `{event}`      | `LOGIN_SUCCESS`, `LOGIN_FAILED`, `LOGOUT_SUCCESS`, `DISCONNECT`, or operation name (e.g. `listPilotRoster;company roster`) |

Responses on TCP port 9000 remain unchanged - see [US044](../us_044/readme.md).

### Automated tests

```bash
cd eapli.base
mvn -B -pl aicontrol.core -am test \
  -Dtest=RemoteAccessUdpWireFormatTest,RemoteAccessServiceCodesTest,RemoteAccessUdpNotifierTest,UdpRemoteAccessAuditLogTest \
  -Dsurefire.failIfNoSpecifiedTests=false
```

## 5. Related

- [RCOMP index](../readme.md)
- [US044 - Weather Person TCP client](../us_044/readme.md)
- [US086 - Pilot TCP client](../us_086/readme.md)
- [US091 - Logging server HTTP UI](../us_091/readme.md)
