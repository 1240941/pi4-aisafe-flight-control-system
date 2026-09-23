package eapli.aicontrol.flightroutemanagement.application;

import eapli.aicontrol.airportmanagement.repositories.AirportRepository;
import eapli.aicontrol.flightroutemanagement.domain.FlightRoute;
import eapli.aicontrol.flightroutemanagement.repositories.FlightRouteRepository;
import eapli.aicontrol.usermanagement.repositories.DomainUserRepository;

import java.util.Locale;
import java.util.Objects;

/**
 * US073 — create a flight route for the authenticated collaborator's company.
 */
public class CreateFlightRouteService {

    private final FlightRouteRepository flightRouteRepository;
    private final AirportRepository airportRepository;
    private final DomainUserRepository domainUsers;

    public CreateFlightRouteService(final FlightRouteRepository flightRouteRepository,
                                    final AirportRepository airportRepository,
                                    final DomainUserRepository domainUsers) {
        this.flightRouteRepository = Objects.requireNonNull(flightRouteRepository);
        this.airportRepository = Objects.requireNonNull(airportRepository);
        this.domainUsers = Objects.requireNonNull(domainUsers);
    }

    public FlightRoute createFlightRoute(final String routeName,
                                         final String departureIata, final String departureIcao,
                                         final String arrivalIata, final String arrivalIcao,
                                         final String collaboratorEmail) {
        if (collaboratorEmail == null || collaboratorEmail.isBlank()) {
            throw new IllegalArgumentException("collaborator email is required");
        }
        final String companyName = requireCompanyScope(collaboratorEmail);
        final String normalizedRouteName = requireRouteName(routeName);

        if (flightRouteRepository.existsByRouteName(normalizedRouteName)) {
            throw new IllegalArgumentException("Route name is already in use");
        }

        final String depIata = requireAirportCode(departureIata, 3, "departureIata");
        final String depIcao = requireAirportCode(departureIcao, 4, "departureIcao");
        final String arrIata = requireAirportCode(arrivalIata, 3, "arrivalIata");
        final String arrIcao = requireAirportCode(arrivalIcao, 4, "arrivalIcao");

        if (!airportRepository.existsByIataCodeAndIcaoCode(depIata, depIcao)) {
            throw new IllegalArgumentException("Departure airport not found");
        }
        if (!airportRepository.existsByIataCodeAndIcaoCode(arrIata, arrIcao)) {
            throw new IllegalArgumentException("Arrival airport not found");
        }

        final FlightRoute route = new FlightRoute(normalizedRouteName, companyName,
                depIata, depIcao, arrIata, arrIcao);
        route.validate();
        return flightRouteRepository.save(route);
    }

    private static String requireRouteName(final String routeName) {
        if (routeName == null || routeName.isBlank()) {
            throw new IllegalArgumentException("route name is required");
        }
        return routeName.trim().toUpperCase(Locale.ROOT);
    }

    private static String requireAirportCode(final String code, final int size, final String field) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException(field + " is required");
        }
        final String normalized = code.trim().toUpperCase(Locale.ROOT);
        if (normalized.length() != size) {
            throw new IllegalArgumentException(field + " must have " + size + " characters");
        }
        return normalized;
    }

    private String requireCompanyScope(final String collaboratorEmail) {
        return domainUsers.airTransportCompanyNameForUserEmail(collaboratorEmail.trim())
                .orElseThrow(() -> new IllegalStateException("No air transport company scope for user"));
    }
}
