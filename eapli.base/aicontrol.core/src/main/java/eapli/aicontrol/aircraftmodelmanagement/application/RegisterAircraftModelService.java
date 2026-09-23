package eapli.aicontrol.aircraftmodelmanagement.application;

import eapli.aicontrol.aircraftmodelmanagement.domain.AircraftModel;
import eapli.aicontrol.aircraftmodelmanagement.domain.AircraftType;
import eapli.aicontrol.aircraftmodelmanagement.domain.CertifiedEngineReference;
import eapli.aicontrol.aircraftmodelmanagement.repositories.AircraftModelRepository;
import eapli.aicontrol.enginemodelmanagement.domain.EngineModel;
import eapli.aicontrol.enginemodelmanagement.domain.EngineType;
import eapli.aicontrol.enginemodelmanagement.repositories.EngineModelRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class RegisterAircraftModelService {
    private final AircraftModelRepository aircraftModelRepository;
    private final EngineModelRepository engineModelRepository;

    public RegisterAircraftModelService(final AircraftModelRepository aircraftModelRepository,
                                        final EngineModelRepository engineModelRepository) {
        this.aircraftModelRepository = Objects.requireNonNull(aircraftModelRepository);
        this.engineModelRepository = Objects.requireNonNull(engineModelRepository);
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
        if (certifiedEngines == null || certifiedEngines.isEmpty()) {
            throw new IllegalArgumentException("At least one certified engine is required");
        }
        if (aircraftModelRepository.findByNameAndManufacturer(name, manufacturerName).isPresent()) {
            throw new IllegalArgumentException("Aircraft model already exists for this manufacturer");
        }
        final List<EngineModel> resolvedEngines = new ArrayList<>();
        for (final CertifiedEngineReference ref : certifiedEngines) {
            final EngineModel engine = engineModelRepository
                    .findByNameAndManufacturer(ref.engineModelName(), ref.engineManufacturerName())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Engine model not found: " + ref.engineModelName() + " / " + ref.engineManufacturerName()));
            resolvedEngines.add(engine);
        }
        assertSameEngineType(resolvedEngines);
        final AircraftModel model = new AircraftModel(name, manufacturerName, type, maxPassengerSeats,
                maxFuelCapacity, maxRange, operatingEmptyWeight, maxTakeoffWeight, maxLandingWeight,
                liftCoefficient, dragCoefficient, wingArea, serviceCeiling, cruiseSpeed, certifiedEngines);
        model.validate();
        return aircraftModelRepository.save(model);
    }

    private static void assertSameEngineType(final List<EngineModel> engines) {
        final EngineType first = engines.getFirst().type();
        for (final EngineModel engine : engines) {
            if (engine.type() != first) {
                throw new IllegalArgumentException("All certified engines must be of the same engine type");
            }
        }
    }
}
