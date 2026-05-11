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

    public AirControlArea registerAirControlArea(
            final String areaCode,
            final double minFuelAtArrival,
            final double lat1, final double lon1,
            final double lat2, final double lon2) {

        authz.ensureAuthenticatedUserHasAnyOf(
                AiControlRoles.BACKOFFICE_OPERATOR);

        return service.registerAirControlArea(
                areaCode,
                minFuelAtArrival,
                lat1, lon1,
                lat2, lon2
        );
    }
}