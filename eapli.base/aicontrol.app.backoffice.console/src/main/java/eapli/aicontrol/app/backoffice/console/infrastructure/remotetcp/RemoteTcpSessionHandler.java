package eapli.aicontrol.app.backoffice.console.infrastructure.remotetcp;

import eapli.aicontrol.flightplanmanagement.domain.FlightPlan;
import eapli.aicontrol.flightplanvalidation.domain.FlightPlanValidationReport;
import eapli.aicontrol.flightplanvalidation.domain.ValidationIssue;
import eapli.aicontrol.flightroutemanagement.application.RemoteAccessNetworkContext;
import eapli.aicontrol.flightroutemanagement.application.RemoteAccessNetworkContextHolder;
import eapli.aicontrol.flightroutemanagement.application.RemoteAccessServiceCodes;
import eapli.aicontrol.flightroutemanagement.application.RemoteAccessUdpNotifier;
import eapli.aicontrol.fleetmanagement.domain.FleetAircraft;
import eapli.aicontrol.flightroutemanagement.domain.FlightRoute;
import eapli.aicontrol.pilotmanagement.domain.Pilot;
import eapli.aicontrol.infrastructure.authz.AuthenticationCredentialHandler;
import eapli.aicontrol.infrastructure.authz.CredentialHandler;
import eapli.aicontrol.infrastructure.network.RemoteTcpProtocol;
import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.aicontrol.weatherdatamanagement.domain.WeatherData;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.domain.model.Role;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pt.isep.sem4pi.coreflightdsl.FlightPlanImportResult;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Handles one unified remote TCP client. US044 (weather), US078 (ATCC), US086 (pilot).
 */
public class RemoteTcpSessionHandler implements Runnable {

    private static final Logger LOGGER = LoggerFactory.getLogger(RemoteTcpSessionHandler.class);

    private final Socket socket;
    private final RemoteTcpGateway useCases;
    private final CredentialHandler credentialHandler;
    private String loggedInEmail;
    private String loggedInPassword;
    private String sessionUsCode = RemoteTcpProtocol.US_WEATHER;

    public RemoteTcpSessionHandler(final Socket socket) {
        this(socket, new RemoteTcpUseCases(), new AuthenticationCredentialHandler());
    }

    RemoteTcpSessionHandler(final Socket socket, final RemoteTcpGateway useCases,
                            final CredentialHandler credentialHandler) {
        this.socket = Objects.requireNonNull(socket, "socket must not be null");
        this.useCases = Objects.requireNonNull(useCases, "useCases must not be null");
        this.credentialHandler = Objects.requireNonNull(credentialHandler, "credentialHandler must not be null");
    }

