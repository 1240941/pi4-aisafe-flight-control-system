package eapli.aicontrol.app.backoffice.console.infrastructure.remotetcp;

import eapli.aicontrol.flightplanmanagement.domain.FlightPlan;
import eapli.aicontrol.flightplanmanagement.domain.PlanStatus;
import eapli.aicontrol.flightplanmanagement.domain.PlanTestStatus;
import eapli.aicontrol.flightroutemanagement.domain.FlightRoute;
import eapli.aicontrol.flightroutemanagement.domain.RouteStatus;
import eapli.aicontrol.infrastructure.authz.CredentialHandler;
import eapli.aicontrol.infrastructure.network.RemoteTcpProtocol;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RemoteTcpSessionHandlerTest {

    @Test
    @Disabled("TODO US078")
    void deactivateRouteAfterAtccLogin() throws Exception {
        final RemoteTcpGateway gateway = mock(RemoteTcpGateway.class);
        when(gateway.deactivateRoute(eq("AI101"), eq(LocalDate.of(2026, 12, 1))))
                .thenReturn(new FlightRoute("AI101", "AISafe", "OPO", "LPPR", "VSE", "LPVZ",
                        RouteStatus.DEACTIVATION_SCHEDULED, LocalDate.of(2026, 12, 1)));

        try (ServerSocket serverSocket = new ServerSocket(0)) {
            runHandler(serverSocket, gateway, atccCredentials());

            try (Socket socket = new Socket("localhost", serverSocket.getLocalPort());
                 BufferedWriter out = writer(socket);
                 BufferedReader in = reader(socket)) {

                readLine(in);
                send(out, RemoteTcpProtocol.CMD_LOGIN + ";atcc.aisafe@aisafe.com;Password1");
                assertTrue(readLine(in).startsWith(RemoteTcpProtocol.SUCCESS));

                send(out, RemoteTcpProtocol.CMD_DEACTIVATE_ROUTE + ";AI101;2026-12-01");
                assertTrue(readLine(in).startsWith(RemoteTcpProtocol.SUCCESS));

                send(out, RemoteTcpProtocol.CMD_BYE);
                readLine(in);
            }
        }
    }

    @Test
    @Disabled("TODO US086")
    void addWeatherAfterPilotLogin() throws Exception {
        final RemoteTcpGateway gateway = mock(RemoteTcpGateway.class);
        when(gateway.addWeatherToFlightPlan(eq("DEMO01"), anyLong()))
                .thenReturn(new FlightPlan("DEMO01", "AI101", "CS-AIS01", LocalDateTime.now(), 100,
                        "pilot.testeus@aisafe.com", PlanStatus.DRAFT, PlanTestStatus.VOIDED_BY_WEATHER));

        try (ServerSocket serverSocket = new ServerSocket(0)) {
            runHandler(serverSocket, gateway, pilotCredentials());

            try (Socket socket = new Socket("localhost", serverSocket.getLocalPort());
                 BufferedWriter out = writer(socket);
                 BufferedReader in = reader(socket)) {

                readLine(in);
                send(out, RemoteTcpProtocol.CMD_LOGIN + ";pilot.testeus@aisafe.com;Password1");
                assertTrue(readLine(in).startsWith(RemoteTcpProtocol.SUCCESS));

                send(out, RemoteTcpProtocol.CMD_ADD_WEATHER + ";DEMO01;1");
                assertTrue(readLine(in).startsWith(RemoteTcpProtocol.SUCCESS));

                send(out, RemoteTcpProtocol.CMD_BYE);
                readLine(in);
            }
        }
    }

    private static CredentialHandler atccCredentials() {
        return roleCredentials("atcc.aisafe@aisafe.com",
                eapli.aicontrol.usermanagement.domain.AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
    }

    private static CredentialHandler pilotCredentials() {
        return roleCredentials("pilot.testeus@aisafe.com",
                eapli.aicontrol.usermanagement.domain.AiControlRoles.PILOT);
    }

    private static CredentialHandler roleCredentials(
            final String expectedEmail,
            final eapli.framework.infrastructure.authz.domain.model.Role expectedRole) {
        return new CredentialHandler() {
            @Override
            public boolean authenticated(final String userEmail, final String password,
                                         final eapli.framework.infrastructure.authz.domain.model.Role onlyWithThis) {
                return userEmail.equalsIgnoreCase(expectedEmail) && onlyWithThis.equals(expectedRole);
            }

            @Override
            public boolean authenticatedAnyOf(final String userEmail, final String password,
                                              final eapli.framework.infrastructure.authz.domain.model.Role... roles) {
                for (final var r : roles) {
                    if (authenticated(userEmail, password, r)) {
                        return true;
                    }
                }
                return false;
            }
        };
    }

    private static void runHandler(final ServerSocket serverSocket, final RemoteTcpGateway gateway,
                                   final CredentialHandler credentials) {
        final Thread accept = new Thread(() -> {
            try {
                final Socket client = serverSocket.accept();
                new RemoteTcpSessionHandler(client, gateway, credentials).run();
            } catch (final IOException ex) {
                throw new RuntimeException(ex);
            }
        });
        accept.start();
    }

    private static BufferedWriter writer(final Socket socket) throws IOException {
        return new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));
    }

    private static BufferedReader reader(final Socket socket) throws IOException {
        return new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
    }

    private static void send(final BufferedWriter out, final String line) throws IOException {
        out.write(line);
        out.newLine();
        out.flush();
    }

    private static String readLine(final BufferedReader in) throws IOException {
        return in.readLine();
    }
}
