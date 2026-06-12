package eapli.aicontrol.app.backoffice.console;

import eapli.aicontrol.app.backoffice.console.infrastructure.bootstrap.AiControlBootstrapper;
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

/**
 * Interactive backoffice console. For remote TCP (RCOMP / SCOMP), use {@link RemoteAccessMain} instead.
 */
public final class AiControlBackoffice extends BaseApp {

    private AiControlBackoffice() {
    }

    public static void main(final String[] args) {
        AuthzRegistry.configure(PersistenceContext.repositories().users(), new AiControlPasswordPolicy(),
                new PlainTextEncoder());
        new AiControlBootstrapper().execute();
        new AiControlBackoffice().run(args);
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
