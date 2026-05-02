package eapli.aicontrol.usermanagement.repositories;

import eapli.aicontrol.usermanagement.domain.User;
import eapli.aicontrol.usermanagement.domain.UserEmail;

public interface DomainUserRepository {
    User save(User user);

    boolean existsByEmail(UserEmail email);
}
