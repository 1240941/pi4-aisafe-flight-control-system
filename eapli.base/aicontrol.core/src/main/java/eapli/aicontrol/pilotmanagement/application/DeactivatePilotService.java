package eapli.aicontrol.pilotmanagement.application;

import eapli.aicontrol.flightplanmanagement.repositories.FlightPlanRepository;
import eapli.aicontrol.pilotmanagement.domain.Pilot;
import eapli.aicontrol.pilotmanagement.domain.PilotStatus;
import eapli.aicontrol.pilotmanagement.repositories.PilotRepository;
import eapli.aicontrol.usermanagement.domain.UserEmail;
import eapli.aicontrol.usermanagement.repositories.DomainUserRepository;

import java.util.Locale;
import java.util.Objects;

/**
 * US077 — deactivate a pilot in the authenticated collaborator's company roster.
 */
public class DeactivatePilotService {

    private final PilotRepository pilotRepository;
    private final FlightPlanRepository flightPlanRepository;
    private final DomainUserRepository domainUsers;

    public DeactivatePilotService(final PilotRepository pilotRepository,
                                  final FlightPlanRepository flightPlanRepository,
                                  final DomainUserRepository domainUsers) {
        this.pilotRepository = Objects.requireNonNull(pilotRepository);
        this.flightPlanRepository = Objects.requireNonNull(flightPlanRepository);
        this.domainUsers = Objects.requireNonNull(domainUsers);
    }

    public Pilot deactivatePilot(final String pilotEmail, final String collaboratorEmail) {
        if (collaboratorEmail == null || collaboratorEmail.isBlank()) {
            throw new IllegalArgumentException("collaborator email is required");
        }
        final String normalizedPilotEmail = requirePilotEmail(pilotEmail);
        final String companyName = requireCompanyScope(collaboratorEmail);

        final Pilot pilot = pilotRepository.findByEmail(new UserEmail(normalizedPilotEmail))
                .orElseThrow(() -> new IllegalArgumentException("pilot not found"));

        if (!pilot.companyName().equalsIgnoreCase(companyName)) {
            throw new IllegalArgumentException("pilot does not belong to company roster");
        }
        if (pilot.pilotStatus() != PilotStatus.ACTIVE) {
            throw new IllegalArgumentException("pilot is not active");
        }
        if (flightPlanRepository.existsAssignedToPilotEmail(normalizedPilotEmail)) {
            throw new IllegalArgumentException("pilot has assigned flight plans");
        }

        pilot.deactivate();
        return pilotRepository.update(pilot);
    }

    private String requireCompanyScope(final String collaboratorEmail) {
        return domainUsers.airTransportCompanyNameForUserEmail(collaboratorEmail.trim())
                .orElseThrow(() -> new IllegalStateException("No air transport company scope for user"));
    }

    private static String requirePilotEmail(final String pilotEmail) {
        if (pilotEmail == null || pilotEmail.isBlank()) {
            throw new IllegalArgumentException("pilot email is required");
        }
        return pilotEmail.trim().toLowerCase(Locale.ROOT);
    }
}
