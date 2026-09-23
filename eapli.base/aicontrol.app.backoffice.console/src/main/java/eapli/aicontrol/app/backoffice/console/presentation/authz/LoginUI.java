package eapli.aicontrol.app.backoffice.console.presentation.authz;

import eapli.aicontrol.infrastructure.authz.CredentialHandler;
import eapli.framework.infrastructure.authz.domain.model.Role;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

public class LoginUI extends AbstractUI {
    private final Role[] allowedRoles;
    private final CredentialHandler credentialHandler;

    public LoginUI(final CredentialHandler credentialHandler, final Role... allowedRoles) {
        this.allowedRoles = allowedRoles;
        this.credentialHandler = credentialHandler;
    }

    @Override
    protected boolean doShow() {
        final String email = Console.readNonEmptyLine("Email:", "Please provide an email");
        final String password = Console.readLine("Password:");
        if (credentialHandler.authenticatedAnyOf(email, password, allowedRoles)) {
            return true;
        }
        System.out.println("Wrong email or password.");
        return false;
    }

    @Override
    public String headline() {
        return "Login";
    }
}
