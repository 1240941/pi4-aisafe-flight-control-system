package eapli.aicontrol.aircraftmodelmanagement.application;

import eapli.aicontrol.aircraftmodelmanagement.domain.AircraftModel;
import eapli.aicontrol.aircraftmodelmanagement.domain.AircraftType;
import eapli.aicontrol.aircraftmodelmanagement.domain.CertifiedEngineReference;
import eapli.aicontrol.aircraftmodelmanagement.repositories.AircraftModelRepository;
import eapli.aicontrol.enginemodelmanagement.application.EngineModelRepositoryProvider;
import eapli.aicontrol.enginemodelmanagement.repositories.EngineModelRepository;
import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.util.List;

@UseCaseController
public class RegisterAircraftModelController {
    private final AuthorizationService authz = AuthzRegistry.authorizationService();
    private final RegisterAircraftModelService service;

    public RegisterAircraftModelController() {
        this(AircraftModelRepositoryProvider.get(), EngineModelRepositoryProvider.get());
    }

    RegisterAircraftModelController(final AircraftModelRepository aircraftRepo,
                                    final EngineModelRepository engineRepo) {
        this.service = new RegisterAircraftModelService(aircraftRepo, engineRepo);
    }

    public AircraftModel registerAircraftModel(final String name, final String manufacturerName,
                                               final AircraftType type,
                                               final int maxPassengerSeats, final double maxFuelCapacity,
                                               final double maxRange,
                                               final double operatingEmptyWeight, final double maxTakeoffWeight,
                                               final double maxLandingWeight,
                                               final double liftCoefficient, final double dragCoefficient,
                                               final double wingArea,
                                               final double serviceCeiling, final double cruiseSpeed,
                                               final List<CertifiedEngineReference> certifiedEngines) {
        authz.ensureAuthenticatedUserHasAnyOf(AiControlRoles.BACKOFFICE_OPERATOR);
        return service.registerAircraftModel(name, manufacturerName, type, maxPassengerSeats, maxFuelCapacity,
                maxRange, operatingEmptyWeight, maxTakeoffWeight, maxLandingWeight, liftCoefficient, dragCoefficient,
                wingArea, serviceCeiling, cruiseSpeed, certifiedEngines);
    }
}
