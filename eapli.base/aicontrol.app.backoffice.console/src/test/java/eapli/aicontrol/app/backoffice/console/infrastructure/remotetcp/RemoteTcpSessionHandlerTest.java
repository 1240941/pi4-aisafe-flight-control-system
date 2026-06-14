package eapli.aicontrol.app.backoffice.console.infrastructure.remotetcp;

import eapli.aicontrol.app.backoffice.console.infrastructure.bootstrap.Us085DemoBootstrapper;
import eapli.aicontrol.flightplanmanagement.domain.FlightPlan;
import eapli.aicontrol.flightplanmanagement.domain.PlanStatus;
import eapli.aicontrol.flightplanmanagement.domain.PlanTestStatus;
import eapli.aicontrol.flightroutemanagement.domain.FlightRoute;
import eapli.aicontrol.flightroutemanagement.domain.RouteStatus;
import eapli.aicontrol.pilotmanagement.domain.CertifiedAircraftModelNames;
import eapli.aicontrol.pilotmanagement.domain.Pilot;
import eapli.aicontrol.pilotmanagement.domain.PilotStatus;
import eapli.aicontrol.usermanagement.domain.PhoneNumber;
import eapli.aicontrol.usermanagement.domain.SecurityClearance;
import eapli.aicontrol.usermanagement.domain.SkillsAssessment;
import eapli.aicontrol.usermanagement.domain.UserEmail;
import eapli.aicontrol.usermanagement.domain.UserStatus;
import eapli.aicontrol.infrastructure.authz.CredentialHandler;
import eapli.aicontrol.infrastructure.network.RemoteTcpProtocol;
import pt.isep.sem4pi.coreflightdsl.FlightPlanImportResult;
import pt.isep.sem4pi.coreflightdsl.domain.DimensionalValue;
import pt.isep.sem4pi.coreflightdsl.domain.FlightKind;
import pt.isep.sem4pi.coreflightdsl.domain.FlightPlanModel;
import pt.isep.sem4pi.coreflightdsl.domain.FuelModel;
import pt.isep.sem4pi.coreflightdsl.domain.LegModel;
import pt.isep.sem4pi.coreflightdsl.domain.RouteModel;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RemoteTcpSessionHandlerTest {

    private static final String FLIGHT_ID = Us085DemoBootstrapper.DEMO_DESIGNATOR;

    @Test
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
    void listPilotRosterAfterAtccLogin() throws Exception {
        final RemoteTcpGateway gateway = mock(RemoteTcpGateway.class);
        when(gateway.listPilotRoster()).thenReturn(List.of(
                new Pilot(
                        new UserEmail("pilot.demo@aisafe.com"),
                        "Demo Pilot",
                        new PhoneNumber("+351977777777"),
                        new SecurityClearance(LocalDate.of(2027, 1, 1)),
                        new SkillsAssessment(LocalDate.of(2026, 6, 1)),
                        UserStatus.ACTIVE,
                        "AISafe",
                        "Captain",
                        new CertifiedAircraftModelNames(List.of("A320", "A321")),
                        PilotStatus.ACTIVE)));

        try (ServerSocket serverSocket = new ServerSocket(0)) {
            runHandler(serverSocket, gateway, atccCredentials());

            try (Socket socket = new Socket("localhost", serverSocket.getLocalPort());
                 BufferedWriter out = writer(socket);
                 BufferedReader in = reader(socket)) {

                readLine(in);
                send(out, RemoteTcpProtocol.CMD_LOGIN + ";atcc.aisafe@aisafe.com;Password1");
                assertTrue(readLine(in).startsWith(RemoteTcpProtocol.SUCCESS));

                send(out, RemoteTcpProtocol.CMD_LIST_PILOT_ROSTER);
                assertTrue(readLine(in).contains(RemoteTcpProtocol.CODE_PILOT_ROSTER));

                send(out, RemoteTcpProtocol.CMD_BYE);
                readLine(in);
            }
        }
    }

    @Test
    void addWeatherAfterPilotLogin() throws Exception {
        final RemoteTcpGateway gateway = mock(RemoteTcpGateway.class);
        when(gateway.addWeatherToFlightPlan(eq(FLIGHT_ID), anyLong()))
                .thenReturn(new FlightPlan(FLIGHT_ID, "AI101", "CS-AIS01", LocalDateTime.now(), 100,
                        "pilot.testeus@aisafe.com", PlanStatus.DRAFT, PlanTestStatus.VOIDED_BY_WEATHER));

        try (ServerSocket serverSocket = new ServerSocket(0)) {
            runHandler(serverSocket, gateway, pilotCredentials());

            try (Socket socket = new Socket("localhost", serverSocket.getLocalPort());
                 BufferedWriter out = writer(socket);
                 BufferedReader in = reader(socket)) {

                readLine(in);
                send(out, RemoteTcpProtocol.CMD_LOGIN + ";pilot.testeus@aisafe.com;Password1");
                assertTrue(readLine(in).startsWith(RemoteTcpProtocol.SUCCESS));

                send(out, RemoteTcpProtocol.CMD_ADD_WEATHER + ";" + FLIGHT_ID + ";1");
                assertTrue(readLine(in).startsWith(RemoteTcpProtocol.SUCCESS));

                send(out, RemoteTcpProtocol.CMD_BYE);
                readLine(in);
            }
        }
    }

    @Test
    void importFlightPlanAfterPilotLogin() throws Exception {
        final RemoteTcpGateway gateway = mock(RemoteTcpGateway.class);
        final FlightPlanModel model = new FlightPlanModel(
                FLIGHT_ID,
                FlightKind.REGULAR,
                Optional.empty(),
                Optional.empty(),
                List.of(new LegModel(
                        "OPO",
                        "MAD",
                        new RouteModel("OPO", "MAD"),
                        List.of(),
                        List.of(),
                        Optional.empty(),
                        List.of(),
                        new FuelModel(new DimensionalValue(4200, "kg")))));
        when(gateway.importFlightPlan(any())).thenReturn(FlightPlanImportResult.success(model));

        try (ServerSocket serverSocket = new ServerSocket(0)) {
            runHandler(serverSocket, gateway, pilotCredentials());

            try (Socket socket = new Socket("localhost", serverSocket.getLocalPort());
                 BufferedWriter out = writer(socket);
                 BufferedReader in = reader(socket)) {

                readLine(in);
                send(out, RemoteTcpProtocol.CMD_LOGIN + ";pilot.testeus@aisafe.com;Password1");
                assertTrue(readLine(in).startsWith(RemoteTcpProtocol.SUCCESS));

                send(out, RemoteTcpProtocol.CMD_IMPORT_FLIGHT_PLAN);
                send(out, "flight " + FLIGHT_ID + " regular {");
                send(out, "}");
                send(out, RemoteTcpProtocol.CMD_IMPORT_FLIGHT_PLAN_END);
                assertTrue(readLine(in).contains(RemoteTcpProtocol.CODE_FLIGHT_IMPORTED));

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
