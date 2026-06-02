package eapli.aicontrol.persistence.impl.h2;

import eapli.aicontrol.weatherdatamanagement.domain.WeatherData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.StreamSupport;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class H2WeatherDataRepositoryTest {
    private static final String JDBC_URL = "jdbc:h2:~/eapliaicontrol";
    private static final String JDBC_USER = "sa";
    private static final String JDBC_PASSWORD = "";

    private final H2WeatherDataRepository repository = new H2WeatherDataRepository();

    @BeforeEach
    void cleanupTable() throws Exception {
        try (Connection conn = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
             Statement stmt = conn.createStatement()) {
            stmt.execute("delete from WEATHER_DATA");
        }
    }

    @Test
    void saveAndFindAllWork() {
        final WeatherData data = new WeatherData(
                LocalDateTime.of(2026, 5, 11, 10, 0),
                140.0,
                8.4,
                "PT_NORTH",
                "weather@aicontrol.local",
                "HAPPY_WEATHER");

        final WeatherData saved = repository.save(data);
        assertSame(data, saved);
        assertTrue(StreamSupport.stream(repository.findAll().spliterator(), false)
                .anyMatch(w -> w.areaCode().equals("PT_NORTH")
                        && w.weatherPersonEmail().equals("weather@aicontrol.local")
                        && w.dataSourceId().orElse("").equals("HAPPY_WEATHER")));
    }

    @Test
    void findByAreaCodeAndDayReturnsOnlyMatchingAreaAndHalfOpenDayWindowInChronologicalOrder() {
        final LocalDate day = LocalDate.of(2026, 5, 11);
        repository.save(new WeatherData(
                LocalDateTime.of(2026, 5, 10, 23, 59), 10, 1, "PT_NORTH", "a@x.com"));
        repository.save(new WeatherData(
                LocalDateTime.of(2026, 5, 11, 14, 0), 20, 2, "PT_NORTH", "b@x.com"));
        repository.save(new WeatherData(
                LocalDateTime.of(2026, 5, 11, 9, 0), 30, 3, "PT_NORTH", "c@x.com"));
        repository.save(new WeatherData(
                LocalDateTime.of(2026, 5, 12, 0, 0), 40, 4, "PT_NORTH", "d@x.com"));
        repository.save(new WeatherData(
                LocalDateTime.of(2026, 5, 11, 12, 0), 50, 5, "PT_SOUTH", "e@x.com"));

        final List<WeatherData> rows = StreamSupport.stream(
                repository.findByAreaCodeAndDay("PT_NORTH", day).spliterator(), false).toList();

        assertEquals(2, rows.size());
        assertEquals(LocalDateTime.of(2026, 5, 11, 9, 0), rows.get(0).date());
        assertEquals(LocalDateTime.of(2026, 5, 11, 14, 0), rows.get(1).date());
    }

    @Test
    void findByAreaCodeAndDayReturnsEmptyWhenNoRows() {
        final Iterable<WeatherData> rows = repository.findByAreaCodeAndDay(
                "PT_NORTH", LocalDate.of(2099, 1, 1));
        assertTrue(!rows.iterator().hasNext());
    }
}
