package eapli.aicontrol.usermanagement.repositories;

import eapli.aicontrol.usermanagement.domain.Pilot;
import eapli.aicontrol.usermanagement.domain.User;
import eapli.aicontrol.usermanagement.domain.UserEmail;

import java.util.Optional;

public interface DomainUserRepository {
    User save(User user);

    boolean existsByEmail(UserEmail email);

    /**
     * Domain profile company name for {@code AirTransportCompanyCollaborator} users (matches AIR_TRANSPORT_COMPANY scope).
     */
    Optional<String> airTransportCompanyNameForUserEmail(String email);

    Optional<Pilot> findPilotByEmail(String email);

    boolean hasValidSecurityClearanceForUserEmail(String email);
}