    @Override
    public void run() {
        final String clientAddress = socket.getInetAddress() != null
                ? socket.getInetAddress().getHostAddress()
                : "unknown";
        final int clientPort = socket.getPort();
        boolean authenticated = false;
        boolean sessionEndedGracefully = false;

        try (socket;
             BufferedReader in = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             BufferedWriter out = new BufferedWriter(
                     new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8))) {

            writeLine(out, RemoteTcpProtocol.GREETING);
            Set<Role> roles = Set.of();
            String line;

            while ((line = in.readLine()) != null) {
                final String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                final String[] parts = RemoteTcpProtocol.splitCommand(trimmed);
                final String command = parts[0].trim().toUpperCase();

                switch (command) {
                    case RemoteTcpProtocol.CMD_LOGIN -> {
                        if (parts.length < 3) {
                            writeLine(out, RemoteTcpProtocol.failure("LOGIN requires email and password"));
                            break;
                        }
                        loggedInEmail = parts[1].trim();
                        loggedInPassword = parts[2];
                        roles = loginRoles(loggedInEmail, loggedInPassword);
                        authenticated = !roles.isEmpty();
                        if (authenticated) {
                            sessionUsCode = RemoteAccessServiceCodes.forRoles(roles);
                            LOGGER.info("Remote TCP login accepted for {}", loggedInEmail);
                            writeLine(out, RemoteTcpProtocol.success(RemoteTcpProtocol.CODE_SESSION, loggedInEmail));
                            RemoteAccessUdpNotifier.notifySessionEvent(
                                    loggedInEmail, clientAddress, clientPort, sessionUsCode, "LOGIN_SUCCESS");
                        } else {
                            writeLine(out, RemoteTcpProtocol.AUTH_FAILED);
                            RemoteAccessUdpNotifier.notifySessionEvent(
                                    loggedInEmail, clientAddress, clientPort,
                                    RemoteAccessServiceCodes.inferFromEmail(loggedInEmail), "LOGIN_FAILED");
                        }
                    }
                    case RemoteTcpProtocol.CMD_LOGOUT, RemoteTcpProtocol.CMD_BYE -> {
                        if (authenticated) {
                            RemoteAccessUdpNotifier.notifySessionEvent(
                                    loggedInEmail, clientAddress, clientPort, sessionUsCode, "LOGOUT_SUCCESS");
                            AuthzRegistry.authorizationService().clearSession();
                            authenticated = false;
                            roles = Set.of();
                        }
                        sessionEndedGracefully = true;
                        writeLine(out, RemoteTcpProtocol.success(RemoteTcpProtocol.CODE_LOGOUT, null));
                        return;
                    }
                    default -> {
                        if (!authenticated) {
                            writeLine(out, RemoteTcpProtocol.failure("Authentication required"));
                            break;
                        }
                        handleAuthenticatedCommand(out, in, command, parts, roles, clientAddress, clientPort);
                    }
                }
            }
        } catch (final IOException ex) {
            LOGGER.debug("Remote TCP session closed: {}", ex.getMessage());
        } finally {
            if (authenticated && !sessionEndedGracefully) {
                RemoteAccessUdpNotifier.notifySessionEvent(
                        loggedInEmail, clientAddress, clientPort, sessionUsCode, "DISCONNECT");
            }
            RemoteAccessNetworkContextHolder.clear();
            clearSessionSafely();
        }
    }

    private Set<Role> loginRoles(final String email, final String password) {
        final List<Role> accepted = new ArrayList<>();
        if (credentialHandler.authenticated(email, password, AiControlRoles.WEATHER_PERSON)) {
            accepted.add(AiControlRoles.WEATHER_PERSON);
        }
        if (credentialHandler.authenticated(email, password, AiControlRoles.PILOT)) {
            accepted.add(AiControlRoles.PILOT);
        }
        if (credentialHandler.authenticated(email, password, AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR)) {
            accepted.add(AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
        }
        return Set.copyOf(accepted);
    }

    private void handleAuthenticatedCommand(final BufferedWriter out, final BufferedReader in,
                                            final String command, final String[] parts,
                                            final Set<Role> roles, final String clientAddress,
                                            final int clientPort) throws IOException {
        try {
            switch (command) {
                case RemoteTcpProtocol.CMD_REGISTER -> withContext(RemoteTcpProtocol.US_WEATHER, clientAddress,
                        clientPort, () -> handleRegister(out, parts, roles));
                case RemoteTcpProtocol.CMD_CONSULT -> withContext(RemoteTcpProtocol.US_WEATHER, clientAddress,
                        clientPort, () -> handleConsult(out, parts, roles));
                case RemoteTcpProtocol.CMD_BULK_BEGIN -> withContext(RemoteTcpProtocol.US_WEATHER, clientAddress,
                        clientPort, () -> handleBulkBegin(out, in, parts, roles));
                case RemoteTcpProtocol.CMD_DEACTIVATE_ROUTE -> withContext(RemoteTcpProtocol.US_ATCC, clientAddress,
                        clientPort, () -> handleDeactivateRoute(out, parts, roles));
                case RemoteTcpProtocol.CMD_LIST_PILOT_ROSTER -> withContext(RemoteTcpProtocol.US_ATCC, clientAddress,
                        clientPort, () -> handleListPilotRoster(out, roles));
                case RemoteTcpProtocol.CMD_ADD_AIRCRAFT -> withContext(RemoteTcpProtocol.US_ATCC, clientAddress,
                        clientPort, () -> handleAddAircraft(out, parts, roles));
                case RemoteTcpProtocol.CMD_DECOMMISSION_AIRCRAFT -> withContext(RemoteTcpProtocol.US_ATCC, clientAddress,
                        clientPort, () -> handleDecommissionAircraft(out, parts, roles));
                case RemoteTcpProtocol.CMD_LIST_FLEET -> withContext(RemoteTcpProtocol.US_ATCC, clientAddress,
                        clientPort, () -> handleListFleet(out, parts, roles));
                case RemoteTcpProtocol.CMD_CREATE_ROUTE -> withContext(RemoteTcpProtocol.US_ATCC, clientAddress,
                        clientPort, () -> handleCreateRoute(out, parts, roles));
                case RemoteTcpProtocol.CMD_ADD_PILOT -> withContext(RemoteTcpProtocol.US_ATCC, clientAddress,
                        clientPort, () -> handleAddPilot(out, parts, roles));
                case RemoteTcpProtocol.CMD_DEACTIVATE_PILOT -> withContext(RemoteTcpProtocol.US_ATCC, clientAddress,
                        clientPort, () -> handleDeactivatePilot(out, parts, roles));
                case RemoteTcpProtocol.CMD_ADD_WEATHER -> withContext(RemoteTcpProtocol.US_PILOT, clientAddress,
                        clientPort, () -> handleAddWeather(out, parts, roles));
                case RemoteTcpProtocol.CMD_IMPORT_FLIGHT_PLAN -> withContext(RemoteTcpProtocol.US_PILOT, clientAddress,
                        clientPort, () -> handleImportFlightPlan(out, in, roles));
                case RemoteTcpProtocol.CMD_VALIDATE_FLIGHT_PLAN -> withContext(RemoteTcpProtocol.US_PILOT, clientAddress,
                        clientPort, () -> handleValidateFlightPlan(out, parts, roles));
                case RemoteTcpProtocol.CMD_REGISTER_FLIGHT_PLAN -> withContext(RemoteTcpProtocol.US_PILOT, clientAddress,
                        clientPort, () -> handleRegisterFlightPlan(out, parts, roles));
                case RemoteTcpProtocol.CMD_LIST_REGISTERED -> withContext(RemoteTcpProtocol.US_PILOT, clientAddress,
                        clientPort, () -> handleListRegistered(out, roles));
                case RemoteTcpProtocol.CMD_LIST_IMPORTED -> withContext(RemoteTcpProtocol.US_PILOT, clientAddress,
                        clientPort, () -> handleListImported(out, roles));
                case RemoteTcpProtocol.CMD_CONSULT_WEATHER -> withContext(RemoteTcpProtocol.US_PILOT, clientAddress,
                        clientPort, () -> handleConsultWeather(out, parts, roles));
                default -> writeLine(out, RemoteTcpProtocol.failure("Unknown command: " + command));
            }
        } catch (final IllegalArgumentException | IllegalStateException ex) {
            writeLine(out, RemoteTcpProtocol.failure(ex.getMessage()));
        }
    }

    @FunctionalInterface
    private interface IoAction {
        void run() throws IOException;
    }

    private void withContext(final String usCode, final String clientAddress, final int clientPort,
                             final IoAction action) throws IOException {
        RemoteAccessNetworkContextHolder.set(new RemoteAccessNetworkContext(clientAddress, clientPort, usCode));
        try {
            action.run();
        } finally {
            RemoteAccessNetworkContextHolder.clear();
        }
    }

    private void ensureSessionRole(final Set<Role> roles, final Role required) {
        if (!roles.contains(required)) {
            throw new IllegalStateException("Role not authorized for this command");
        }
        credentialHandler.authenticated(loggedInEmail, loggedInPassword, required);
    }

    private void handleRegister(final BufferedWriter out, final String[] parts, final Set<Role> roles)
            throws IOException {
        ensureSessionRole(roles, AiControlRoles.WEATHER_PERSON);
        if (parts.length < 5) {
            writeLine(out, RemoteTcpProtocol.failure("REGISTER requires area;datetime;direction;speed"));
            return;
        }
        final LocalDateTime at = LocalDateTime.parse(parts[2].trim());
        final double direction = Double.parseDouble(parts[3].trim());
        final double speed = Double.parseDouble(parts[4].trim());
        final WeatherData saved = useCases.registerWeather(parts[1].trim(), at, direction, speed);
        LOGGER.info("Remote TCP register area={} at={}", saved.areaCode(), saved.date());
        writeLine(out, RemoteTcpProtocol.success(RemoteTcpProtocol.CODE_WEATHER_REGISTERED,
                saved.areaCode() + ";" + saved.date()));
    }

    private void handleConsult(final BufferedWriter out, final String[] parts, final Set<Role> roles)
            throws IOException {
        ensureSessionRole(roles, AiControlRoles.WEATHER_PERSON);
        if (parts.length < 3) {
            writeLine(out, RemoteTcpProtocol.failure("CONSULT requires area;yyyy-MM-dd"));
            return;
        }
        final LocalDate day = LocalDate.parse(parts[2].trim());
        final List<String> rows = new ArrayList<>();
        for (final WeatherData w : useCases.consultWeather(parts[1].trim(), day)) {
            rows.add(w.areaCode() + ";" + w.date() + ";" + w.windDirection() + ";" + w.windSpeed());
        }
        LOGGER.info("Remote TCP consult area={} day={} rows={}", parts[1].trim(), day, rows.size());
        writeLine(out, RemoteTcpProtocol.success(RemoteTcpProtocol.CODE_WEATHER_CONSULT,
                "count=" + rows.size() + ";" + String.join(";", rows)));
    }

    private void handleBulkBegin(final BufferedWriter out, final BufferedReader in,
                                 final String[] parts, final Set<Role> roles) throws IOException {
        ensureSessionRole(roles, AiControlRoles.WEATHER_PERSON);
        if (parts.length < 2 || parts[1].trim().isEmpty()) {
            writeLine(out, RemoteTcpProtocol.failure("BULK_BEGIN requires dataSourceId"));
            return;
        }
        final String dataSourceId = parts[1].trim();
        final List<String> csvLines = new ArrayList<>();
        String line;
        while ((line = in.readLine()) != null) {
            final String trimmed = line.trim();
            if (RemoteTcpProtocol.CMD_BULK_END.equalsIgnoreCase(trimmed)) {
                break;
            }
            csvLines.add(line);
        }
        if (csvLines.isEmpty()) {
            writeLine(out, RemoteTcpProtocol.failure("Empty CSV payload"));
            return;
        }
        final Path temp = Files.createTempFile("remote-tcp-import-", ".csv");
        try {
            Files.write(temp, csvLines, StandardCharsets.UTF_8);
            final var result = useCases.bulkImportWeather(dataSourceId, temp);
            if (!result.ok()) {
                writeLine(out, RemoteTcpProtocol.failure("Import failed: " + result.issues().size() + " issue(s)"));
                return;
            }
            LOGGER.info("Remote TCP bulk import source={} rows={}", dataSourceId, result.importedCount());
            writeLine(out, RemoteTcpProtocol.success("BULK_IMPORTED", "count=" + result.importedCount()));
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    private void handleDeactivateRoute(final BufferedWriter out, final String[] parts, final Set<Role> roles)
            throws IOException {
        ensureSessionRole(roles, AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
        if (parts.length < 3) {
            writeLine(out, RemoteTcpProtocol.failure("DEACTIVATE_ROUTE requires routeName;yyyy-MM-dd"));
            return;
        }
        final LocalDate effectiveFrom = LocalDate.parse(parts[2].trim());
        final FlightRoute route = useCases.deactivateRoute(parts[1].trim(), effectiveFrom);
        LOGGER.info("Remote TCP deactivate route={} effective={}", route.routeName(), effectiveFrom);
        writeLine(out, RemoteTcpProtocol.success(RemoteTcpProtocol.CODE_ROUTE_DEACTIVATED,
                route.routeName() + ";" + route.status()));
    }

    private void handleListPilotRoster(final BufferedWriter out, final Set<Role> roles) throws IOException {
        ensureSessionRole(roles, AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
        final List<Pilot> pilots = useCases.listPilotRoster();
        final List<String> rows = new ArrayList<>();
        for (final Pilot pilot : pilots) {
            rows.add(pilot.name() + ";" + pilot.email().address() + ";" + pilot.position() + ";"
                    + pilot.pilotStatus() + ";" + pilot.certifiedAircraftModels());
        }
        LOGGER.info("Remote TCP list pilot roster count={}", pilots.size());
        writeLine(out, RemoteTcpProtocol.success(RemoteTcpProtocol.CODE_PILOT_ROSTER,
                "count=" + pilots.size() + ";" + String.join(";", rows)));
    }

    private void handleAddAircraft(final BufferedWriter out, final String[] parts, final Set<Role> roles)
            throws IOException {
        ensureSessionRole(roles, AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
        if (parts.length < 12) {
            writeLine(out, RemoteTcpProtocol.failure(
                    "ADD_AIRCRAFT requires registration;model;maker;yyyy-MM-dd;status;country;engineModel;"
                            + "engineMaker;economy;business;first"));
            return;
        }
        final FleetAircraft saved = useCases.addAircraft(
                parts[1].trim(),
                parts[2].trim(),
                parts[3].trim(),
                LocalDate.parse(parts[4].trim()),
                parts[5].trim(),
                parts[6].trim(),
                parts[7].trim(),
                parts[8].trim(),
                Integer.parseInt(parts[9].trim()),
                Integer.parseInt(parts[10].trim()),
                Integer.parseInt(parts[11].trim()));
        LOGGER.info("Remote TCP add aircraft registration={}", saved.registration());
        writeLine(out, RemoteTcpProtocol.success(RemoteTcpProtocol.CODE_AIRCRAFT_ADDED,
                saved.registration() + ";" + saved.operationalStatus()));
    }

    private void handleDecommissionAircraft(final BufferedWriter out, final String[] parts, final Set<Role> roles)
            throws IOException {
        ensureSessionRole(roles, AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
        if (parts.length < 2) {
            writeLine(out, RemoteTcpProtocol.failure("DECOMMISSION_AIRCRAFT requires registration"));
            return;
        }
        final String registration = parts[1].trim();
        useCases.decommissionAircraft(registration);
        LOGGER.info("Remote TCP decommission aircraft registration={}", registration);
        writeLine(out, RemoteTcpProtocol.success(RemoteTcpProtocol.CODE_AIRCRAFT_DECOMMISSIONED, registration));
    }

    private void handleListFleet(final BufferedWriter out, final String[] parts, final Set<Role> roles)
            throws IOException {
        ensureSessionRole(roles, AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
        final List<FleetAircraft> fleet;
        if (parts.length < 2) {
            fleet = useCases.listFleet();
        } else {
            final String filter = parts[1].trim().toLowerCase();
            fleet = switch (filter) {
                case "model" -> {
                    if (parts.length < 3 || parts[2].trim().isEmpty()) {
                        throw new IllegalArgumentException("LIST_FLEET;model requires modelName");
                    }
                    yield useCases.listFleetByModel(parts[2].trim());
                }
                case "maker" -> {
                    if (parts.length < 3 || parts[2].trim().isEmpty()) {
                        throw new IllegalArgumentException("LIST_FLEET;maker requires manufacturerName");
                    }
                    yield useCases.listFleetByMaker(parts[2].trim());
                }
                case "capacity" -> {
                    if (parts.length < 3 || parts[2].trim().isEmpty()) {
                        throw new IllegalArgumentException("LIST_FLEET;capacity requires passengerCount");
                    }
                    yield useCases.listFleetByCapacity(Integer.parseInt(parts[2].trim()));
                }
                case "age" -> {
                    if (parts.length < 3 || parts[2].trim().isEmpty()) {
                        throw new IllegalArgumentException("LIST_FLEET;age requires ageYears");
                    }
                    yield useCases.listFleetByAgeYears(Integer.parseInt(parts[2].trim()));
                }
                default -> throw new IllegalArgumentException(
                        "LIST_FLEET filter must be model, maker, capacity, or age");
            };
        }
        final List<String> rows = new ArrayList<>();
        for (final FleetAircraft aircraft : fleet) {
            rows.add(aircraft.registration() + ";" + aircraft.modelName() + ";" + aircraft.manufacturerName() + ";"
                    + aircraft.operationalStatus() + ";" + aircraft.totalPassengerSeatsConfigured());
        }
        LOGGER.info("Remote TCP list fleet count={}", fleet.size());
        writeLine(out, RemoteTcpProtocol.success(RemoteTcpProtocol.CODE_FLEET_LIST,
                "count=" + fleet.size() + ";" + String.join(";", rows)));
    }

    private void handleCreateRoute(final BufferedWriter out, final String[] parts, final Set<Role> roles)
            throws IOException {
        ensureSessionRole(roles, AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
        if (parts.length < 6) {
            writeLine(out, RemoteTcpProtocol.failure(
                    "CREATE_ROUTE requires routeName;depIata;depIcao;arrIata;arrIcao"));
            return;
        }
        final FlightRoute route = useCases.createRoute(
                parts[1].trim(),
                parts[2].trim(),
                parts[3].trim(),
                parts[4].trim(),
                parts[5].trim());
        LOGGER.info("Remote TCP create route={}", route.routeName());
        writeLine(out, RemoteTcpProtocol.success(RemoteTcpProtocol.CODE_ROUTE_CREATED,
                route.routeName() + ";" + route.status()));
    }

    private void handleAddPilot(final BufferedWriter out, final String[] parts, final Set<Role> roles)
            throws IOException {
        ensureSessionRole(roles, AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
        if (parts.length < 8) {
            writeLine(out, RemoteTcpProtocol.failure(
                    "ADD_PILOT requires email;name;phone;securityExpiry;skillsDate;position;modelsCsv"));
            return;
        }
        final Pilot pilot = useCases.addPilot(
                parts[1].trim(),
                parts[2].trim(),
                parts[3].trim(),
                LocalDate.parse(parts[4].trim()),
                LocalDate.parse(parts[5].trim()),
                parts[6].trim(),
                parts[7].trim());
        LOGGER.info("Remote TCP add pilot email={}", pilot.email().address());
        writeLine(out, RemoteTcpProtocol.success(RemoteTcpProtocol.CODE_PILOT_ADDED,
                pilot.email().address() + ";" + pilot.pilotStatus()));
    }

    private void handleDeactivatePilot(final BufferedWriter out, final String[] parts, final Set<Role> roles)
            throws IOException {
        ensureSessionRole(roles, AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
        if (parts.length < 2) {
            writeLine(out, RemoteTcpProtocol.failure("DEACTIVATE_PILOT requires pilotEmail"));
            return;
        }
        final Pilot pilot = useCases.deactivatePilot(parts[1].trim());
        LOGGER.info("Remote TCP deactivate pilot email={}", pilot.email().address());
        writeLine(out, RemoteTcpProtocol.success(RemoteTcpProtocol.CODE_PILOT_DEACTIVATED,
                pilot.email().address() + ";" + pilot.pilotStatus()));
    }

    private void handleAddWeather(final BufferedWriter out, final String[] parts, final Set<Role> roles)
            throws IOException {
        ensureSessionRole(roles, AiControlRoles.PILOT);
        if (parts.length < 3) {
            writeLine(out, RemoteTcpProtocol.failure("ADD_WEATHER requires designator;weatherDataId"));
            return;
        }
        final String designator = parts[1].trim();
        final long weatherDataId = Long.parseLong(parts[2].trim());
        final var updated = useCases.addWeatherToFlightPlan(designator, weatherDataId);
        LOGGER.info("Remote TCP add weather designator={} weatherId={}", designator, weatherDataId);
        writeLine(out, RemoteTcpProtocol.success(RemoteTcpProtocol.CODE_WEATHER_ADDED,
                updated.flightDesignator() + ";" + updated.status() + ";" + updated.testStatus()));
    }

    private void handleImportFlightPlan(final BufferedWriter out, final BufferedReader in,
                                        final Set<Role> roles) throws IOException {
        ensureSessionRole(roles, AiControlRoles.PILOT);
        final List<String> flightLines = new ArrayList<>();
        String line;
        while ((line = in.readLine()) != null) {
            final String trimmed = line.trim();
            if (RemoteTcpProtocol.CMD_IMPORT_FLIGHT_PLAN_END.equalsIgnoreCase(trimmed)) {
                break;
            }
            flightLines.add(line);
        }
        if (flightLines.isEmpty()) {
            writeLine(out, RemoteTcpProtocol.failure("Empty flight plan payload"));
            return;
        }
        final Path temp = Files.createTempFile("remote-tcp-flight-", ".flight");
        try {
            Files.write(temp, flightLines, StandardCharsets.UTF_8);
            final FlightPlanImportResult result = useCases.importFlightPlan(temp);
            if (!result.ok()) {
                writeLine(out, RemoteTcpProtocol.failure(
                        "Import failed: " + result.issues().size() + " issue(s)"));
                return;
            }
            final String flightId = result.plan().map(p -> p.flightId()).orElse("unknown");
            LOGGER.info("Remote TCP import flightId={}", flightId);
            writeLine(out, RemoteTcpProtocol.success(RemoteTcpProtocol.CODE_FLIGHT_IMPORTED,
                    "flightId=" + flightId));
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    private void handleValidateFlightPlan(final BufferedWriter out, final String[] parts, final Set<Role> roles)
            throws IOException {
        ensureSessionRole(roles, AiControlRoles.PILOT);
        if (parts.length < 2) {
            writeLine(out, RemoteTcpProtocol.failure("VALIDATE requires flightDesignator"));
            return;
        }
        final String designator = parts[1].trim();
        final FlightPlanValidationReport report = useCases.validateFlightPlan(designator);
        if (!report.ok()) {
            final StringBuilder issues = new StringBuilder("Validation failed");
            if (!report.issues().isEmpty()) {
                issues.append(": ");
                for (int i = 0; i < report.issues().size(); i++) {
                    if (i > 0) {
                        issues.append(" | ");
                    }
                    final ValidationIssue issue = report.issues().get(i);
                    issues.append(issue.code()).append(" — ").append(issue.message());
                }
            }
            writeLine(out, RemoteTcpProtocol.failure(issues.toString()));
            return;
        }
        final String details = report.updatedPlan()
                .map(plan -> designator + ";" + plan.status() + ";" + plan.testStatus()
                        + report.weatherSnapshotId().map(id -> ";" + id).orElse(""))
                .orElse(designator);
        LOGGER.info("Remote TCP validate designator={} ok", designator);
        writeLine(out, RemoteTcpProtocol.success(RemoteTcpProtocol.CODE_FLIGHT_VALIDATED, details));
    }

    private void handleRegisterFlightPlan(final BufferedWriter out, final String[] parts, final Set<Role> roles)
            throws IOException {
        ensureSessionRole(roles, AiControlRoles.PILOT);
        if (parts.length < 7) {
            writeLine(out, RemoteTcpProtocol.failure(
                    "REGISTER_FLIGHT_PLAN requires route;designator;aircraft;departure;fuel;pilotEmail"));
            return;
        }
        final String route = parts[1].trim();
        final String designator = parts[2].trim();
        final String aircraft = parts[3].trim();
        final LocalDateTime departure = LocalDateTime.parse(parts[4].trim());
        final double fuel = Double.parseDouble(parts[5].trim());
        final String pilotEmail = parts[6].trim();
        final FlightPlan plan = useCases.registerFlightPlan(
                route, designator, aircraft, departure, fuel, pilotEmail);
        LOGGER.info("Remote TCP register designator={} route={}", designator, route);
        writeLine(out, RemoteTcpProtocol.success(RemoteTcpProtocol.CODE_FLIGHT_REGISTERED,
                plan.flightDesignator() + ";" + plan.routeName() + ";" + plan.status() + ";" + plan.testStatus()));
    }

    private void handleListRegistered(final BufferedWriter out, final Set<Role> roles) throws IOException {
        ensureSessionRole(roles, AiControlRoles.PILOT);
        final List<String> rows = new ArrayList<>();
        for (final FlightPlan plan : useCases.listRegisteredFlightPlans()) {
            rows.add(plan.flightDesignator() + ";" + plan.routeName() + ";" + plan.aircraftRegistration()
                    + ";" + plan.departureDateTime() + ";" + plan.fuelLoad() + ";" + plan.pilotEmail()
                    + ";" + plan.status() + ";" + plan.testStatus());
        }
        LOGGER.info("Remote TCP list registered count={}", rows.size());
        writeLine(out, RemoteTcpProtocol.success(RemoteTcpProtocol.CODE_FLIGHT_PLANS_REGISTERED,
                "count=" + rows.size() + (rows.isEmpty() ? "" : ";" + String.join(";", rows))));
    }

    private void handleListImported(final BufferedWriter out, final Set<Role> roles) throws IOException {
        ensureSessionRole(roles, AiControlRoles.PILOT);
        final List<String> rows = new ArrayList<>();
        for (final var plan : useCases.listImportedFlightPlans()) {
            rows.add(plan.flightId() + ";" + plan.kind() + ";" + plan.legCount()
                    + ";" + plan.firstDepartureAirport() + ";" + plan.lastArrivalAirport());
        }
        LOGGER.info("Remote TCP list imported count={}", rows.size());
        writeLine(out, RemoteTcpProtocol.success(RemoteTcpProtocol.CODE_FLIGHT_PLANS_IMPORTED,
                "count=" + rows.size() + (rows.isEmpty() ? "" : ";" + String.join(";", rows))));
    }

    private void handleConsultWeather(final BufferedWriter out, final String[] parts, final Set<Role> roles)
            throws IOException {
        ensureSessionRole(roles, AiControlRoles.PILOT);
        if (parts.length < 3) {
            writeLine(out, RemoteTcpProtocol.failure("CONSULT_WEATHER requires area;yyyy-MM-dd"));
            return;
        }
        final LocalDate day = LocalDate.parse(parts[2].trim());
        final List<String> rows = new ArrayList<>();
        for (final WeatherData w : useCases.consultWeather(parts[1].trim(), day)) {
            rows.add(w.areaCode() + ";" + w.date() + ";" + w.windDirection() + ";" + w.windSpeed());
        }
        LOGGER.info("Remote TCP pilot consult area={} day={} rows={}", parts[1].trim(), day, rows.size());
        writeLine(out, RemoteTcpProtocol.success(RemoteTcpProtocol.CODE_WEATHER_CONSULT,
                "count=" + rows.size() + (rows.isEmpty() ? "" : ";" + String.join(";", rows))));
    }

    private static void clearSessionSafely() {
        try {
            AuthzRegistry.authorizationService().clearSession();
        } catch (final IllegalStateException ex) {
            // AuthzRegistry not configured (unit tests)
        }
    }

    private static void writeLine(final BufferedWriter out, final String message) throws IOException {
        out.write(message);
        out.newLine();
        out.flush();
    }
}
