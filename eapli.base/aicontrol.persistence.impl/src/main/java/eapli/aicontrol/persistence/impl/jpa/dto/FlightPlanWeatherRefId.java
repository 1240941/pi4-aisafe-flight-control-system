package eapli.aicontrol.persistence.impl.jpa.dto;

import java.io.Serializable;
import java.util.Objects;

public class FlightPlanWeatherRefId implements Serializable {

    private String flightDesignator;
    private Long weatherDataId;

    protected FlightPlanWeatherRefId() {
    }

    public FlightPlanWeatherRefId(final String flightDesignator, final Long weatherDataId) {
        this.flightDesignator = flightDesignator;
        this.weatherDataId = weatherDataId;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof FlightPlanWeatherRefId that)) {
            return false;
        }
        return Objects.equals(flightDesignator, that.flightDesignator)
                && Objects.equals(weatherDataId, that.weatherDataId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(flightDesignator, weatherDataId);
    }
}
