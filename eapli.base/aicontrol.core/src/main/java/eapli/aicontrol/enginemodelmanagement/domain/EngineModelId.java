package eapli.aicontrol.enginemodelmanagement.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class EngineModelId implements Serializable {
    @Column(name = "model_name")
    private String modelName;

    @Column(name = "manufacturer_name")
    private String manufacturerName;

    protected EngineModelId() {
        // for ORM
    }

    public EngineModelId(final String modelName, final String manufacturerName) {
        this.modelName = normalize(modelName, "modelName");
        this.manufacturerName = normalize(manufacturerName, "manufacturerName");
    }

    private static String normalize(final String value, final String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value.trim();
    }

    public String modelName() {
        return modelName;
    }

    public String manufacturerName() {
        return manufacturerName;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;
        if (!(o instanceof EngineModelId that)) return false;
        return Objects.equals(modelName, that.modelName)
                && Objects.equals(manufacturerName, that.manufacturerName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(modelName, manufacturerName);
    }
}
