package eapli.aicontrol.aircraftmodelmanagement.application;

import eapli.aicontrol.aircraftmodelmanagement.domain.EngineCompatibilityPolicy;
import eapli.aicontrol.aircraftmodelmanagement.repositories.AircraftModelRepository;
import eapli.aicontrol.enginemodelmanagement.repositories.EngineModelRepository;
import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

@UseCaseController
public class AddCertifiedEngineController {
    private AuthorizationService authz = AuthzRegistry.authorizationService();
    private final AddCertifiedEngineService service;

    public AddCertifiedEngineController(final AircraftModelRepository aircraftRepo,
                                        final EngineModelRepository engineRepo) {
        this.service = new AddCertifiedEngineService(aircraftRepo, engineRepo, new EngineCompatibilityPolicy());
    }

    public void addCertifiedEngine(final String aircraftModelName, final String aircraftManufacturerName,
                                   final String engineModelName, final String engineManufacturerName) {
        authz.ensureAuthenticatedUserHasAnyOf(AiControlRoles.BACKOFFICE_OPERATOR);
        service.addCertifiedEngine(aircraftModelName, aircraftManufacturerName, engineModelName, engineManufacturerName);
    }

    /**
     * Legacy API (model name + engine name only). Prefer the four-argument overload for US055.
     */
    public void addCertifiedEngine(final String aircraftModelName, final String engineModelName) {
        authz.ensureAuthenticatedUserHasAnyOf(AiControlRoles.BACKOFFICE_OPERATOR);
        service.addCertifiedEngine(aircraftModelName, engineModelName);
    }
}
