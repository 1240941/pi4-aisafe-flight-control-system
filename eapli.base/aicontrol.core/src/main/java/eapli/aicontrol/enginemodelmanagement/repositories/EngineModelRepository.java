package eapli.aicontrol.enginemodelmanagement.repositories;

import eapli.aicontrol.enginemodelmanagement.domain.EngineModel;

import java.util.Optional;

public interface EngineModelRepository {
    Optional<EngineModel> findByNameAndManufacturer(String name, String manufacturerName);

    boolean existsByNameAndManufacturer(String name, String manufacturerName);

    EngineModel save(EngineModel engineModel);

    Iterable<EngineModel> findAll();
}
