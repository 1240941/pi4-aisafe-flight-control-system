package eapli.aicontrol.infrastructure.authz;

import eapli.aicontrol.infrastructure.persistence.PersistenceContext;
import eapli.framework.infrastructure.authz.application.Authenticator;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.domain.model.Role;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;

public class AuthenticationCredentialHandler implements CredentialHandler {
    private final Authenticator authenticationService = AuthzRegistry.authenticationService();

    @Override
    public boolean authenticated(final String email, final String password, final Role onlyWithThis) {
        final String username = usernameFromEmail(email);
        if (username == null) {
            return false;
        }
        return authenticationService.authenticate(username, password, onlyWithThis).isPresent();
    }

    private String usernameFromEmail(final String email) {
        for (final SystemUser user : PersistenceContext.repositories().users().findAll()) {
            if (user.email().toString().equalsIgnoreCase(email)) {
                return user.username().toString();
            }
        }
        return null;
    }
}
