package eapli.aicontrol.app.backoffice.console.infrastructure.bootstrap;

import eapli.aicontrol.enginemodelmanagement.application.RegisterEngineModelService;
import eapli.aicontrol.enginemodelmanagement.application.EngineModelRepositoryProvider;
import eapli.aicontrol.enginemodelmanagement.domain.EngineType;
import eapli.aicontrol.enginemodelmanagement.repositories.EngineModelRepository;

public class EngineModelBootstrapper {
    private final EngineModelRepository repository = EngineModelRepositoryProvider.get();
    private final RegisterEngineModelService service = new RegisterEngineModelService(repository);

    public boolean execute() {
        try {
            service.registerEngineModel("CFM56-7B", "CFM International", EngineType.TURBOFAN,
                    121.4, "Jet A-1", 0.86);
            service.registerEngineModel("PT6A-34", "Pratt & Whitney", EngineType.TURBOPROP,
                    560.0, "Jet A", 0.78);
            return true;
        } catch (final IllegalArgumentException ex) {
            return true;
        } catch (final Exception ex) {
            return false;
        }
    }
}
