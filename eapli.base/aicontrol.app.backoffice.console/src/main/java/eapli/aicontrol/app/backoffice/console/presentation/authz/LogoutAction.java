package eapli.aicontrol.app.backoffice.console.presentation.authz;

import eapli.framework.actions.Action;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

public class LogoutAction implements Action {

    @Override
    public boolean execute() {
        AuthzRegistry.authorizationService().clearSession();
        System.out.println("Logged out. You will be asked to sign in again.");
        return true;
    }
}
