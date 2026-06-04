package eapli.aicontrol.flightroutemanagement.application;

import eapli.aicontrol.flightplanmanagement.repositories.FlightPlanRepository;
import eapli.aicontrol.flightroutemanagement.domain.FlightRoute;
import eapli.aicontrol.flightroutemanagement.repositories.FlightRouteRepository;
import eapli.aicontrol.usermanagement.repositories.DomainUserRepository;

import java.time.LocalDate;
import java.util.Locale;
import java.util.Objects;

public class DeactivateFlightRouteService {

    private final FlightRouteRepository flightRouteRepository;
    private final FlightPlanRepository flightPlanRepository;
    private final DomainUserRepository domainUsers;

    public DeactivateFlightRouteService(final FlightRouteRepository flightRouteRepository,
                                        final FlightPlanRepository flightPlanRepository,
                                        final DomainUserRepository domainUsers) {
        this.flightRouteRepository = Objects.requireNonNull(flightRouteRepository);
        this.flightPlanRepository = Objects.requireNonNull(flightPlanRepository);
        this.domainUsers = Objects.requireNonNull(domainUsers);
    }

    public FlightRoute deactivateRouteForMyCompany(final String routeName,
                                                   final LocalDate effectiveFrom,
                                                   final String collaboratorEmail) {
        if (collaboratorEmail == null || collaboratorEmail.isBlank()) {
            throw new IllegalArgumentException("collaborator email is required");
        }
        if (!domainUsers.hasValidSecurityClearanceForUserEmail(collaboratorEmail.trim())) {
            throw new IllegalArgumentException("active security clearance is required");
        }
        final String companyName = requireCompanyScope(collaboratorEmail);
        final String normalizedRouteName = requireRouteName(routeName);
        if (effectiveFrom == null) {
            throw new IllegalArgumentException("deactivation date is required");
        }

        final FlightRoute route = flightRouteRepository.findByRouteName(normalizedRouteName)
                .orElseThrow(() -> new IllegalArgumentException("flight route not found"));
        if (!route.companyName().equalsIgnoreCase(companyName)) {
            throw new IllegalArgumentException("flight route does not belong to your company");
        }
        if (flightPlanRepository.existsRegisteredDepartureStrictlyAfter(normalizedRouteName, effectiveFrom)) {
            throw new IllegalArgumentException("planned flights exist after the deactivation date");
        }

        route.scheduleDeactivation(effectiveFrom);
        return flightRouteRepository.save(route);
    }

    private static String requireRouteName(final String routeName) {
        if (routeName == null || routeName.isBlank()) {
            throw new IllegalArgumentException("route name is required");
        }
        return routeName.trim().toUpperCase(Locale.ROOT);
    }

    private String requireCompanyScope(final String collaboratorEmail) {
        return domainUsers.airTransportCompanyNameForUserEmail(collaboratorEmail.trim())
                .orElseThrow(() -> new IllegalStateException("No air transport company scope for user"));
    }
}
