package eapli.aicontrol.aircraftmodelmanagement.domain;

import eapli.aicontrol.enginemodelmanagement.domain.EngineType;

public class EngineCompatibilityPolicy {
    public boolean isCompatible(final AircraftType aircraftType, final EngineType engineType) {
        if (aircraftType == null || engineType == null) {
            return false;
        }
        return switch (aircraftType) {
            case PASSENGER, MIXED -> engineType == EngineType.TURBOFAN || engineType == EngineType.TURBOJET;
            case CARGO -> true;
        };
    }
}
