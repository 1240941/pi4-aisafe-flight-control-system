package eapli.aicontrol.flightplanmanagement.application;

import eapli.aicontrol.fleetmanagement.repositories.FleetAircraftRepository;
import eapli.aicontrol.flightplanmanagement.domain.FlightPlan;
import eapli.aicontrol.flightplanmanagement.domain.PlanStatus;
import eapli.aicontrol.flightplanmanagement.domain.PlanTestStatus;
import eapli.aicontrol.flightplanmanagement.repositories.FlightPlanRepository;
import eapli.aicontrol.flightroutemanagement.domain.FlightRoute;
import eapli.aicontrol.flightroutemanagement.repositories.FlightRouteRepository;
import eapli.aicontrol.usermanagement.domain.Pilot;
import eapli.aicontrol.usermanagement.domain.PilotStatus;
import eapli.aicontrol.usermanagement.repositories.DomainUserRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class RegisterFlightPlanService {

    private final FlightPlanRepository flightPlanRepository;
    private final FlightRouteRepository flightRouteRepository;
    private final FleetAircraftRepository fleetAircraftRepository;
    private final DomainUserRepository domainUserRepository;

    public RegisterFlightPlanService(
            final FlightPlanRepository flightPlanRepository,
            final FlightRouteRepository flightRouteRepository,
            final FleetAircraftRepository fleetAircraftRepository,
            final DomainUserRepository domainUserRepository) {
        this.flightPlanRepository = Objects.requireNonNull(flightPlanRepository);
        this.flightRouteRepository = Objects.requireNonNull(flightRouteRepository);
        this.fleetAircraftRepository = Objects.requireNonNull(fleetAircraftRepository);
        this.domainUserRepository = Objects.requireNonNull(domainUserRepository);
    }

    public FlightPlan registerFlightPlan(
            final String routeName,
            final String flightDesignator,
            final String aircraftRegistration,
            final LocalDateTime departureDateTime,
            final double fuelLoad,
            final String assignedPilotEmail) {
        return registerFlightPlan(
                routeName, flightDesignator, aircraftRegistration, departureDateTime, fuelLoad,
                assignedPilotEmail, null);
    }

    public FlightPlan registerFlightPlan(
            final String routeName,
            final String flightDesignator,
            final String aircraftRegistration,
            final LocalDateTime departureDateTime,
            final double fuelLoad,
            final String assignedPilotEmail,
            final String dslContent) {

        final String normalizedRoute = normalizeRouteName(routeName);
        final String normalizedDesignator = requireNonBlank(flightDesignator, "flight designator");
        final String normalizedRegistration = requireNonBlank(aircraftRegistration, "aircraft registration");
        final String normalizedPilotEmail = requireNonBlank(assignedPilotEmail, "assigned pilot email");

        if (departureDateTime == null) {
            throw new IllegalArgumentException("departure date/time must not be null");
        }

        final FlightRoute route = flightRouteRepository.findByRouteName(normalizedRoute)
                .orElseThrow(() -> new IllegalArgumentException("flight route not found"));
        if (!route.isAvailableForDepartureOn(departureDateTime.toLocalDate())) {
            throw new IllegalArgumentException("flight route is not available for departure on that date");
        }

        if (fleetAircraftRepository.findByRegistrationAndCompany(normalizedRegistration, route.companyName())
                .isEmpty()) {
            throw new IllegalArgumentException("aircraft not found for route company");
        }

        final Pilot pilot = domainUserRepository.findPilotByEmail(normalizedPilotEmail)
                .orElseThrow(() -> new IllegalArgumentException("assigned pilot not found"));
        if (pilot.pilotStatus() != PilotStatus.ACTIVE) {
            throw new IllegalArgumentException("assigned pilot is not active");
        }
        if (!pilot.companyName().equalsIgnoreCase(route.companyName())) {
            throw new IllegalArgumentException("assigned pilot does not belong to route company");
        }

        if (flightPlanRepository.existsByFlightDesignator(normalizedDesignator)
                || flightPlanRepository.existsByFlightId(normalizedDesignator)) {
            throw new IllegalArgumentException("flight plan designator already exists");
        }

        final FlightPlan plan = new FlightPlan(
                normalizedDesignator,
                normalizedRoute,
                normalizedRegistration,
                departureDateTime,
                fuelLoad,
                normalizedPilotEmail,
                dslContent,
                PlanStatus.DRAFT,
                PlanTestStatus.NOT_TESTED,
                List.of());

        return flightPlanRepository.saveRegistered(plan);
    }

    private static String normalizeRouteName(final String routeName) {
        if (routeName == null || routeName.isBlank()) {
            throw new IllegalArgumentException("route name must not be blank");
        }
        return routeName.trim().toUpperCase(Locale.ROOT);
    }

    private static String requireNonBlank(final String value, final String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value.trim();
    }
}
