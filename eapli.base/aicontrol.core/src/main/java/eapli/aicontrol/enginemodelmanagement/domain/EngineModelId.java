package eapli.aicontrol.enginemodelmanagement.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class EngineModelId implements Serializable {
    @Column(name = "model_name", nullable = false)
    private String name;

    @Column(name = "manufacturer_name", nullable = false)
    private String manufacturerName;

    protected EngineModelId() {
        // for ORM
    }

    public EngineModelId(final String name, final String manufacturerName) {
        this.name = normalizeRequired(name, "name");
        this.manufacturerName = normalizeRequired(manufacturerName, "manufacturerName");
    }

    private static String normalizeRequired(final String value, final String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value.trim();
    }

    public String name() {
        return name;
    }

    public String manufacturerName() {
        return manufacturerName;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;
        if (!(o instanceof EngineModelId that)) return false;
        return Objects.equals(name, that.name) && Objects.equals(manufacturerName, that.manufacturerName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, manufacturerName);
    }
}
