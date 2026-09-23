package eapli.aicontrol.fleetmanagement.application;

import eapli.aicontrol.fleetmanagement.domain.FleetAircraft;
import eapli.aicontrol.fleetmanagement.repositories.FleetAircraftRepository;
import eapli.aicontrol.usermanagement.repositories.DomainUserRepository;

import java.util.List;
import java.util.Objects;

public class ListFleetService {

    private final FleetAircraftRepository fleetRepository;
    private final DomainUserRepository domainUsers;

    public ListFleetService(final FleetAircraftRepository fleetRepository, final DomainUserRepository domainUsers) {
        this.fleetRepository = Objects.requireNonNull(fleetRepository);
        this.domainUsers = Objects.requireNonNull(domainUsers);
    }

    public List<FleetAircraft> listMyFleet(final String collaboratorEmail) {
        final String company = requireCompanyScope(collaboratorEmail);
        return fleetRepository.listByCompany(company);
    }

    public List<FleetAircraft> listMyFleetByModel(final String collaboratorEmail, final String modelName) {
        final String company = requireCompanyScope(collaboratorEmail);
        return fleetRepository.listByCompanyAndModel(company, modelName);
    }

    public List<FleetAircraft> listMyFleetByMaker(final String collaboratorEmail, final String manufacturerName) {
        final String company = requireCompanyScope(collaboratorEmail);
        return fleetRepository.listByCompanyAndMaker(company, manufacturerName);
    }

    public List<FleetAircraft> listMyFleetByCapacity(final String collaboratorEmail, final int capacity) {
        final String company = requireCompanyScope(collaboratorEmail);
        return fleetRepository.listByCompanyAndCapacity(company, capacity);
    }

    public List<FleetAircraft> listMyFleetByAgeYears(final String collaboratorEmail, final int ageYears) {
        final String company = requireCompanyScope(collaboratorEmail);
        return fleetRepository.listByCompanyAndAgeYears(company, ageYears);
    }

    private String requireCompanyScope(final String collaboratorEmail) {
        if (collaboratorEmail == null || collaboratorEmail.isBlank()) {
            throw new IllegalArgumentException("collaborator email is required");
        }
        return domainUsers.airTransportCompanyNameForUserEmail(collaboratorEmail.trim())
                .orElseThrow(() -> new IllegalStateException("No air transport company scope for user"));
    }
}
