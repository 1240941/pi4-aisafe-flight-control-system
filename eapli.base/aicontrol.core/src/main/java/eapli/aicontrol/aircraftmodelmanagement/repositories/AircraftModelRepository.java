package eapli.aicontrol.aircraftmodelmanagement.repositories;

import eapli.aicontrol.aircraftmodelmanagement.domain.AircraftModel;

import java.util.Optional;

public interface AircraftModelRepository {
    Optional<AircraftModel> ofIdentity(String modelName);

    AircraftModel save(AircraftModel aircraftModel);
}
