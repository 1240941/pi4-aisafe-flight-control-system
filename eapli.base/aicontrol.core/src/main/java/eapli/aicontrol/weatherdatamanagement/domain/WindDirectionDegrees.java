package eapli.aicontrol.weatherdatamanagement.domain;

import java.io.Serializable;
import java.util.Objects;

public class WindDirectionDegrees implements Serializable {
    private final double value;

    public WindDirectionDegrees(final double value) {
        if (value < 0 || value > 360) {
            throw new IllegalArgumentException("wind direction must be in [0, 360]");
        }
        this.value = value;
    }

    public double value() {
        return value;
    }

    @Override
    public boolean equals(final Object o) {
        return this == o || (o instanceof WindDirectionDegrees that && Double.compare(that.value, value) == 0);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}
