package eapli.aicontrol.enginemodelmanagement.application;

import eapli.aicontrol.enginemodelmanagement.domain.EngineModel;
import eapli.aicontrol.enginemodelmanagement.domain.EngineType;
import eapli.aicontrol.enginemodelmanagement.repositories.EngineModelRepository;

public class RegisterEngineModelService {
    private final EngineModelRepository repository;

    public RegisterEngineModelService(final EngineModelRepository repository) {
        this.repository = repository;
    }

    public EngineModel registerEngineModel(final String name, final String manufacturerName,
                                           final EngineType type, final double power,
                                           final String fuel, final double efficiency) {
        if (repository.existsByNameAndManufacturer(name, manufacturerName)) {
            throw new IllegalArgumentException("Engine model already exists for this manufacturer");
        }
        final EngineModel engineModel = new EngineModel(name, manufacturerName, type, power, fuel, efficiency);
        return repository.save(engineModel);
    }
}
