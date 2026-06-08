package eapli.aicontrol.persistence.impl.inmemory;

import eapli.aicontrol.weatherdatamanagement.domain.WeatherData;
import eapli.aicontrol.weatherdatamanagement.domain.WeatherDataEntry;
import eapli.aicontrol.weatherdatamanagement.repositories.WeatherDataRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryWeatherDataRepository implements WeatherDataRepository {

    private final Map<Long, WeatherData> byId = new LinkedHashMap<>();
    private long nextId = 1L;

    @Override
    public WeatherData save(final WeatherData data) {
        saveReturningId(data);
        return data;
    }

    @Override
    public long saveReturningId(final WeatherData data) {
        final long id = nextId++;
        byId.put(id, data);
        return id;
    }

    @Override
    public Optional<WeatherData> findById(final Long id) {
        if (id == null || id <= 0) {
            return Optional.empty();
        }
        return Optional.ofNullable(byId.get(id));
    }

    @Override
    public Iterable<WeatherData> findAll() {
        return byId.values().stream()
                .sorted(Comparator.comparing(WeatherData::date).reversed())
                .toList();
    }

    @Override
    public Iterable<WeatherData> findByAreaCodeAndDay(final String areaCode, final LocalDate day) {
        final LocalDateTime dayStart = day.atStartOfDay();
        final LocalDateTime dayEnd = day.plusDays(1).atStartOfDay();
        return byId.values().stream()
                .filter(w -> areaCode.equals(w.areaCode()))
                .filter(w -> !w.date().isBefore(dayStart) && w.date().isBefore(dayEnd))
                .sorted(Comparator.comparing(WeatherData::date))
                .toList();
    }

    @Override
    public Iterable<WeatherDataEntry> findEntriesByAreaCodeAndDay(final String areaCode, final LocalDate day) {
        final LocalDateTime dayStart = day.atStartOfDay();
        final LocalDateTime dayEnd = day.plusDays(1).atStartOfDay();
        return byId.entrySet().stream()
                .filter(e -> areaCode.equals(e.getValue().areaCode()))
                .filter(e -> !e.getValue().date().isBefore(dayStart) && e.getValue().date().isBefore(dayEnd))
                .sorted(Comparator.comparing(e -> e.getValue().date()))
                .map(e -> new WeatherDataEntry(e.getKey(), e.getValue()))
                .toList();
    }

    void clearForTests() {
        byId.clear();
        nextId = 1L;
    }
}
