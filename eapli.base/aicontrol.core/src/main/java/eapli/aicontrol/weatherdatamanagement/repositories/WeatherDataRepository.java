package eapli.aicontrol.weatherdatamanagement.repositories;

import eapli.aicontrol.weatherdatamanagement.domain.WeatherData;
import eapli.aicontrol.weatherdatamanagement.domain.WeatherDataEntry;

import java.time.LocalDate;
import java.util.Optional;

public interface WeatherDataRepository {
    WeatherData save(WeatherData data);

    long saveReturningId(WeatherData data);

    Optional<WeatherData> findById(Long id);

    Iterable<WeatherData> findAll();

    Iterable<WeatherData> findByAreaCodeAndDay(String areaCode, LocalDate day);

    Iterable<WeatherDataEntry> findEntriesByAreaCodeAndDay(String areaCode, LocalDate day);
}
