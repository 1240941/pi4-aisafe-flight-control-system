package eapli.aicontrol.app.backoffice.console;

import eapli.aicontrol.Application;
import eapli.aicontrol.app.backoffice.console.infrastructure.bootstrap.AiControlBootstrapper;
import eapli.aicontrol.app.backoffice.console.infrastructure.remotetcp.RemoteAccessTcpServer;
import eapli.aicontrol.app.backoffice.console.infrastructure.weathertcp.WeatherTcpServer;
import eapli.aicontrol.infrastructure.persistence.PersistenceContext;
import eapli.aicontrol.usermanagement.domain.AiControlPasswordPolicy;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.domain.model.PlainTextEncoder;

import java.io.IOException;

/**
 * Headless entry point for DEI deployment: TCP remote access (US044 weather, US086 pilot on port 9000),
 * without the backoffice console login menu.
 */
public final class RemoteAccessMain {

    private RemoteAccessMain() {
    }

    public static void main(final String[] args) throws IOException {
        AuthzRegistry.configure(
                PersistenceContext.repositories().users(),
                new AiControlPasswordPolicy(),
                new PlainTextEncoder());
        new AiControlBootstrapper().execute();

        RemoteAccessTcpServer remoteServer = null;
        WeatherTcpServer weatherServer = null;
        try {
            if (Application.settings().isRemoteTcpServerEnabled()) {
                remoteServer = new RemoteAccessTcpServer();
                try {
                    remoteServer.start();
                } catch (final IOException ex) {
                    System.err.println("Cannot bind remote TCP port "
                            + Application.settings().getRemoteTcpPort() + ": " + ex.getMessage());
                    System.err.println("Another process is already using this port. Run:");
                    System.err.println("  ss -tlnp | grep -E '9000|10100'");
                    System.err.println("  pkill -f RemoteAccessMain");
                    System.err.println("  pkill -f AiControlBackoffice");
                    return;
                }
            }
            if (Application.settings().isWeatherTcpServerEnabled()) {
                weatherServer = new WeatherTcpServer(Application.settings().getWeatherTcpPort());
                try {
                    weatherServer.start();
                } catch (final IOException ex) {
                    System.err.println("Cannot bind weather TCP port "
                            + Application.settings().getWeatherTcpPort() + ": " + ex.getMessage());
                    return;
                }
            }
            System.out.println("Remote access server running. Press Ctrl+C to stop.");
            try {
                // Block until interrupted (tutorial: headless server on DEI VM).
                Thread.currentThread().join();
            } catch (final InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        } finally {
            if (remoteServer != null) {
                remoteServer.close();
            }
            if (weatherServer != null) {
                weatherServer.close();
            }
        }
    }
}
