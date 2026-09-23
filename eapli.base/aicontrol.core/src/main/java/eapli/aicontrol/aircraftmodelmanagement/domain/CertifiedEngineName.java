package eapli.aicontrol.aircraftmodelmanagement.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

/**
 * Value object for a certified engine identified by name only (legacy / JPA embeddable).
 * US055 prefers {@link CertifiedEngineReference} (name + manufacturer).
 */
@Embeddable
public class CertifiedEngineName implements Serializable {
    @Column(name = "engine_model_name", nullable = false)
    private String value;

    protected CertifiedEngineName() {
        // for ORM
    }

    public CertifiedEngineName(final String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("engine model name must not be blank");
        }
        this.value = value.trim();
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CertifiedEngineName that)) {
            return false;
        }
        return Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}
