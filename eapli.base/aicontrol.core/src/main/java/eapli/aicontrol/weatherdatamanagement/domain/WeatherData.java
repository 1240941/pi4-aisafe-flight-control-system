package eapli.aicontrol.weatherdatamanagement.domain;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

public class WeatherData implements Serializable {
    private final ObservationDate observationDate;
    private final WindDirectionDegrees windDirectionDegrees;
    private final WindSpeedMetersPerSecond windSpeedMetersPerSecond;
    private final AreaCode areaCode;
    private final WeatherPersonEmail weatherPersonEmail;
    private final DataSourceId dataSourceId;

    public WeatherData(final LocalDateTime date, final double windDirection, final double windSpeed,
                       final String areaCode, final String weatherPersonEmail) {
        this(new ObservationDate(date), new WindDirectionDegrees(windDirection), new WindSpeedMetersPerSecond(windSpeed),
                new AreaCode(areaCode), new WeatherPersonEmail(weatherPersonEmail), null);
    }

    public WeatherData(final LocalDateTime date, final double windDirection, final double windSpeed,
                       final String areaCode, final String weatherPersonEmail, final String dataSourceId) {
        this(new ObservationDate(date), new WindDirectionDegrees(windDirection), new WindSpeedMetersPerSecond(windSpeed),
                new AreaCode(areaCode), new WeatherPersonEmail(weatherPersonEmail), dataSourceId == null ? null : new DataSourceId(dataSourceId));
    }

    public WeatherData(final ObservationDate observationDate, final WindDirectionDegrees windDirectionDegrees,
                       final WindSpeedMetersPerSecond windSpeedMetersPerSecond, final AreaCode areaCode,
                       final WeatherPersonEmail weatherPersonEmail) {
        this(observationDate, windDirectionDegrees, windSpeedMetersPerSecond, areaCode, weatherPersonEmail, null);
    }

    public WeatherData(final ObservationDate observationDate, final WindDirectionDegrees windDirectionDegrees,
                       final WindSpeedMetersPerSecond windSpeedMetersPerSecond, final AreaCode areaCode,
                       final WeatherPersonEmail weatherPersonEmail, final DataSourceId dataSourceId) {
        this.observationDate = Objects.requireNonNull(observationDate, "observationDate must not be null");
        this.windDirectionDegrees = Objects.requireNonNull(windDirectionDegrees, "windDirectionDegrees must not be null");
        this.windSpeedMetersPerSecond = Objects.requireNonNull(windSpeedMetersPerSecond, "windSpeedMetersPerSecond must not be null");
        this.areaCode = Objects.requireNonNull(areaCode, "areaCode must not be null");
        this.weatherPersonEmail = Objects.requireNonNull(weatherPersonEmail, "weatherPersonEmail must not be null");
        this.dataSourceId = dataSourceId;
    }

    public ObservationDate observationDate() {
        return observationDate;
    }

    public WindDirectionDegrees windDirectionDegrees() {
        return windDirectionDegrees;
    }

    public WindSpeedMetersPerSecond windSpeedMetersPerSecond() {
        return windSpeedMetersPerSecond;
    }

    public AreaCode areaCodeVO() {
        return areaCode;
    }

    public WeatherPersonEmail weatherPersonEmailVO() {
        return weatherPersonEmail;
    }

    public LocalDateTime date() {
        return observationDate.date();
    }

    public double windDirection() {
        return windDirectionDegrees.value();
    }

    public double windSpeed() {
        return windSpeedMetersPerSecond.value();
    }

    public String areaCode() {
        return areaCode.code();
    }

    public String weatherPersonEmail() {
        return weatherPersonEmail.email();
    }

    public Optional<String> dataSourceId() {
        return dataSourceId == null ? Optional.empty() : Optional.of(dataSourceId.value());
    }

    public void validate() {
        // construction already validates all invariants
    }
}
