package eapli.aicontrol.weatherdatamanagement.application;

import eapli.aicontrol.aircontrolareamanagement.repositories.AirControlAreaRepository;
import eapli.aicontrol.weatherdatamanagement.domain.WeatherData;
import eapli.aicontrol.weatherdatamanagement.domain.WeatherDataEntry;
import eapli.aicontrol.weatherdatamanagement.repositories.WeatherDataRepository;

import java.time.LocalDate;
import java.util.Objects;

public class ConsultWeatherDataService {

    private final WeatherDataRepository weatherRepository;
    private final AirControlAreaRepository areaRepository;

    public ConsultWeatherDataService(final WeatherDataRepository weatherRepository,
                                    final AirControlAreaRepository areaRepository) {
        this.weatherRepository = Objects.requireNonNull(weatherRepository, "weatherRepository must not be null");
        this.areaRepository = Objects.requireNonNull(areaRepository, "areaRepository must not be null");
    }

    public Iterable<WeatherData> consultWeatherData(final String areaCode, final LocalDate day) {
        requireRegisteredAreaAndDay(areaCode, day);
        return weatherRepository.findByAreaCodeAndDay(areaCode.trim(), day);
    }

    public Iterable<WeatherDataEntry> consultWeatherDataEntries(final String areaCode, final LocalDate day) {
        requireRegisteredAreaAndDay(areaCode, day);
        return weatherRepository.findEntriesByAreaCodeAndDay(areaCode.trim(), day);
    }

    private void requireRegisteredAreaAndDay(final String areaCode, final LocalDate day) {
        if (areaCode == null || areaCode.isBlank()) {
            throw new IllegalArgumentException("area code must not be blank");
        }
        if (day == null) {
            throw new IllegalArgumentException("day must not be null");
        }
        if (areaRepository.findByAreaCode(areaCode.trim()).isEmpty()) {
            throw new IllegalArgumentException("air control area not found");
        }
    }
}
