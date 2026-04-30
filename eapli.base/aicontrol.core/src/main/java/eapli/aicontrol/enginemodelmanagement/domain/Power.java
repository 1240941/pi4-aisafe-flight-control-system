package eapli.aicontrol.enginemodelmanagement.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public final class Power implements Serializable {
    @Column(name = "power")
    private double value;

    protected Power() {
        // for ORM
    }

    public Power(final double value) {
        if (value <= 0) {
            throw new IllegalArgumentException("power must be positive");
        }
        this.value = value;
    }

    public double value() {
        return value;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;
        if (!(o instanceof Power power)) return false;
        return Double.compare(power.value, value) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return Double.toString(value);
    }
}
