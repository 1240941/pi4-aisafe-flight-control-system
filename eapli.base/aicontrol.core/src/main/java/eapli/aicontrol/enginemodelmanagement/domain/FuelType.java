package eapli.aicontrol.enginemodelmanagement.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public final class FuelType implements Serializable {
    @Column(name = "fuel")
    private String value;

    protected FuelType() {
        // for ORM
    }

    public FuelType(final String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("fuel must not be blank");
        }
        this.value = value.trim();
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;
        if (!(o instanceof FuelType fuelType)) return false;
        return Objects.equals(value, fuelType.value);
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
