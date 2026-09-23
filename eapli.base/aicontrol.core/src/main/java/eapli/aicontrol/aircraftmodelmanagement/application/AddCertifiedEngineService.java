package eapli.aicontrol.aircraftmodelmanagement.application;

import eapli.aicontrol.aircraftmodelmanagement.domain.AircraftModel;
import eapli.aicontrol.aircraftmodelmanagement.domain.EngineCompatibilityPolicy;
import eapli.aicontrol.aircraftmodelmanagement.repositories.AircraftModelRepository;
import eapli.aicontrol.enginemodelmanagement.domain.EngineModel;
import eapli.aicontrol.enginemodelmanagement.repositories.EngineModelRepository;

public class AddCertifiedEngineService {
    private final AircraftModelRepository aircraftRepo;
    private final EngineModelRepository engineRepo;
    private final EngineCompatibilityPolicy compatibilityPolicy;

    public AddCertifiedEngineService(final AircraftModelRepository aircraftRepo,
                                     final EngineModelRepository engineRepo,
                                     final EngineCompatibilityPolicy compatibilityPolicy) {
        this.aircraftRepo = aircraftRepo;
        this.engineRepo = engineRepo;
        this.compatibilityPolicy = compatibilityPolicy;
    }

    public void addCertifiedEngine(final String aircraftModelName, final String aircraftManufacturerName,
                                   final String engineModelName, final String engineManufacturerName) {
        final AircraftModel aircraftModel = aircraftRepo.findByNameAndManufacturer(aircraftModelName,
                        aircraftManufacturerName)
                .orElseThrow(() -> new IllegalArgumentException("aircraft model not found"));
        final EngineModel engineModel = engineRepo.findByNameAndManufacturer(engineModelName, engineManufacturerName)
                .orElseThrow(() -> new IllegalArgumentException("engine model not found"));

        if (!compatibilityPolicy.isCompatible(aircraftModel.type(), engineModel.type())) {
            throw new IllegalArgumentException("incompatible engine type for aircraft model");
        }

        aircraftModel.addCertifiedEngine(engineModel.name(), engineModel.manufacturerName());
        aircraftRepo.save(aircraftModel);
    }

    /**
     * Legacy entry point: resolves the aircraft by model name only and the engine by first match on name.
     * Prefer {@link #addCertifiedEngine(String, String, String, String)} for US055.
     */
    public void addCertifiedEngine(final String aircraftModelName, final String engineModelName) {
        final AircraftModel aircraftModel = aircraftRepo.ofIdentity(aircraftModelName)
                .orElseThrow(() -> new IllegalArgumentException("aircraft model not found"));
        final EngineModel engineModel = findEngineByName(engineModelName);

        if (!compatibilityPolicy.isCompatible(aircraftModel.type(), engineModel.type())) {
            throw new IllegalArgumentException("incompatible engine type for aircraft model");
        }

        aircraftModel.addCertifiedEngine(engineModel.name(), engineModel.manufacturerName());
        aircraftRepo.save(aircraftModel);
    }

    private EngineModel findEngineByName(final String engineModelName) {
        if (engineModelName == null || engineModelName.trim().isEmpty()) {
            throw new IllegalArgumentException("engine model name must not be blank");
        }
        for (final EngineModel engineModel : engineRepo.findAll()) {
            if (engineModel.name().equals(engineModelName.trim())) {
                return engineModel;
            }
        }
        throw new IllegalArgumentException("engine model not found");
    }
}
