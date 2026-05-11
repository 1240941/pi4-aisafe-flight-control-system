package eapli.aicontrol.aircontrolareamanagement.domain;

import java.util.Objects;

public class MinFuelAtArrival {
    private final double value;

    public MinFuelAtArrival(double value) {
        if (value <= 0) {
            throw new IllegalArgumentException("Min fuel must be positive");
        }
        this.value = value;
    }

    public double value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof MinFuelAtArrival)) return false;
        MinFuelAtArrival that = (MinFuelAtArrival) o;
        return Double.compare(that.value, value) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }
}