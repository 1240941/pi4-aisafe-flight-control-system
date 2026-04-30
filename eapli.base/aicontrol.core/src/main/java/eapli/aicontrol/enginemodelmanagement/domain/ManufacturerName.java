package eapli.aicontrol.enginemodelmanagement.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public final class ManufacturerName implements Serializable {
    @Column(name = "manufacturer_name")
    private String value;

    protected ManufacturerName() {
        // for ORM
    }

    public ManufacturerName(final String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("manufacturerName must not be blank");
        }
        this.value = value.trim();
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;
        if (!(o instanceof ManufacturerName that)) return false;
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
