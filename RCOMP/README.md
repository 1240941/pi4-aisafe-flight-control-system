# RCOMP — Weather Person TCP client (US44)

Standalone **C** program for RCOMP Project 2. It connects to the **Java backoffice** embedded TCP server (`WeatherTcpServer`); it does not use EAPLI, JPA, or the database.

## Build

Linux / macOS / **WSL** (from this directory):

```bash
make
```

Produces `./weather_client`.

## Run

**Terminal 1 — server** (local or on DEI VM `vs517`):

```bash
cd eapli.base
./run-backoffice.bat   # Windows
# or: java -jar ... AiControlBackoffice   on Linux VM
```

**Terminal 2 — C client** (your laptop):

```bash
cd RCOMP
./weather_client [host] [port]
```

Examples:

```bash
./weather_client localhost 10100
./weather_client vs517.dei.isep.ipp.pt 10100
```

Default: `localhost:10100`. Align the port with `weather.tcp.port` in the Java server (`application.properties`).

Test user (after bootstrap): `weather@aicontrol.local` / `Password1`

## Menu

Same behaviour as the former Java dev client:

1. Register weather data → `REGISTER|area|datetime|dir|speed`
2. Consult weather data → `CONSULT|area|yyyy-MM-dd`
3. Bulk import CSV → `BULK_BEGIN|dataSourceId` + file lines + `BULK_END`
0. Logout → `LOGOUT`

Protocol details: `docs/US/us_044/readme.md` and `WeatherTcpProtocol.java` on the server.

## CSV bulk import (US42)

- Header required: `area_code,observation_at,wind_direction_deg,wind_speed_mps`
- `dataSourceId` is prompted in the menu (e.g. `HAPPY_WEATHER`), not in the CSV.
- Each `area_code` must already exist in the server (US50).

Fixtures: `docs/US/us_042/fixtures/happy-weather.csv`

## DEI deploy (server only)

The **C client runs on your machine** at demo time. The **Java backoffice** runs on the team VM (e.g. `vs517`) with `database.local.properties` for PostgreSQL. SSH to the VM is for deployment/admin, not for application traffic.

Do not commit SSH keys or passwords to this repository.
