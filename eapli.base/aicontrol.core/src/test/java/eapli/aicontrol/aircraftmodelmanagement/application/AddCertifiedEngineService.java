package eapli.aicontrol.aircraftmodelmanagement.application;

import eapli.aicontrol.aircraftmodelmanagement.domain.EngineCompatibilityPolicy;
import eapli.aicontrol.aircraftmodelmanagement.repositories.AircraftModelRepository;
import eapli.aicontrol.enginemodelmanagement.repositories.EngineModelRepository;

public class AddCertifiedEngineService {
    public AddCertifiedEngineService(final AircraftModelRepository aircraftRepo,
                                     final EngineModelRepository engineRepo,
                                     final EngineCompatibilityPolicy compatibilityPolicy) {
        // test-only skeleton
    }

    public void addCertifiedEngine(final String aircraftModelName, final String engineModelName) {
        throw new UnsupportedOperationException("US057 not implemented yet");
    }
}
