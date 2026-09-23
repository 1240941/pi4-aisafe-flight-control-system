package eapli.aicontrol.persistence.impl.jpa;

import eapli.aicontrol.weatherdatamanagement.domain.WeatherData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.StreamSupport;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JpaWeatherDataRepositoryTest {

    private JpaWeatherDataRepository repository;

    @BeforeEach
    void setup() {
        repository = new JpaWeatherDataRepository();
        repository.deleteAllForTests();
    }

    @Test
    void saveFindAllAndFindByAreaCodeAndDayWork() {
        final LocalDate day = LocalDate.of(2026, 5, 11);
        repository.save(new WeatherData(
                LocalDateTime.of(2026, 5, 11, 14, 0), 20, 2, "PT_NORTH", "b@x.com"));
        repository.save(new WeatherData(
                LocalDateTime.of(2026, 5, 11, 9, 0), 30, 3, "PT_NORTH", "c@x.com"));

        assertTrue(StreamSupport.stream(repository.findAll().spliterator(), false).count() >= 2);

        final List<WeatherData> rows = StreamSupport.stream(
                repository.findByAreaCodeAndDay("PT_NORTH", day).spliterator(), false).toList();
        assertEquals(2, rows.size());
    }
}
