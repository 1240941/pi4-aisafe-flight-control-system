package eapli.aicontrol.persistence.impl.h2;

import eapli.aicontrol.weatherdatamanagement.domain.WeatherData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.stream.StreamSupport;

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
                "weather@aicontrol.local");

        final WeatherData saved = repository.save(data);
        assertSame(data, saved);
        assertTrue(StreamSupport.stream(repository.findAll().spliterator(), false)
                .anyMatch(w -> w.areaCode().equals("PT_NORTH")
                        && w.weatherPersonEmail().equals("weather@aicontrol.local")));
    }
}
