package eapli.aicontrol.aircraftmodelmanagement.domain;

import eapli.aicontrol.enginemodelmanagement.domain.EngineType;

public class EngineCompatibilityPolicy {
    public boolean isCompatible(final AircraftType aircraftType, final EngineType engineType) {
        return false;
    }
}
