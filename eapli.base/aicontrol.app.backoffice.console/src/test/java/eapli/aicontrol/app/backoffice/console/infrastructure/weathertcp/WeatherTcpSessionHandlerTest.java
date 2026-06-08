package eapli.aicontrol.app.backoffice.console.infrastructure.weathertcp;

import eapli.aicontrol.infrastructure.authz.CredentialHandler;
import eapli.aicontrol.infrastructure.network.WeatherTcpProtocol;
import eapli.aicontrol.weatherdatamanagement.domain.WeatherData;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class WeatherTcpSessionHandlerTest {

    @Test
    void registerAfterLoginReturnsOk() throws Exception {
        final WeatherTcpGateway gateway = mock(WeatherTcpGateway.class);
        when(gateway.register(eq("PT_NORTH"), any(), eq(270.0), eq(8.5)))
                .thenReturn(new WeatherData(
                        LocalDateTime.of(2026, 5, 17, 14, 0), 270, 8.5, "PT_NORTH", "weather@aicontrol.local"));

        final CredentialHandler credentials = new CredentialHandler() {
            @Override
            public boolean authenticated(final String email, final String password,
                                         final eapli.framework.infrastructure.authz.domain.model.Role onlyWithThis) {
                return true;
            }

            @Override
            public boolean authenticatedAnyOf(final String email, final String password,
                                              final eapli.framework.infrastructure.authz.domain.model.Role... roles) {
                return true;
            }
        };

        try (ServerSocket serverSocket = new ServerSocket(0)) {
            final int port = serverSocket.getLocalPort();
            final Thread accept = new Thread(() -> {
                try {
                    final Socket client = serverSocket.accept();
                    new WeatherTcpSessionHandler(client, gateway, credentials).run();
                } catch (final IOException ex) {
                    throw new RuntimeException(ex);
                }
            });
            accept.start();

            try (Socket socket = new Socket("localhost", port);
                 BufferedWriter out = new BufferedWriter(
                         new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));
                 BufferedReader in = new BufferedReader(
                         new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))) {

                readLine(in);
                send(out, WeatherTcpProtocol.CMD_LOGIN + "|weather@aicontrol.local|Password1");
                assertTrue(readLine(in).startsWith(WeatherTcpProtocol.OK));

                send(out, WeatherTcpProtocol.CMD_REGISTER + "|PT_NORTH|2026-05-17T14:00:00|270|8.5");
                assertTrue(readLine(in).startsWith(WeatherTcpProtocol.OK));

                send(out, WeatherTcpProtocol.CMD_BYE);
                readLine(in);
            }
            accept.join(2000);
        }
    }

    @Test
    void rejectsCommandBeforeLogin() throws Exception {
        final WeatherTcpGateway gateway = mock(WeatherTcpGateway.class);
        final CredentialHandler credentials = new CredentialHandler() {
            @Override
            public boolean authenticated(final String email, final String password,
                                         final eapli.framework.infrastructure.authz.domain.model.Role onlyWithThis) {
                return false;
            }

            @Override
            public boolean authenticatedAnyOf(final String email, final String password,
                                              final eapli.framework.infrastructure.authz.domain.model.Role... roles) {
                return false;
            }
        };

        try (ServerSocket serverSocket = new ServerSocket(0)) {
            final int port = serverSocket.getLocalPort();
            final Thread accept = new Thread(() -> {
                try {
                    final Socket client = serverSocket.accept();
                    new WeatherTcpSessionHandler(client, gateway, credentials).run();
                } catch (final IOException ex) {
                    throw new RuntimeException(ex);
                }
            });
            accept.start();

            try (Socket socket = new Socket("localhost", port);
                 BufferedWriter out = new BufferedWriter(
                         new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));
                 BufferedReader in = new BufferedReader(
                         new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))) {

                readLine(in);
                send(out, WeatherTcpProtocol.CMD_CONSULT + "|PT_NORTH|2026-05-17");
                assertTrue(readLine(in).startsWith(WeatherTcpProtocol.ERR));
            }
            accept.join(2000);
        }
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
