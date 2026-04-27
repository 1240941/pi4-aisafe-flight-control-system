package eapli.aicontrol.enginemodelmanagement.repositories;

import eapli.aicontrol.enginemodelmanagement.domain.EngineModel;

public interface EngineModelRepository {
    boolean existsByNameAndManufacturer(String name, String manufacturerName);

    EngineModel save(EngineModel engineModel);

    Iterable<EngineModel> findAll();
}
