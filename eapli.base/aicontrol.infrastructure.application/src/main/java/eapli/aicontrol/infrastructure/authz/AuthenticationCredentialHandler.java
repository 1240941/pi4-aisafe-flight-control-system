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
        return authenticatedAnyOf(email, password, onlyWithThis);
    }

    @Override
    public boolean authenticatedAnyOf(final String email, final String password, final Role... roles) {
        final String username = usernameFromEmail(email);
        if (username == null || roles == null || roles.length == 0) {
            return false;
        }
        for (final Role role : roles) {
            if (authenticationService.authenticate(username, password, role).isPresent()) {
                return true;
            }
        }
        return false;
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
