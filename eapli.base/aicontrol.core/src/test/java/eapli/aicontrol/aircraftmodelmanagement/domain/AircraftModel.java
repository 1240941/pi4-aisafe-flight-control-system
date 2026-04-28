package eapli.aicontrol.aircraftmodelmanagement.domain;

import java.util.HashSet;
import java.util.Set;

public class AircraftModel {
    private final String modelName;
    private final AircraftType type;
    private final Set<String> certifiedEngineNames = new HashSet<>();

    public AircraftModel(final String modelName, final AircraftType type) {
        this.modelName = modelName;
        this.type = type;
    }

    public void addCertifiedEngine(final String engineModelName) {
        if (!certifiedEngineNames.add(engineModelName)) {
            throw new IllegalArgumentException("engine model already certified for this aircraft model");
        }
    }

    public String modelName() {
        return modelName;
    }

    public AircraftType type() {
        return type;
    }
}
