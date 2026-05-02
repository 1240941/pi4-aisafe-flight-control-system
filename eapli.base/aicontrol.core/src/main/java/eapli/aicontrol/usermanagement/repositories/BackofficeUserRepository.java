package eapli.aicontrol.usermanagement.repositories;

import eapli.aicontrol.usermanagement.domain.UserEmail;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.infrastructure.authz.domain.model.Username;

import java.util.Optional;

public interface BackofficeUserRepository {
    SystemUser save(SystemUser user);

    Iterable<SystemUser> findAll();

    Optional<SystemUser> ofIdentity(Username username);

    boolean containsOfIdentity(Username username);

    long count();

    void delete(SystemUser entity);

    void deleteOfIdentity(Username username);

    boolean existsByEmail(UserEmail email);

    boolean existsByUsername(String username);
}
