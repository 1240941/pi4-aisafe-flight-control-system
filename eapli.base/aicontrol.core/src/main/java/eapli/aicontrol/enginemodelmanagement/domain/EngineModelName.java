package eapli.aicontrol.enginemodelmanagement.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public final class EngineModelName implements Serializable {
    @Column(name = "model_name")
    private String value;

    protected EngineModelName() {
        // for ORM
    }

    public EngineModelName(final String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("name must not be blank");
        }
        this.value = value.trim();
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;
        if (!(o instanceof EngineModelName that)) return false;
        return Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
