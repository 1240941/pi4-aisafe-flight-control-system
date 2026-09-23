package eapli.aicontrol.persistence.impl.jpa.dto;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "WEATHER_DATA")
public class WeatherDataDTO {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "area_code", nullable = false, length = 120)
    private String areaCode;

    @Column(name = "observation_at", nullable = false)
    private LocalDateTime observationAt;

    @Column(name = "wind_direction_deg", nullable = false)
    private double windDirectionDeg;

    @Column(name = "wind_speed_mps", nullable = false)
    private double windSpeedMps;

    @Column(name = "weather_person_email", nullable = false, length = 255)
    private String weatherPersonEmail;

    @Column(name = "data_source_id", length = 120)
    private String dataSourceId;

    protected WeatherDataDTO() {
        // JPA
    }

    public WeatherDataDTO(
            final String areaCode,
            final LocalDateTime observationAt,
            final double windDirectionDeg,
            final double windSpeedMps,
            final String weatherPersonEmail,
            final String dataSourceId) {
        this.areaCode = areaCode;
        this.observationAt = observationAt;
        this.windDirectionDeg = windDirectionDeg;
        this.windSpeedMps = windSpeedMps;
        this.weatherPersonEmail = weatherPersonEmail;
        this.dataSourceId = dataSourceId;
    }

    public Long id() {
        return id;
    }

    public String areaCode() {
        return areaCode;
    }

    public LocalDateTime observationAt() {
        return observationAt;
    }

    public double windDirectionDeg() {
        return windDirectionDeg;
    }

    public double windSpeedMps() {
        return windSpeedMps;
    }

    public String weatherPersonEmail() {
        return weatherPersonEmail;
    }

    public String dataSourceId() {
        return dataSourceId;
    }
}
