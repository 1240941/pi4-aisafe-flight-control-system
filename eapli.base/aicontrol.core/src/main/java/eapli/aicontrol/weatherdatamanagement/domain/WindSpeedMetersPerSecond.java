package eapli.aicontrol.weatherdatamanagement.domain;

import java.io.Serializable;
import java.util.Objects;

public class WindSpeedMetersPerSecond implements Serializable {
    private final double value;

    public WindSpeedMetersPerSecond(final double value) {
        if (value <= 0) {
            throw new IllegalArgumentException("wind speed must be positive");
        }
        this.value = value;
    }

    public double value() {
        return value;
    }

    @Override
    public boolean equals(final Object o) {
        return this == o || (o instanceof WindSpeedMetersPerSecond that && Double.compare(that.value, value) == 0);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}
