package eapli.aicontrol.aircraftmodelmanagement.repositories;

import eapli.aicontrol.aircraftmodelmanagement.domain.AircraftModel;

import java.util.Optional;

public interface AircraftModelRepository {

    /**
     * Looks up an aircraft model by model name only. Fails if more than one manufacturer shares the same name.
     * Prefer {@link #findByNameAndManufacturer(String, String)} for US055.
     */
    Optional<AircraftModel> ofIdentity(String modelName);

    Optional<AircraftModel> findByNameAndManufacturer(String modelName, String manufacturerName);

    AircraftModel save(AircraftModel aircraftModel);
}
