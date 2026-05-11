package eapli.aicontrol.airportmanagement.application;

import eapli.aicontrol.aircontrolareamanagement.application.AirControlAreaRepositoryProvider;
import eapli.aicontrol.aircontrolareamanagement.repositories.AirControlAreaRepository;
import eapli.aicontrol.airportmanagement.domain.Airport;
import eapli.aicontrol.airportmanagement.domain.AirportCoordinates;
import eapli.aicontrol.airportmanagement.repositories.AirportRepository;
import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

@UseCaseController
public class RegisterAirportController {

    private final AuthorizationService authz;
    private final RegisterAirportService service;

    /**
     * Default constructor used in production.
     */
    public RegisterAirportController() {
        this(
                AuthzRegistry.authorizationService(),
                AirportRepositoryProvider.get(),
                AirControlAreaRepositoryProvider.get()
        );
    }

    /**
     * Testable / injectable constructor for unit tests.
     *
     * @param authz                Authorization service
     * @param airportRepository    Airport repository
     * @param airControlAreaRepository AirControlArea repository
     */
    public RegisterAirportController(
            final AuthorizationService authz,
            final AirportRepository airportRepository,
            final AirControlAreaRepository airControlAreaRepository) {

        this.authz = authz;
        this.service = new RegisterAirportService(
                airportRepository,
                airControlAreaRepository
        );
    }

    /**
     * Register an airport with a country ID.
     */
    public Airport registerAirport(
            final String name,
            final String town,
            final String iataCode,
            final String icaoCode,
            final double latitude,
            final double longitude,
            final double altitude,
            final String airControlAreaId,
            final String countryId) {

        authz.ensureAuthenticatedUserHasAnyOf(AiControlRoles.BACKOFFICE_OPERATOR);

        final AirportCoordinates coordinates = new AirportCoordinates(latitude, longitude);

        return service.registerAirport(
                name,
                town,
                iataCode,
                icaoCode,
                coordinates,
                altitude,
                airControlAreaId,
                countryId
        );
    }

    /**
     * Register an airport without specifying a country ID.
     * Defaults to "N/A".
     */
    public Airport registerAirport(
            final String name,
            final String town,
            final String iataCode,
            final String icaoCode,
            final double latitude,
            final double longitude,
            final double altitude,
            final String airControlAreaId) {

        return registerAirport(
                name,
                town,
                iataCode,
                icaoCode,
                latitude,
                longitude,
                altitude,
                airControlAreaId,
                "N/A"
        );
    }
}