package eapli.aicontrol.airportmanagement.application;

import eapli.aicontrol.airportmanagement.domain.Airport;
import eapli.aicontrol.airportmanagement.domain.AirportCoordinates;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.stream.StreamSupport;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class H2AirportRepositoryTest {
    private static final String JDBC_URL = "jdbc:h2:~/eapliaicontrol";
    private static final String JDBC_USER = "sa";
    private static final String JDBC_PASSWORD = "";

    private final H2AirportRepository repository = new H2AirportRepository();

    @BeforeEach
    void cleanupTable() throws SQLException {
        try (Connection conn = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
             Statement stmt = conn.createStatement()) {
            stmt.execute("delete from AIRPORT");
        }
    }

    @Test
    void saveExistsAndFindAllWork() {
        final Airport airport = new Airport("Porto Airport", "Maia", "OPO", "LPPR",
                new AirportCoordinates(41.1579, -8.6291), 69.0, "PT_NORTH", "PT");

        assertFalse(repository.existsByIataCode("OPO"));
        assertFalse(repository.existsByIcaoCode("LPPR"));

        final Airport saved = repository.save(airport);

        assertSame(airport, saved);
        assertTrue(repository.existsByIataCode("opo"));
        assertTrue(repository.existsByIcaoCode("lppr"));
        assertTrue(StreamSupport.stream(repository.findAll().spliterator(), false)
                .anyMatch(a -> "OPO".equals(a.iataCode()) && "LPPR".equals(a.icaoCode()) && "PT".equals(a.countryId())));
    }

    @Test
    void duplicateCodesThrow() {
        final Airport first = new Airport("Porto Airport", "Maia", "OPO", "LPPR",
                new AirportCoordinates(41.1579, -8.6291), 69.0, "PT_NORTH", "PT");
        final Airport duplicateIata = new Airport("Another Airport", "Town", "OPO", "LPAZ",
                new AirportCoordinates(41.2, -8.5), 10.0, "PT_NORTH", "PT");
        final Airport duplicateIcao = new Airport("Another Airport 2", "Town", "OAZ", "LPPR",
                new AirportCoordinates(41.3, -8.4), 20.0, "PT_NORTH", "PT");

        repository.save(first);
        assertThrows(IllegalStateException.class, () -> repository.save(duplicateIata));
        assertThrows(IllegalStateException.class, () -> repository.save(duplicateIcao));
    }

    @Test
    void findAllReturnsEmptyWhenNoRows() {
        assertFalse(repository.findAll().iterator().hasNext());
    }
}
