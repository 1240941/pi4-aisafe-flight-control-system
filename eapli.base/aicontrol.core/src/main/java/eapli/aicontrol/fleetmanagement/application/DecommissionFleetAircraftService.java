package eapli.aicontrol.fleetmanagement.application;

import eapli.aicontrol.fleetmanagement.domain.FleetAircraft;
import eapli.aicontrol.fleetmanagement.domain.OperationalStatus;
import eapli.aicontrol.fleetmanagement.repositories.FleetAircraftRepository;
import eapli.aicontrol.usermanagement.repositories.DomainUserRepository;

import java.util.Objects;

public class DecommissionFleetAircraftService {

    private final FleetAircraftRepository fleetRepository;
    private final DomainUserRepository domainUsers;

    public DecommissionFleetAircraftService(final FleetAircraftRepository fleetRepository, final DomainUserRepository domainUsers) {
        this.fleetRepository = Objects.requireNonNull(fleetRepository);
        this.domainUsers = Objects.requireNonNull(domainUsers);
    }

    public FleetAircraft decommissionMyCompanyAircraft(final String collaboratorEmail, final String registration) {
        if (registration == null || registration.isBlank()) {
            throw new IllegalArgumentException("aircraft registration is required");
        }

        final String company = requireCompanyScope(collaboratorEmail);
        final String normalizedRegistration = registration.trim();
        final FleetAircraft aircraft = fleetRepository.findByRegistrationAndCompany(normalizedRegistration, company)
                .orElseThrow(() -> new IllegalArgumentException("Aircraft not found in collaborator company fleet"));

        if (aircraft.operationalStatus() == OperationalStatus.RETIRED) {
            throw new IllegalStateException("Aircraft is already retired");
        }

        if (fleetRepository.hasPendingFlightsFor(normalizedRegistration, company)) {
            throw new IllegalStateException("Cannot decommission aircraft with pending flights");
        }

        aircraft.decommission();
        fleetRepository.save(aircraft);
        return aircraft;
    }

    private String requireCompanyScope(final String collaboratorEmail) {
        if (collaboratorEmail == null || collaboratorEmail.isBlank()) {
            throw new IllegalArgumentException("collaborator email is required");
        }
        return domainUsers.airTransportCompanyNameForUserEmail(collaboratorEmail.trim())
                .orElseThrow(() -> new IllegalStateException("No air transport company scope for user"));
    }
}
