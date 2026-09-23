package eapli.aicontrol.infrastructure.authz;

import eapli.framework.infrastructure.authz.domain.model.Role;

public interface CredentialHandler {
    boolean authenticated(String email, String password, Role onlyWithThis);

    boolean authenticatedAnyOf(String email, String password, Role... roles);
}
