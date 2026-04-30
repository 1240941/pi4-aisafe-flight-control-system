package eapli.aicontrol.enginemodelmanagement.application;

import eapli.aicontrol.enginemodelmanagement.domain.EngineModel;
import eapli.aicontrol.enginemodelmanagement.domain.EngineType;
import eapli.aicontrol.enginemodelmanagement.repositories.EngineModelRepository;
import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

@UseCaseController
public class RegisterEngineModelController {
    private final AuthorizationService authz = AuthzRegistry.authorizationService();
    private final RegisterEngineModelService service;

    public RegisterEngineModelController() {
        this(EngineModelRepositoryProvider.get());
    }

    RegisterEngineModelController(final EngineModelRepository repository) {
        this.service = new RegisterEngineModelService(repository);
    }

    public EngineModel registerEngineModel(final String name, final String manufacturerName,
                                           final EngineType type, final double power,
                                           final String fuel, final double efficiency) {
        authz.ensureAuthenticatedUserHasAnyOf(AiControlRoles.BACKOFFICE_OPERATOR);
        return service.registerEngineModel(name, manufacturerName, type, power, fuel, efficiency);
    }
}
