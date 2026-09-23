package eapli.aicontrol.app.backoffice.console.infrastructure.bootstrap;

import eapli.aicontrol.aircraftmodelmanagement.application.AircraftModelRepositoryProvider;
import eapli.aicontrol.aircraftmodelmanagement.application.RegisterAircraftModelService;
import eapli.aicontrol.aircraftmodelmanagement.domain.AircraftType;
import eapli.aicontrol.aircraftmodelmanagement.domain.CertifiedEngineReference;
import eapli.aicontrol.aircraftmodelmanagement.repositories.AircraftModelRepository;
import eapli.aicontrol.enginemodelmanagement.application.EngineModelRepositoryProvider;
import eapli.aicontrol.enginemodelmanagement.repositories.EngineModelRepository;

import java.util.List;

/**
 * Seeds a sample aircraft model after engine models exist (same pattern as {@link EngineModelBootstrapper}).
 */
public class AircraftModelBootstrapper {
    private final AircraftModelRepository aircraftRepository = AircraftModelRepositoryProvider.get();
    private final EngineModelRepository engineRepository = EngineModelRepositoryProvider.get();
    private final RegisterAircraftModelService service = new RegisterAircraftModelService(aircraftRepository,
            engineRepository);

    public boolean execute() {
        try {
            service.registerAircraftModel("737-800", "Boeing", AircraftType.PASSENGER,
                    189, 26_020.0, 5_765.0, 41_413.0, 79_015.0, 66_361.0,
                    0.78, 0.03, 124.6, 12_500.0, 850.0,
                    List.of(new CertifiedEngineReference("CFM56-7B", "CFM International")));
            return true;
        } catch (final IllegalArgumentException ex) {
            return true;
        } catch (final Exception ex) {
            return false;
        }
    }
}
