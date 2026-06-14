# RCOMP - User story documentation (Sprint 3)

Remote-access C clients and Java TCP/UDP integration. Implementation code lives in `RCOMP/src/` and `eapli.base/.../remotetcp/`.

| US    | Title                     | Status     | Doc                                        |
|-------|---------------------------|------------|--------------------------------------------|
| US044 | Weather Person TCP client | **Done**   | [us_044/readme.md](us_044/readme.md)       |
| US078 | ATCC TCP client           | **Done**   | [us_078/readme.md](us_078/readme.md)       |
| US086 | Pilot TCP client          | **Done**   | [us_086/readme.md](us_086/readme.md)       |
| US090 | Remote access audit (UDP) | **Done**   | [us_090/readme.md](us_090/readme.md)       |
| US091 | Logging server (HTTP)     | **Done**   | [us_091/readme.md](us_091/readme.md)       |

| Doc type              | Location                                                                                       |
|-----------------------|------------------------------------------------------------------------------------------------|
| **Tutorial / run**    | This folder (`RCOMP/docs/us_XXX/`)                                                             |
| **Full DM / CD / SD** | [`docs/US/us_078`](../../docs/US/us_078/readme.md), [`us_086`](../../docs/US/us_086/readme.md) |
| **Backoffice US**     | [`docs/US/`](../../docs/US/)                                                                   |

## How to build and test (US044)

Run on **Linux / WSL / DEI VM** (C client is not a native Windows binary).

### 1. Build Java server

```bash
cd eapli.base
mvn -B -pl aicontrol.app.backoffice.console -am package dependency:copy-dependencies -DskipTests
```

### 2. Build C client

```bash
cd RCOMP
make clean && make
chmod +x weather_client atcc_client pilot_client logging_server
```

### 3. Start the server (terminal 1)

```bash
cd eapli.base/aicontrol.app.backoffice.console
java -cp "target/aicontrol.app.backoffice.console-1.4.0-SNAPSHOT.jar:target/dependency/*" \
  eapli.aicontrol.app.backoffice.console.RemoteAccessMain
```

Expect log lines for TCP **9000** (unified remote). Leave this terminal running.

`RemoteAccessMain` is headless - do **not** use the interactive backoffice login app for RCOMP.

### 4. Run the weather client (terminal 2)

```bash
cd RCOMP
./weather_client 127.0.0.1 9000
```

On a DEI VM from your laptop, replace `127.0.0.1` with the VM hostname or tunneled address.

### 5. Manual test checklist (US044)

| Step | Action | Expected |
|------|--------|----------|
| 1 | Option **1** Login | Email `weather@aisafe.local`, password `Weather123` |
| 2 | Read server line | `SUCCESS: SESSION;weather@aisafe.local` |
| 3 | Option **2** Register | Area e.g. `PT_NORTH`, time `2026-06-15T09:00`, direction `270`, speed `8.5` |
| 4 | Read response | `SUCCESS: WEATHER_REGISTERED;…` |
| 5 | Option **3** Consult | Area `PT_NORTH`, day `2026-06-15` |
| 6 | Option **5** Logout | `SUCCESS: LOGOUT` |
| 7 | Option **0** Exit | Client closes |

Alternate account (general bootstrap): `weather@aicontrol.local` / `Password1`.

Wrong password → `AUTH_FAILED`. Register without login → authentication error.

### 6. Automated tests (Java)

```bash
cd eapli.base
mvn -B -pl aicontrol.app.backoffice.console -am test -Dtest=RemoteTcpSessionHandlerTest
```

`RemoteTcpSessionHandlerTest` covers weather person, ATCC, and pilot TCP flows.

### 7. Troubleshooting

| Symptom                                   | Fix                                                                                  |
|-------------------------------------------|--------------------------------------------------------------------------------------|
| `Connection refused` on 9000              | Start `RemoteAccessMain`; check nothing else uses the port (`ss -tlnp \| grep 9000`) |
| `AUTH_FAILED`                             | Use `weather@aisafe.local` / `Weather123` after a fresh bootstrap                    |
| `Permission denied` on `./weather_client` | `chmod +x weather_client`                                                            |
| Old JAR without `RemoteAccessMain`        | Rebuild on the machine after syncing sources                                         |

US078, US086: see each `us_XXX/readme.md`. **US091** HTTP UI: [us_091/readme.md](us_091/readme.md) (`http://localhost:8080` while `logging_server` runs).

### 8. US090 / US091 - logging server (UDP + HTTP)

Full tutorials: [us_090/readme.md](us_090/readme.md), [us_091/readme.md](us_091/readme.md). Summary:

1. Build: `cd RCOMP && make` (includes `logging_server`).
2. On the **logging node** (DEI VM): `./logging_server 5000` - **must stay running** (UDP **5000** + HTTP **8080**).
3. Set `remote.udp.logging.enabled=true` and `remote.udp.logging.host` to that node in `application.properties`.
4. Start `RemoteAccessMain` and remote clients (US044/US078/US086); events go to stdout, `remote_access.log`, and the HTTP UI.
5. **DEI from laptop:** SSH tunnel then browser, e.g. `ssh -p <port> -L 8080:127.0.0.1:8080 root@vsgate-ssh.dei.isep.ipp.pt` → `http://localhost:8080/events` (full steps in [us_091/readme.md](us_091/readme.md)).
