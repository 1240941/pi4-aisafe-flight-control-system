# US090 - External logging of remote accesses

> Backoffice context: remote TCP clients **US044**, **US078**, **US086** on port **9000** in [`docs/US/`](../../../docs/US/) and [US044](../us_044/readme.md).

## 1. Context

**US090** provides **UDP audit logging** for every remote access to AIControl. The Java backoffice forwards session events to the **Remote Accesses Logging Server** (`logging_server`), a dedicated C application that listens for UDP datagrams.

**Status:** **Done** — Java notifiers (`RemoteAccessUdpNotifier`, `UdpRemoteAccessAuditLog`) + `logging_server` on UDP **5000** (default).

The logging server should run on a **dedicated network node** (e.g. DEI cloud VM). Point `remote.udp.logging.host` in `application.properties` to that host.

## 2. Requirements (summary)

**US090** As an **Administrator**, I want logs for every remote access to the system.

- Remote access events are transmitted to the Remote Accesses Logging Server using **UDP datagrams**.
- **Successful logins**, **failed logins**, **logouts**, and **disconnects** are registered.
- Each log entry includes: **timestamp**, **username**, **client IP**, **client port**, **service** (`US44`, `US78`, or `US86`), and **event** (or operation name).
- The Remote Accesses Logging Server runs at a dedicated network node in the cloud.

## 3. Code locations

**C logging server** (`RCOMP/`):

| File                  | Role                              |
|-----------------------|-----------------------------------|
| `src/logging_server.c`| UDP receiver; appends to log file |
| `Makefile`            | `logging_server` build target     |

**Java UDP senders** (`eapli.base/`):

| File                                              | Role                                      |
|---------------------------------------------------|-------------------------------------------|
| `flightroutemanagement/application/RemoteAccessUdpNotifier.java` | Session events (login/logout/disconnect) |
| `flightroutemanagement/application/UdpRemoteAccessAuditLog.java`   | Operation-level audit via controllers    |
| `remotetcp/RemoteTcpSessionHandler.java`          | Triggers session events on TCP port 9000  |
| `AppSettings.java`                                | `remote.udp.logging.*` properties         |
| `application.properties`                          | Host, port, enabled flag                  |

**Service codes** (from `RemoteTcpProtocol`):

| Service | Code   | Remote client US |
|---------|--------|------------------|
| Weather Person | `US44` | US044 |
| ATCC           | `US78` | US078 |
| Pilot          | `US86` | US086 |

## 4. Test process

### Prerequisites

- Java server built (`mvn … package dependency:copy-dependencies`)
- C binaries built (`make` → `logging_server` + `weather_client`)
- `remote.udp.logging.enabled=true` in `application.properties` (default after US090)

### Wire format

UTF-8 text, semicolon-separated (6 fields):

```
{timestamp};{username};{clientIp};{clientPort};{service};{event}
```

- `{timestamp}` — ISO-8601 instant (e.g. `2026-06-14T09:15:30.123Z`)
- `{service}` — `US44`, `US78`, or `US86`
- Session `{event}` values: `LOGIN_SUCCESS`, `LOGIN_FAILED`, `LOGOUT_SUCCESS`, `DISCONNECT`
- Operation audit uses controller operation name instead of `{event}` (e.g. `registerWeather`)

### Run (three terminals)

**Terminal 1 — logging server** (dedicated node or localhost for local test):

```bash
cd RCOMP
./logging_server 5000
```

Optional log file path: `./logging_server 5000 /tmp/remote_access.log`

**Terminal 2 — Java remote TCP server:**

```bash
cd eapli.base/aicontrol.app.backoffice.console
java -cp "target/aicontrol.app.backoffice.console-1.4.0-SNAPSHOT.jar:target/dependency/*" \
  eapli.aicontrol.app.backoffice.console.RemoteAccessMain
```

**Terminal 3 — weather client** (US044):

```bash
cd RCOMP
./weather_client 127.0.0.1 9000
```

### Happy path

1. Confirm terminal 1 shows the startup line `US090 logging_server listening on UDP 5000`.
2. Client menu **1** Login → `SUCCESS: SESSION;weather@aisafe.local`
3. Terminal 1 receives a datagram ending with `;US44;LOGIN_SUCCESS`
4. Client menu **5** Logout → `SUCCESS: LOGOUT`
5. Terminal 1 receives `;US44;LOGOUT_SUCCESS`
6. Client menu **0** Exit

### Failed login

1. Login with wrong password → client shows `AUTH_FAILED`
2. Terminal 1 receives `;US44;LOGIN_FAILED` (username from attempt, service defaults to `US44`)

### Abrupt disconnect

1. Login successfully
2. Close the client terminal (or kill process) **without** Logout
3. Terminal 1 receives `;US44;DISCONNECT`

### Test user

| Email                  | Password     | Role           | Service |
|------------------------|--------------|----------------|---------|
| `weather@aisafe.local` | `Weather123` | WEATHER_PERSON | US44    |

### Cloud deployment

On the logging VM:

```bash
./logging_server 5000
```

On the AIControl server, set in `application.properties`:

```properties
remote.udp.logging.host=<logging-server-hostname-or-ip>
remote.udp.logging.port=5000
```

Rebuild/restart `RemoteAccessMain` after changing properties.

### Automated tests (Java)

```bash
cd eapli.base
mvn -B -pl aicontrol.core -am test -Dtest=RemoteAccessUdpNotifierTest
```

## 5. Related

- [RCOMP index](../readme.md)
- [US044 — Weather Person TCP client](../us_044/readme.md)
- [US091 — Logging server HTTP UI](../us_091/readme.md) (not implemented)
