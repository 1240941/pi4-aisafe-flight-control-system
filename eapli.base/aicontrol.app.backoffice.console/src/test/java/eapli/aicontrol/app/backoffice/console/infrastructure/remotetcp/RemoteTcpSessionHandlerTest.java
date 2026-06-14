package eapli.aicontrol.app.backoffice.console.infrastructure.remotetcp;

import eapli.aicontrol.app.backoffice.console.infrastructure.bootstrap.Us085DemoBootstrapper;
import eapli.aicontrol.flightplanmanagement.domain.FlightPlan;
import eapli.aicontrol.flightplanmanagement.domain.PlanStatus;
import eapli.aicontrol.flightplanmanagement.domain.PlanTestStatus;
import eapli.aicontrol.flightroutemanagement.domain.FlightRoute;
import eapli.aicontrol.flightroutemanagement.domain.RouteStatus;
import eapli.aicontrol.fleetmanagement.domain.FleetAircraft;
import eapli.aicontrol.fleetmanagement.domain.OperationalStatus;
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
import eapli.aicontrol.flightplanmanagement.domain.ImportedFlightPlan;
import eapli.aicontrol.flightplanvalidation.domain.FlightPlanValidationReport;
import eapli.aicontrol.flightplanvalidation.domain.ValidationIssue;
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

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import eapli.aicontrol.weatherdatamanagement.application.BulkWeatherImportResult;
import eapli.aicontrol.weatherdatamanagement.domain.WeatherData;
import java.util.List;
import java.util.Optional;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RemoteTcpSessionHandlerTest {

    private static final String FLIGHT_ID = Us085DemoBootstrapper.DEMO_DESIGNATOR;

    @Test
    void listFleetAfterAtccLogin() throws Exception {
        final RemoteTcpGateway gateway = mock(RemoteTcpGateway.class);
        when(gateway.listFleet()).thenReturn(List.of(
                new FleetAircraft("CS-AIS01", "AISafe", "737-800", "Boeing", 189,
                        LocalDate.of(2015, 3, 10), OperationalStatus.ACTIVE, "PT",
                        "CFM56-7B", "CFM International", 150, 20, 10)));

        try (ServerSocket serverSocket = new ServerSocket(0)) {
            runHandler(serverSocket, gateway, atccCredentials());

            try (Socket socket = new Socket("localhost", serverSocket.getLocalPort());
                 BufferedWriter out = writer(socket);
                 BufferedReader in = reader(socket)) {

                readLine(in);
                send(out, RemoteTcpProtocol.CMD_LOGIN + ";atcc.aisafe@aisafe.com;Password1");
                assertTrue(readLine(in).startsWith(RemoteTcpProtocol.SUCCESS));

                send(out, RemoteTcpProtocol.CMD_LIST_FLEET);
                assertTrue(readLine(in).contains(RemoteTcpProtocol.CODE_FLEET_LIST));

                send(out, RemoteTcpProtocol.CMD_BYE);
                readLine(in);
            }
        }
    }

    @Test
    void listFleetByModelAfterAtccLogin() throws Exception {
        final RemoteTcpGateway gateway = mock(RemoteTcpGateway.class);
        when(gateway.listFleetByModel(eq("737-800"))).thenReturn(List.of(
                new FleetAircraft("CS-AIS01", "AISafe", "737-800", "Boeing", 189,
                        LocalDate.of(2015, 3, 10), OperationalStatus.ACTIVE, "PT",
                        "CFM56-7B", "CFM International", 150, 20, 10)));

        try (ServerSocket serverSocket = new ServerSocket(0)) {
            runHandler(serverSocket, gateway, atccCredentials());

            try (Socket socket = new Socket("localhost", serverSocket.getLocalPort());
                 BufferedWriter out = writer(socket);
                 BufferedReader in = reader(socket)) {

                readLine(in);
                send(out, RemoteTcpProtocol.CMD_LOGIN + ";atcc.aisafe@aisafe.com;Password1");
                assertTrue(readLine(in).startsWith(RemoteTcpProtocol.SUCCESS));

                send(out, RemoteTcpProtocol.CMD_LIST_FLEET + ";model;737-800");
                assertTrue(readLine(in).contains(RemoteTcpProtocol.CODE_FLEET_LIST));

                send(out, RemoteTcpProtocol.CMD_BYE);
                readLine(in);
            }
        }
    }

    @Test
    void createRouteAfterAtccLogin() throws Exception {
        final RemoteTcpGateway gateway = mock(RemoteTcpGateway.class);
        when(gateway.createRoute(eq("AI202"), eq("OPO"), eq("LPPR"), eq("LIS"), eq("LPPT")))
                .thenReturn(new FlightRoute("AI202", "AISafe", "OPO", "LPPR", "LIS", "LPPT",
                        RouteStatus.ACTIVE, null));

        try (ServerSocket serverSocket = new ServerSocket(0)) {
            runHandler(serverSocket, gateway, atccCredentials());

            try (Socket socket = new Socket("localhost", serverSocket.getLocalPort());
                 BufferedWriter out = writer(socket);
                 BufferedReader in = reader(socket)) {

                readLine(in);
                send(out, RemoteTcpProtocol.CMD_LOGIN + ";atcc.aisafe@aisafe.com;Password1");
                assertTrue(readLine(in).startsWith(RemoteTcpProtocol.SUCCESS));

                send(out, RemoteTcpProtocol.CMD_CREATE_ROUTE + ";AI202;OPO;LPPR;LIS;LPPT");
                assertTrue(readLine(in).contains(RemoteTcpProtocol.CODE_ROUTE_CREATED));

                send(out, RemoteTcpProtocol.CMD_BYE);
                readLine(in);
            }
        }
    }

    @Test
    void addPilotAfterAtccLogin() throws Exception {
        final RemoteTcpGateway gateway = mock(RemoteTcpGateway.class);
        when(gateway.addPilot(
                eq("new.pilot@aisafe.com"),
                eq("New Pilot"),
                eq("+351911111111"),
                eq(LocalDate.of(2027, 1, 1)),
                eq(LocalDate.of(2026, 6, 1)),
                eq("First Officer"),
                eq("737-800")))
                .thenReturn(new Pilot(
                        new UserEmail("new.pilot@aisafe.com"),
                        "New Pilot",
                        new PhoneNumber("+351911111111"),
                        new SecurityClearance(LocalDate.of(2027, 1, 1)),
                        new SkillsAssessment(LocalDate.of(2026, 6, 1)),
                        UserStatus.ACTIVE,
                        "AISafe",
                        "First Officer",
                        new CertifiedAircraftModelNames(List.of("737-800")),
                        PilotStatus.ACTIVE));

        try (ServerSocket serverSocket = new ServerSocket(0)) {
            runHandler(serverSocket, gateway, atccCredentials());

            try (Socket socket = new Socket("localhost", serverSocket.getLocalPort());
                 BufferedWriter out = writer(socket);
                 BufferedReader in = reader(socket)) {

                readLine(in);
                send(out, RemoteTcpProtocol.CMD_LOGIN + ";atcc.aisafe@aisafe.com;Password1");
                assertTrue(readLine(in).startsWith(RemoteTcpProtocol.SUCCESS));

                send(out, RemoteTcpProtocol.CMD_ADD_PILOT
                        + ";new.pilot@aisafe.com;New Pilot;+351911111111;2027-01-01;2026-06-01;First Officer;737-800");
                assertTrue(readLine(in).contains(RemoteTcpProtocol.CODE_PILOT_ADDED));

                send(out, RemoteTcpProtocol.CMD_BYE);
                readLine(in);
            }
        }
    }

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

    @Test
    void validateFlightPlanAfterPilotLogin() throws Exception {
        final RemoteTcpGateway gateway = mock(RemoteTcpGateway.class);
        final FlightPlan validated = new FlightPlan(
                FLIGHT_ID, "AI101", "CS-AIS01", LocalDateTime.of(2026, 6, 15, 14, 0), 4200,
                "pilot.testeus@aisafe.com", PlanStatus.VALIDATED, PlanTestStatus.TESTED);
        when(gateway.validateFlightPlan(FLIGHT_ID)).thenReturn(new FlightPlanValidationReport(
                true, FLIGHT_ID, Instant.now(), Optional.of("snap-1"), List.of(), Optional.of(validated)));

        try (ServerSocket serverSocket = new ServerSocket(0)) {
            runHandler(serverSocket, gateway, pilotCredentials());

            try (Socket socket = new Socket("localhost", serverSocket.getLocalPort());
                 BufferedWriter out = writer(socket);
                 BufferedReader in = reader(socket)) {

                readLine(in);
                send(out, RemoteTcpProtocol.CMD_LOGIN + ";pilot.testeus@aisafe.com;Password1");
                assertTrue(readLine(in).startsWith(RemoteTcpProtocol.SUCCESS));

                send(out, RemoteTcpProtocol.CMD_VALIDATE_FLIGHT_PLAN + ";" + FLIGHT_ID);
                assertTrue(readLine(in).contains(RemoteTcpProtocol.CODE_FLIGHT_VALIDATED));

                send(out, RemoteTcpProtocol.CMD_BYE);
                readLine(in);
            }
        }
    }

    @Test
    void registerFlightPlanAfterPilotLogin() throws Exception {
        final RemoteTcpGateway gateway = mock(RemoteTcpGateway.class);
        when(gateway.registerFlightPlan(
                eq("AI101"), eq("TP999"), eq("CS-AIS01"),
                eq(LocalDateTime.of(2026, 7, 1, 10, 0)), eq(3000.0), eq("pilot.testeus@aisafe.com")))
                .thenReturn(new FlightPlan(
                        "TP999", "AI101", "CS-AIS01", LocalDateTime.of(2026, 7, 1, 10, 0), 3000,
                        "pilot.testeus@aisafe.com", PlanStatus.DRAFT, PlanTestStatus.NOT_TESTED));

        try (ServerSocket serverSocket = new ServerSocket(0)) {
            runHandler(serverSocket, gateway, pilotCredentials());

            try (Socket socket = new Socket("localhost", serverSocket.getLocalPort());
                 BufferedWriter out = writer(socket);
                 BufferedReader in = reader(socket)) {

                readLine(in);
                send(out, RemoteTcpProtocol.CMD_LOGIN + ";pilot.testeus@aisafe.com;Password1");
                assertTrue(readLine(in).startsWith(RemoteTcpProtocol.SUCCESS));

                send(out, RemoteTcpProtocol.CMD_REGISTER_FLIGHT_PLAN
                        + ";AI101;TP999;CS-AIS01;2026-07-01T10:00;3000;pilot.testeus@aisafe.com");
                assertTrue(readLine(in).contains(RemoteTcpProtocol.CODE_FLIGHT_REGISTERED));

                send(out, RemoteTcpProtocol.CMD_BYE);
                readLine(in);
            }
        }
    }

    @Test
    void listRegisteredAfterPilotLogin() throws Exception {
        final RemoteTcpGateway gateway = mock(RemoteTcpGateway.class);
        when(gateway.listRegisteredFlightPlans()).thenReturn(List.of(
                new FlightPlan(FLIGHT_ID, "AI101", "CS-AIS01", LocalDateTime.now(), 4200,
                        "pilot.testeus@aisafe.com", PlanStatus.DRAFT, PlanTestStatus.NOT_TESTED)));

        try (ServerSocket serverSocket = new ServerSocket(0)) {
            runHandler(serverSocket, gateway, pilotCredentials());

            try (Socket socket = new Socket("localhost", serverSocket.getLocalPort());
                 BufferedWriter out = writer(socket);
                 BufferedReader in = reader(socket)) {

                readLine(in);
                send(out, RemoteTcpProtocol.CMD_LOGIN + ";pilot.testeus@aisafe.com;Password1");
                assertTrue(readLine(in).startsWith(RemoteTcpProtocol.SUCCESS));

                send(out, RemoteTcpProtocol.CMD_LIST_REGISTERED);
                assertTrue(readLine(in).contains(RemoteTcpProtocol.CODE_FLIGHT_PLANS_REGISTERED));

                send(out, RemoteTcpProtocol.CMD_BYE);
                readLine(in);
            }
        }
    }

    @Test
    void registerWeatherAfterWeatherLogin() throws Exception {
        final RemoteTcpGateway gateway = mock(RemoteTcpGateway.class);
        when(gateway.registerWeather(eq("PT_NORTH"), any(), eq(270.0), eq(8.5)))
                .thenReturn(new WeatherData(
                        LocalDateTime.of(2026, 5, 17, 14, 0), 270.0, 8.5, "PT_NORTH", "weather@aisafe.local"));

        try (ServerSocket serverSocket = new ServerSocket(0)) {
            runHandler(serverSocket, gateway, weatherCredentials());

            try (Socket socket = new Socket("localhost", serverSocket.getLocalPort());
                 BufferedWriter out = writer(socket);
                 BufferedReader in = reader(socket)) {

                readLine(in);
                send(out, RemoteTcpProtocol.CMD_LOGIN + ";weather@aisafe.local;Password1");
                assertTrue(readLine(in).startsWith(RemoteTcpProtocol.SUCCESS));

                send(out, RemoteTcpProtocol.CMD_REGISTER + ";PT_NORTH;2026-05-17T14:00;270;8.5");
                assertTrue(readLine(in).contains(RemoteTcpProtocol.CODE_WEATHER_REGISTERED));

                send(out, RemoteTcpProtocol.CMD_BYE);
                readLine(in);
            }
        }
    }

    @Test
    void consultWeatherAfterWeatherLogin() throws Exception {
        final RemoteTcpGateway gateway = mock(RemoteTcpGateway.class);
        when(gateway.consultWeather(eq("PT_NORTH"), eq(LocalDate.of(2026, 6, 15))))
                .thenReturn(List.of(new WeatherData(
                        LocalDateTime.of(2026, 6, 15, 9, 0), 270.0, 8.5, "PT_NORTH", "weather@aisafe.local")));

        try (ServerSocket serverSocket = new ServerSocket(0)) {
            runHandler(serverSocket, gateway, weatherCredentials());

            try (Socket socket = new Socket("localhost", serverSocket.getLocalPort());
                 BufferedWriter out = writer(socket);
                 BufferedReader in = reader(socket)) {

                readLine(in);
                send(out, RemoteTcpProtocol.CMD_LOGIN + ";weather@aisafe.local;Password1");
                assertTrue(readLine(in).startsWith(RemoteTcpProtocol.SUCCESS));

                send(out, RemoteTcpProtocol.CMD_CONSULT + ";PT_NORTH;2026-06-15");
                assertTrue(readLine(in).contains(RemoteTcpProtocol.CODE_WEATHER_CONSULT));

                send(out, RemoteTcpProtocol.CMD_BYE);
                readLine(in);
            }
        }
    }

    @Test
    void bulkImportAfterWeatherLogin() throws Exception {
        final RemoteTcpGateway gateway = mock(RemoteTcpGateway.class);
        when(gateway.bulkImportWeather(eq("happy-weather"), any(Path.class)))
                .thenReturn(BulkWeatherImportResult.success(3));

        try (ServerSocket serverSocket = new ServerSocket(0)) {
            runHandler(serverSocket, gateway, weatherCredentials());

            try (Socket socket = new Socket("localhost", serverSocket.getLocalPort());
                 BufferedWriter out = writer(socket);
                 BufferedReader in = reader(socket)) {

                readLine(in);
                send(out, RemoteTcpProtocol.CMD_LOGIN + ";weather@aisafe.local;Password1");
                assertTrue(readLine(in).startsWith(RemoteTcpProtocol.SUCCESS));

                send(out, RemoteTcpProtocol.CMD_BULK_BEGIN + ";happy-weather");
                send(out, "area_code,observation_at,wind_direction_deg,wind_speed_mps");
                send(out, "PT_NORTH,2026-06-15T09:00,270,8.5");
                send(out, RemoteTcpProtocol.CMD_BULK_END);
                assertTrue(readLine(in).contains("BULK_IMPORTED"));

                send(out, RemoteTcpProtocol.CMD_BYE);
                readLine(in);
            }
        }
    }

    @Test
    void rejectsWeatherCommandWithoutLogin() throws Exception {
        final RemoteTcpGateway gateway = mock(RemoteTcpGateway.class);

        try (ServerSocket serverSocket = new ServerSocket(0)) {
            runHandler(serverSocket, gateway, weatherCredentials());

            try (Socket socket = new Socket("localhost", serverSocket.getLocalPort());
                 BufferedWriter out = writer(socket);
                 BufferedReader in = reader(socket)) {

                readLine(in);
                send(out, RemoteTcpProtocol.CMD_CONSULT + ";PT_NORTH;2026-06-15");
                assertTrue(readLine(in).contains("Authentication required"));

                send(out, RemoteTcpProtocol.CMD_BYE);
                readLine(in);
            }
        }
    }

    @Test
    void consultWeatherAfterPilotLogin() throws Exception {
        final RemoteTcpGateway gateway = mock(RemoteTcpGateway.class);
        when(gateway.consultWeather(eq("PT_NORTH"), eq(LocalDate.of(2026, 6, 15))))
                .thenReturn(List.of(new WeatherData(
                        LocalDateTime.of(2026, 6, 15, 9, 0), 270.0, 8.5, "PT_NORTH", "weather@aisafe.local")));

        try (ServerSocket serverSocket = new ServerSocket(0)) {
            runHandler(serverSocket, gateway, pilotCredentials());

            try (Socket socket = new Socket("localhost", serverSocket.getLocalPort());
                 BufferedWriter out = writer(socket);
                 BufferedReader in = reader(socket)) {

                readLine(in);
                send(out, RemoteTcpProtocol.CMD_LOGIN + ";pilot.testeus@aisafe.com;Password1");
                assertTrue(readLine(in).startsWith(RemoteTcpProtocol.SUCCESS));

                send(out, RemoteTcpProtocol.CMD_CONSULT_WEATHER + ";PT_NORTH;2026-06-15");
                assertTrue(readLine(in).contains(RemoteTcpProtocol.CODE_WEATHER_CONSULT));

                send(out, RemoteTcpProtocol.CMD_BYE);
                readLine(in);
            }
        }
    }

    @Test
    void rejectsPilotCommandWithoutLogin() throws Exception {
        final RemoteTcpGateway gateway = mock(RemoteTcpGateway.class);

        try (ServerSocket serverSocket = new ServerSocket(0)) {
            runHandler(serverSocket, gateway, pilotCredentials());

            try (Socket socket = new Socket("localhost", serverSocket.getLocalPort());
                 BufferedWriter out = writer(socket);
                 BufferedReader in = reader(socket)) {

                readLine(in);
                send(out, RemoteTcpProtocol.CMD_VALIDATE_FLIGHT_PLAN + ";" + FLIGHT_ID);
                assertTrue(readLine(in).contains("Authentication required"));

                send(out, RemoteTcpProtocol.CMD_BYE);
                readLine(in);
            }
        }
    }

    @Test
    void rejectsAtccCommandWithoutLogin() throws Exception {
        final RemoteTcpGateway gateway = mock(RemoteTcpGateway.class);

        try (ServerSocket serverSocket = new ServerSocket(0)) {
            runHandler(serverSocket, gateway, atccCredentials());

            try (Socket socket = new Socket("localhost", serverSocket.getLocalPort());
                 BufferedWriter out = writer(socket);
                 BufferedReader in = reader(socket)) {

                readLine(in);
                send(out, RemoteTcpProtocol.CMD_LIST_PILOT_ROSTER);
                assertTrue(readLine(in).contains("Authentication required"));

                send(out, RemoteTcpProtocol.CMD_BYE);
                readLine(in);
            }
        }
    }

    private static CredentialHandler weatherCredentials() {
        return roleCredentials("weather@aisafe.local",
                eapli.aicontrol.usermanagement.domain.AiControlRoles.WEATHER_PERSON);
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
