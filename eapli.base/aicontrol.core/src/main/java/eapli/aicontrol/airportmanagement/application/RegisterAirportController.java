package eapli.aicontrol.airportmanagement.application;

import eapli.aicontrol.airportmanagement.domain.Airport;
import eapli.aicontrol.airportmanagement.domain.AirportCoordinates;
import eapli.aicontrol.airportmanagement.repositories.AirControlAreaRepository;
import eapli.aicontrol.airportmanagement.repositories.AirportRepository;
import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

@UseCaseController
public class RegisterAirportController {
    private AuthorizationService authz = AuthzRegistry.authorizationService();
    private final RegisterAirportService service;

    public RegisterAirportController() {
        this(new H2AirportRepository(), new H2AirControlAreaRepository());
    }

    RegisterAirportController(final AirportRepository airportRepository,
                              final AirControlAreaRepository airControlAreaRepository) {
        this.service = new RegisterAirportService(airportRepository, airControlAreaRepository);
    }

    public Airport registerAirport(final String name, final String town, final String iataCode, final String icaoCode,
                                   final double latitude, final double longitude, final double altitude,
                                   final String airControlAreaId, final String countryId) {
        authz.ensureAuthenticatedUserHasAnyOf(AiControlRoles.BACKOFFICE_OPERATOR);
        final AirportCoordinates coordinates = new AirportCoordinates(latitude, longitude);
        return service.registerAirport(name, town, iataCode, icaoCode, coordinates, altitude, airControlAreaId, countryId);
    }

    public Airport registerAirport(final String name, final String town, final String iataCode, final String icaoCode,
                                   final double latitude, final double longitude, final double altitude,
                                   final String airControlAreaId) {
        return registerAirport(name, town, iataCode, icaoCode, latitude, longitude, altitude, airControlAreaId, "N/A");
    }
}
