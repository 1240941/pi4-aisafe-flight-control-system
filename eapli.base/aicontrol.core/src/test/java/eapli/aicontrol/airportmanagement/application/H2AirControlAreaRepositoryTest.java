package eapli.aicontrol.airportmanagement.application;

import eapli.aicontrol.airportmanagement.domain.AirControlArea;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.stream.StreamSupport;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

class H2AirControlAreaRepositoryTest {
    private static final String JDBC_URL = "jdbc:h2:~/eapliaicontrol";
    private static final String JDBC_USER = "sa";
    private static final String JDBC_PASSWORD = "";

    private final H2AirControlAreaRepository repository = new H2AirControlAreaRepository();

    @BeforeEach
    void cleanupTable() throws SQLException {
        try (Connection conn = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
             Statement stmt = conn.createStatement()) {
            stmt.execute("delete from AIR_CONTROL_AREA");
        }
    }

    @Test
    void saveFindByCodeAndFindAllWork() {
        final AirControlArea area = new AirControlArea("PT_NORTH", 40.0, -9.0, 42.0, -7.0, 500.0);

        repository.save(area);

        final AirControlArea found = repository.findByAreaCode("pt_north").orElseThrow();
        assertEquals("PT_NORTH", found.areaCode());
        assertEquals(500.0, found.minFuelAtArrival());
        assertTrue(StreamSupport.stream(repository.findAll().spliterator(), false)
                .anyMatch(a -> "PT_NORTH".equals(a.areaCode())));
    }

    @Test
    void findByCodeReturnsEmptyWhenMissing() {
        assertFalse(repository.findByAreaCode("MISSING").isPresent());
    }

    @Test
    void findAllReturnsEmptyWhenNoRows() {
        assertFalse(repository.findAll().iterator().hasNext());
    }
}
