package eapli.aicontrol.app.backoffice.console.infrastructure.weathertcp;

import eapli.aicontrol.infrastructure.authz.AuthenticationCredentialHandler;
import eapli.aicontrol.infrastructure.authz.CredentialHandler;
import eapli.aicontrol.infrastructure.network.WeatherTcpProtocol;
import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.aicontrol.weatherdatamanagement.domain.WeatherData;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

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

/**
 * Handles one Weather Person TCP client on a dedicated thread (session is thread-local in AuthzRegistry).
 */
public class WeatherTcpSessionHandler implements Runnable {

    private static final Logger LOGGER = LoggerFactory.getLogger(WeatherTcpSessionHandler.class);

    private final Socket socket;
    private final WeatherTcpGateway useCases;
    private final CredentialHandler credentialHandler;

    public WeatherTcpSessionHandler(final Socket socket) {
        this(socket, new WeatherTcpUseCases(), new AuthenticationCredentialHandler());
    }

    WeatherTcpSessionHandler(final Socket socket, final WeatherTcpGateway useCases,
                             final CredentialHandler credentialHandler) {
        this.socket = Objects.requireNonNull(socket, "socket must not be null");
        this.useCases = Objects.requireNonNull(useCases, "useCases must not be null");
        this.credentialHandler = Objects.requireNonNull(credentialHandler, "credentialHandler must not be null");
    }

    @Override
    public void run() {
        try (socket;
             BufferedReader in = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             BufferedWriter out = new BufferedWriter(
                     new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8))) {

            writeLine(out, WeatherTcpProtocol.GREETING);
            boolean authenticated = false;
            String line;

            while ((line = in.readLine()) != null) {
                final String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                final String[] parts = trimmed.split("\\|", -1);
                final String command = parts[0].trim().toUpperCase();

                switch (command) {
                    case WeatherTcpProtocol.CMD_LOGIN -> {
                        if (parts.length < 3) {
                            writeLine(out, WeatherTcpProtocol.err("LOGIN requires email|password"));
                            break;
                        }
                        authenticated = credentialHandler.authenticatedAnyOf(
                                parts[1].trim(), parts[2], AiControlRoles.WEATHER_PERSON);
                        if (authenticated) {
                            LOGGER.info("Weather TCP login accepted for {}", parts[1].trim());
                            writeLine(out, WeatherTcpProtocol.ok("Welcome"));
                        } else {
                            writeLine(out, WeatherTcpProtocol.err("Authentication failed"));
                        }
                    }
                    case WeatherTcpProtocol.CMD_LOGOUT, WeatherTcpProtocol.CMD_BYE -> {
                        if (authenticated) {
                            AuthzRegistry.authorizationService().clearSession();
                            authenticated = false;
                        }
                        writeLine(out, WeatherTcpProtocol.ok("Bye"));
                        return;
                    }
                    default -> {
                        if (!authenticated) {
                            writeLine(out, WeatherTcpProtocol.err("Login required"));
                            break;
                        }
                        handleAuthenticatedCommand(out, in, command, parts);
                    }
                }
            }
        } catch (final IOException ex) {
            LOGGER.debug("Weather TCP session closed: {}", ex.getMessage());
        } finally {
            clearSessionSafely();
        }
    }

    private static void clearSessionSafely() {
        try {
            AuthzRegistry.authorizationService().clearSession();
        } catch (final IllegalStateException ex) {
            // AuthzRegistry not configured (e.g. unit tests with mocked credentials)
        }
    }

    private void handleAuthenticatedCommand(final BufferedWriter out, final BufferedReader in,
                                            final String command, final String[] parts) throws IOException {
        try {
            switch (command) {
                case WeatherTcpProtocol.CMD_REGISTER -> handleRegister(out, parts);
                case WeatherTcpProtocol.CMD_CONSULT -> handleConsult(out, parts);
                case WeatherTcpProtocol.CMD_BULK_BEGIN -> handleBulkBegin(out, in, parts);
                default -> writeLine(out, WeatherTcpProtocol.err("Unknown command: " + command));
            }
        } catch (final IllegalArgumentException | IllegalStateException ex) {
            writeLine(out, WeatherTcpProtocol.err(ex.getMessage()));
        }
    }

    private void handleRegister(final BufferedWriter out, final String[] parts) throws IOException {
        if (parts.length < 5) {
            writeLine(out, WeatherTcpProtocol.err("REGISTER requires area|datetime|direction|speed"));
            return;
        }
        final LocalDateTime at = LocalDateTime.parse(parts[2].trim());
        final double direction = Double.parseDouble(parts[3].trim());
        final double speed = Double.parseDouble(parts[4].trim());
        final WeatherData saved = useCases.register(parts[1].trim(), at, direction, speed);
        LOGGER.info("Weather TCP register area={} at={}", saved.areaCode(), saved.date());
        writeLine(out, WeatherTcpProtocol.ok(saved.areaCode() + ";" + saved.date()));
    }

    private void handleConsult(final BufferedWriter out, final String[] parts) throws IOException {
        if (parts.length < 3) {
            writeLine(out, WeatherTcpProtocol.err("CONSULT requires area|yyyy-MM-dd"));
            return;
        }
        final LocalDate day = LocalDate.parse(parts[2].trim());
        final List<String> rows = new ArrayList<>();
        for (final WeatherData w : useCases.consult(parts[1].trim(), day)) {
            rows.add(w.areaCode() + ";" + w.date() + ";" + w.windDirection() + ";" + w.windSpeed());
        }
        LOGGER.info("Weather TCP consult area={} day={} rows={}", parts[1].trim(), day, rows.size());
        writeLine(out, WeatherTcpProtocol.ok("count=" + rows.size() + ";" + String.join(";", rows)));
    }

    private void handleBulkBegin(final BufferedWriter out, final BufferedReader in,
                                 final String[] parts) throws IOException {
        if (parts.length < 2 || parts[1].trim().isEmpty()) {
            writeLine(out, WeatherTcpProtocol.err("BULK_BEGIN requires dataSourceId"));
            return;
        }
        final String dataSourceId = parts[1].trim();
        final List<String> csvLines = new ArrayList<>();
        String line;
        while ((line = in.readLine()) != null) {
            final String trimmed = line.trim();
            if (WeatherTcpProtocol.CMD_BULK_END.equalsIgnoreCase(trimmed)) {
                break;
            }
            csvLines.add(line);
        }
        if (csvLines.isEmpty()) {
            writeLine(out, WeatherTcpProtocol.err("Empty CSV payload"));
            return;
        }
        final Path temp = Files.createTempFile("weather-tcp-import-", ".csv");
        try {
            Files.write(temp, csvLines, StandardCharsets.UTF_8);
            final var result = useCases.bulkImport(dataSourceId, temp);
            if (!result.ok()) {
                writeLine(out, WeatherTcpProtocol.err("Import failed: " + result.issues().size() + " issue(s)"));
                return;
            }
            LOGGER.info("Weather TCP bulk import source={} rows={}", dataSourceId, result.importedCount());
            writeLine(out, WeatherTcpProtocol.ok("imported=" + result.importedCount()));
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    private static void writeLine(final BufferedWriter out, final String message) throws IOException {
        out.write(message);
        out.newLine();
        out.flush();
    }
}
