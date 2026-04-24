package eapli.aicontrol.app.backoffice.console;

import eapli.aicontrol.app.backoffice.console.infrastructure.bootstrap.AiControlBootstrapper;
import eapli.aicontrol.app.backoffice.console.presentation.MainMenu;
import eapli.aicontrol.app.backoffice.console.presentation.authz.LoginUI;
import eapli.aicontrol.infrastructure.authz.AuthenticationCredentialHandler;
import eapli.aicontrol.infrastructure.persistence.PersistenceContext;
import eapli.aicontrol.usermanagement.domain.AiControlPasswordPolicy;
import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.domain.model.PlainTextEncoder;
import eapli.framework.infrastructure.pubsub.EventDispatcher;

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
        if (new LoginUI(new AuthenticationCredentialHandler(), AiControlRoles.BACKOFFICE_OPERATOR).show()) {
            new MainMenu().mainLoop();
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
