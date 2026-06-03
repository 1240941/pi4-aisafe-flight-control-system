package eapli.aicontrol.persistence.impl.inmemory;

import eapli.aicontrol.weatherdatamanagement.domain.WeatherData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.StreamSupport;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryWeatherDataRepositoryTest {

    private InMemoryWeatherDataRepository repository;

    @BeforeEach
    void setup() {
        repository = new InMemoryWeatherDataRepository();
    }

    @Test
    void saveAndFindAllWork() {
        final WeatherData data = new WeatherData(
                LocalDateTime.of(2026, 5, 11, 10, 0),
                140.0, 8.4, "PT_NORTH", "weather@aicontrol.local", "HAPPY_WEATHER");

        assertSame(data, repository.save(data));
        assertTrue(StreamSupport.stream(repository.findAll().spliterator(), false)
                .anyMatch(w -> w.dataSourceId().orElse("").equals("HAPPY_WEATHER")));
    }

    @Test
    void findByAreaCodeAndDayReturnsMatchingRowsInOrder() {
        final LocalDate day = LocalDate.of(2026, 5, 11);
        repository.save(new WeatherData(LocalDateTime.of(2026, 5, 11, 14, 0), 20, 2, "PT_NORTH", "b@x.com"));
        repository.save(new WeatherData(LocalDateTime.of(2026, 5, 11, 9, 0), 30, 3, "PT_NORTH", "c@x.com"));
        repository.save(new WeatherData(LocalDateTime.of(2026, 5, 12, 0, 0), 40, 4, "PT_NORTH", "d@x.com"));

        final List<WeatherData> rows = StreamSupport.stream(
                repository.findByAreaCodeAndDay("PT_NORTH", day).spliterator(), false).toList();

        assertEquals(2, rows.size());
        assertEquals(LocalDateTime.of(2026, 5, 11, 9, 0), rows.get(0).date());
    }
}
