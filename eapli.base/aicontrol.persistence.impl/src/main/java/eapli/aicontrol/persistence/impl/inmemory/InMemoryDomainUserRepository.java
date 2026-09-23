package eapli.aicontrol.persistence.impl.inmemory;

import eapli.aicontrol.usermanagement.domain.AirTransportCompanyCollaborator;
import eapli.aicontrol.usermanagement.domain.Pilot;
import eapli.aicontrol.usermanagement.domain.User;
import eapli.aicontrol.usermanagement.domain.UserEmail;
import eapli.aicontrol.usermanagement.repositories.DomainUserRepository;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public class InMemoryDomainUserRepository implements DomainUserRepository {

    private final Map<String, User> usersByEmail = new LinkedHashMap<>();

    @Override
    public User save(final User user) {
        usersByEmail.put(normalizeEmail(user.email().address()), user);
        return user;
    }

    @Override
    public boolean existsByEmail(final UserEmail email) {
        return usersByEmail.containsKey(normalizeEmail(email.address()));
    }

    @Override
    public Optional<String> airTransportCompanyNameForUserEmail(final String email) {
        if (email == null || email.isBlank()) {
            return Optional.empty();
        }
        final User user = usersByEmail.get(normalizeEmail(email));
        if (user instanceof AirTransportCompanyCollaborator collaborator) {
            return Optional.of(collaborator.companyName());
        }
        return Optional.empty();
    }

    @Override
    public Optional<Pilot> findPilotByEmail(final String email) {
        if (email == null || email.isBlank()) {
            return Optional.empty();
        }
        final User user = usersByEmail.get(normalizeEmail(email));
        if (user instanceof Pilot pilot) {
            return Optional.of(pilot);
        }
        return Optional.empty();
    }

    @Override
    public boolean hasValidSecurityClearanceForUserEmail(final String email) {
        if (email == null || email.isBlank()) {
            return false;
        }
        final User user = usersByEmail.get(normalizeEmail(email));
        return user != null && user.isSecurityClearanceValid();
    }

    private static String normalizeEmail(final String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
