package eapli.aicontrol.pilotmanagement.application;

import eapli.aicontrol.pilotmanagement.domain.Pilot;
import eapli.aicontrol.pilotmanagement.repositories.PilotRepository;
import eapli.aicontrol.usermanagement.repositories.DomainUserRepository;

import java.util.List;

public class ListPilotRosterService {

    private final PilotRepository pilotRepository;
    private final DomainUserRepository domainUserRepository;

    public ListPilotRosterService(
            final PilotRepository pilotRepository,
            final DomainUserRepository domainUserRepository
    ) {
        this.pilotRepository = pilotRepository;
        this.domainUserRepository = domainUserRepository;
    }

    public List<Pilot> listRoster(final String authenticatedUserEmail) {

        if (authenticatedUserEmail == null || authenticatedUserEmail.isBlank()) {
            throw new IllegalArgumentException("User email cannot be null or blank");
        }

        if (!domainUserRepository.hasValidSecurityClearanceForUserEmail(authenticatedUserEmail)) {
            throw new IllegalStateException("Invalid security clearance");
        }

        final String companyName =
                domainUserRepository.airTransportCompanyNameForUserEmail(authenticatedUserEmail)
                        .orElseThrow(() ->
                                new IllegalStateException("No company associated with user"));

        final List<Pilot> pilots =
                pilotRepository.findByCompanyName(companyName);

        return (pilots == null) ? List.of() : pilots;
    }
}