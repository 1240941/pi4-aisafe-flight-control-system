package eapli.aicontrol.aircraftmodelmanagement.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class AircraftModelId implements Serializable {
    @Column(name = "model_name", nullable = false, unique = true)
    private String modelName;

    protected AircraftModelId() {
        // for ORM
    }

    public AircraftModelId(final String modelName) {
        if (modelName == null || modelName.trim().isEmpty()) {
            throw new IllegalArgumentException("modelName must not be blank");
        }
        this.modelName = modelName.trim();
    }

    public String modelName() {
        return modelName;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;
        if (!(o instanceof AircraftModelId that)) return false;
        return Objects.equals(modelName, that.modelName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(modelName);
    }
}
