package eapli.aicontrol.weatherdatamanagement.imports;

import java.time.LocalDateTime;
import java.util.Objects;

public final class ParsedWeatherRow {
    private final String areaCode;
    private final LocalDateTime observationDate;
    private final double windDirection;
    private final double windSpeed;

    public ParsedWeatherRow(final String areaCode, final LocalDateTime observationDate, final double windDirection,
                            final double windSpeed) {
        this.areaCode = Objects.requireNonNull(areaCode, "areaCode must not be null").trim();
        if (this.areaCode.isEmpty()) {
            throw new IllegalArgumentException("areaCode must not be blank");
        }
        this.observationDate = Objects.requireNonNull(observationDate, "observationDate must not be null");
        this.windDirection = windDirection;
        this.windSpeed = windSpeed;
    }

    public String areaCode() {
        return areaCode;
    }

    public LocalDateTime observationDate() {
        return observationDate;
    }

    public double windDirection() {
        return windDirection;
    }

    public double windSpeed() {
        return windSpeed;
    }
}
