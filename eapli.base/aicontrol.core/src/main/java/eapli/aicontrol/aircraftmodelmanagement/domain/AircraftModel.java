package eapli.aicontrol.aircraftmodelmanagement.domain;

import java.util.HashSet;
import java.util.Set;

public class AircraftModel {
    private final String modelName;
    private final AircraftType type;
    private final Set<String> certifiedEngineNames = new HashSet<>();

    public AircraftModel(final String modelName, final AircraftType type) {
        if (modelName == null || modelName.trim().isEmpty()) {
            throw new IllegalArgumentException("modelName must not be blank");
        }
        if (type == null) {
            throw new IllegalArgumentException("type must not be null");
        }
        this.modelName = modelName.trim();
        this.type = type;
    }

    public void addCertifiedEngine(final String engineModelName) {
        if (engineModelName == null || engineModelName.trim().isEmpty()) {
            throw new IllegalArgumentException("engine model name must not be blank");
        }
        if (!certifiedEngineNames.add(engineModelName.trim())) {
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
