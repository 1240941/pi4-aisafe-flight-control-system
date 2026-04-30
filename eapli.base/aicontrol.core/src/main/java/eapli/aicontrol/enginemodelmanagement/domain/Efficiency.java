package eapli.aicontrol.enginemodelmanagement.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public final class Efficiency implements Serializable {
    @Column(name = "efficiency")
    private double value;

    protected Efficiency() {
        // for ORM
    }

    public Efficiency(final double value) {
        if (value <= 0) {
            throw new IllegalArgumentException("efficiency must be positive");
        }
        this.value = value;
    }

    public double value() {
        return value;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;
        if (!(o instanceof Efficiency that)) return false;
        return Double.compare(that.value, value) == 0;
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
