package eapli.aicontrol.weatherdatamanagement.repositories;

import eapli.aicontrol.weatherdatamanagement.domain.WeatherData;

public interface WeatherDataRepository {
    WeatherData save(WeatherData data);
    Iterable<WeatherData> findAll();
}
