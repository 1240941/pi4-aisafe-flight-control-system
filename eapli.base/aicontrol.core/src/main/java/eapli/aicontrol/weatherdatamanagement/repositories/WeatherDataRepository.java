package eapli.aicontrol.weatherdatamanagement.repositories;

import eapli.aicontrol.weatherdatamanagement.domain.WeatherData;

import java.time.LocalDate;

public interface WeatherDataRepository {
    WeatherData save(WeatherData data);

    Iterable<WeatherData> findAll();

    Iterable<WeatherData> findByAreaCodeAndDay(String areaCode, LocalDate day);
}
