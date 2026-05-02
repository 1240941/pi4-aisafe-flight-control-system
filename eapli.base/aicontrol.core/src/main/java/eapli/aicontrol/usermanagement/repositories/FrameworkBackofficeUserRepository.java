package eapli.aicontrol.usermanagement.repositories;

import eapli.aicontrol.usermanagement.domain.UserEmail;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.infrastructure.authz.domain.model.Username;
import eapli.framework.infrastructure.authz.domain.repositories.UserRepository;

import java.util.Optional;

public class FrameworkBackofficeUserRepository implements BackofficeUserRepository {
    private final UserRepository userRepository;

    public FrameworkBackofficeUserRepository(final UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public SystemUser save(final SystemUser user) {
        return userRepository.save(user);
    }

    @Override
    public Iterable<SystemUser> findAll() {
        return userRepository.findAll();
    }

    @Override
    public Optional<SystemUser> ofIdentity(final Username username) {
        return userRepository.ofIdentity(username);
    }

    @Override
    public boolean containsOfIdentity(final Username username) {
        return userRepository.containsOfIdentity(username);
    }

    @Override
    public long count() {
        return userRepository.count();
    }

    @Override
    public void delete(final SystemUser entity) {
        userRepository.delete(entity);
    }

    @Override
    public void deleteOfIdentity(final Username username) {
        userRepository.deleteOfIdentity(username);
    }

    @Override
    public boolean existsByEmail(final UserEmail email) {
        for (final SystemUser user : userRepository.findAll()) {
            if (user.email().toString().equalsIgnoreCase(email.address())) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean existsByUsername(final String username) {
        return userRepository.ofIdentity(Username.valueOf(username)).isPresent();
    }
}
