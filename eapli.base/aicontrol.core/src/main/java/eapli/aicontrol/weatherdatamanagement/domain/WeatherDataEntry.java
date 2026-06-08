package eapli.aicontrol.weatherdatamanagement.domain;

import java.util.Objects;

/**
 * Persisted weather observation with its storage id (US043 consult / US082 selection).
 */
public record WeatherDataEntry(long id, WeatherData weatherData) {

    public WeatherDataEntry {
        if (id <= 0) {
            throw new IllegalArgumentException("weather data id must be positive");
        }
        Objects.requireNonNull(weatherData, "weatherData must not be null");
    }
}
