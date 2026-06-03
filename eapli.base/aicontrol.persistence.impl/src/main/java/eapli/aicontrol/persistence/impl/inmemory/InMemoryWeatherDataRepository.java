package eapli.aicontrol.persistence.impl.inmemory;

import eapli.aicontrol.weatherdatamanagement.domain.WeatherData;
import eapli.aicontrol.weatherdatamanagement.repositories.WeatherDataRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
public class InMemoryWeatherDataRepository implements WeatherDataRepository {

    private final List<WeatherData> observations = new ArrayList<>();

    @Override
    public WeatherData save(final WeatherData data) {
        observations.add(data);
        return data;
    }

    @Override
    public Iterable<WeatherData> findAll() {
        return observations.stream()
                .sorted(Comparator.comparing(WeatherData::date).reversed())
                .toList();
    }

    @Override
    public Iterable<WeatherData> findByAreaCodeAndDay(final String areaCode, final LocalDate day) {
        final LocalDateTime dayStart = day.atStartOfDay();
        final LocalDateTime dayEnd = day.plusDays(1).atStartOfDay();
        return observations.stream()
                .filter(w -> areaCode.equals(w.areaCode()))
                .filter(w -> !w.date().isBefore(dayStart) && w.date().isBefore(dayEnd))
                .sorted(Comparator.comparing(WeatherData::date))
                .toList();
    }
}
