package eapli.aicontrol.aircontrolareamanagement.application;

import eapli.aicontrol.aircontrolareamanagement.domain.AirControlArea;
import eapli.aicontrol.aircontrolareamanagement.repositories.AirControlAreaRepository;
import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

@UseCaseController
public class RegisterAirControlAreaController {

    private final AuthorizationService authz;
    private final RegisterAirControlAreaService service;

    public RegisterAirControlAreaController() {
        this(
                AuthzRegistry.authorizationService(),
                AirControlAreaRepositoryProvider.get()
        );
    }

    RegisterAirControlAreaController(
            final AuthorizationService authz,
            final AirControlAreaRepository repository) {

        this.authz = authz;
        this.service = new RegisterAirControlAreaService(repository);
    }

    /**
     * Registers an air control area. The corners are expressed as
     * (south-west latitude, south-west longitude, north-east latitude, north-east longitude).
     */
    public AirControlArea registerAirControlArea(
            final String areaCode,
            final double minFuelAtArrival,
            final double southWestLatitude, final double southWestLongitude,
            final double northEastLatitude, final double northEastLongitude) {

        authz.ensureAuthenticatedUserHasAnyOf(
                AiControlRoles.BACKOFFICE_OPERATOR);

        return service.registerAirControlArea(
                areaCode,
                minFuelAtArrival,
                southWestLatitude, southWestLongitude,
                northEastLatitude, northEastLongitude
        );
    }
}
