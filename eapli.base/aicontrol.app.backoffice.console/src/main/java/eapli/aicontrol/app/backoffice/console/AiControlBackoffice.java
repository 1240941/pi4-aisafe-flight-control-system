package eapli.aicontrol.app.backoffice.console;

import eapli.aicontrol.Application;
import eapli.aicontrol.app.backoffice.console.infrastructure.bootstrap.AiControlBootstrapper;
import eapli.aicontrol.app.backoffice.console.infrastructure.weathertcp.WeatherTcpServer;
import eapli.aicontrol.app.backoffice.console.presentation.MainMenu;
import eapli.aicontrol.app.backoffice.console.presentation.authz.BackofficeLoginRoles;
import eapli.aicontrol.app.backoffice.console.presentation.authz.LoginUI;
import eapli.aicontrol.infrastructure.authz.AuthenticationCredentialHandler;
import eapli.aicontrol.infrastructure.persistence.PersistenceContext;
import eapli.aicontrol.usermanagement.domain.AiControlPasswordPolicy;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.domain.model.PlainTextEncoder;
import eapli.framework.infrastructure.pubsub.EventDispatcher;

public final class AiControlBackoffice extends BaseApp {

    private WeatherTcpServer weatherTcpServer;

    private AiControlBackoffice() {
    }

    public static void main(final String[] args) {
        AuthzRegistry.configure(PersistenceContext.repositories().users(), new AiControlPasswordPolicy(),
                new PlainTextEncoder());
        new AiControlBootstrapper().execute();
        final AiControlBackoffice app = new AiControlBackoffice();
        app.startWeatherTcpServerIfEnabled();
        app.run(args);
        app.stopWeatherTcpServer();
    }

    private void startWeatherTcpServerIfEnabled() {
        if (Application.settings().isWeatherTcpServerEnabled()) {
            weatherTcpServer = new WeatherTcpServer(Application.settings().getWeatherTcpPort());
            weatherTcpServer.start();
        }
    }

    private void stopWeatherTcpServer() {
        if (weatherTcpServer != null) {
            weatherTcpServer.close();
        }
    }

    @Override
    protected void doMain(final String[] args) {
        final AuthorizationService authz = AuthzRegistry.authorizationService();
        while (true) {
            if (!new LoginUI(new AuthenticationCredentialHandler(), BackofficeLoginRoles.ALL).show()) {
                break;
            }
            new MainMenu().mainLoop();
            if (authz.hasSession()) {
                break;
            }
        }
    }

    @Override
    protected String appTitle() {
        return "AIControl Back Office";
    }

    @Override
    protected String appGoodbye() {
        return "AIControl Back Office";
    }

    @Override
    protected void doSetupEventHandlers(final EventDispatcher dispatcher) {
        // no handlers
    }
}
