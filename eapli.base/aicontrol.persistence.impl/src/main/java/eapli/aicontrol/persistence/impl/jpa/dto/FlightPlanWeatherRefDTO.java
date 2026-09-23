package eapli.aicontrol.persistence.impl.jpa.dto;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

@Entity
@Table(name = "FLIGHT_PLAN_WEATHER_REF")
@IdClass(FlightPlanWeatherRefId.class)
public class FlightPlanWeatherRefDTO {

    @Id
    @Column(name = "flight_designator", nullable = false, length = 32)
    private String flightDesignator;

    @Id
    @Column(name = "weather_data_id", nullable = false)
    private Long weatherDataId;

    protected FlightPlanWeatherRefDTO() {
        // JPA
    }

    public FlightPlanWeatherRefDTO(final String flightDesignator, final Long weatherDataId) {
        this.flightDesignator = flightDesignator;
        this.weatherDataId = weatherDataId;
    }

    public String flightDesignator() {
        return flightDesignator;
    }

    public Long weatherDataId() {
        return weatherDataId;
    }
}
