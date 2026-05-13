package eapli.aicontrol.weatherdatamanagement.application;

import eapli.aicontrol.aircontrolareamanagement.repositories.AirControlAreaRepository;
import eapli.aicontrol.weatherdatamanagement.domain.WeatherData;
import eapli.aicontrol.weatherdatamanagement.repositories.WeatherDataRepository;

import java.time.LocalDateTime;
import java.util.Objects;

public class RegisterWeatherDataService {
    private final WeatherDataRepository weatherRepository;
    private final AirControlAreaRepository areaRepository;

    public RegisterWeatherDataService(final WeatherDataRepository weatherRepository,
                                      final AirControlAreaRepository areaRepository) {
        this.weatherRepository = Objects.requireNonNull(weatherRepository, "weatherRepository must not be null");
        this.areaRepository = Objects.requireNonNull(areaRepository, "areaRepository must not be null");
    }

    public WeatherData registerWeatherData(final String areaCode, final LocalDateTime date, final double windDirection,
                                           final double windSpeed, final String weatherPersonEmail) {
        if (areaRepository.findByAreaCode(areaCode).isEmpty()) {
            throw new IllegalArgumentException("air control area not found");
        }
        final WeatherData weather = new WeatherData(date, windDirection, windSpeed, areaCode, weatherPersonEmail);
        weather.validate();
        return weatherRepository.save(weather);
    }
}
