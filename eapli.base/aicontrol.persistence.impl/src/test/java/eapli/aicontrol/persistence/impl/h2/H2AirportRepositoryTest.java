package eapli.aicontrol.persistence.impl.h2;

import eapli.aicontrol.airportmanagement.domain.Airport;
import eapli.aicontrol.airportmanagement.domain.AirportCoordinates;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.stream.StreamSupport;

import static org.junit.jupiter.api.Assertions.*;

class H2AirportRepositoryTest {

    private static final String JDBC_URL = "jdbc:h2:~/eapliaicontrol";
    private static final String JDBC_USER = "sa";
    private static final String JDBC_PASSWORD = "";

    private H2AirportRepository repo;

    @BeforeEach
    void setup() throws Exception {
        try (Connection conn = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
             Statement stmt = conn.createStatement()) {
            stmt.execute("drop table if exists airport");
        }
        repo = new H2AirportRepository();
    }

    @Test
    void saveExistsFindAll() {
        Airport a = new Airport(
                "Lisbon Airport",
                "Lisbon",
                "LIS",
                "LPPT",
                new AirportCoordinates(10, 20),
                100,
                "ACA1",
                "PT"
        );

        assertFalse(repo.existsByIataCode("LIS"));

        repo.save(a);

        assertTrue(repo.existsByIataCode("LIS"));
        assertTrue(repo.existsByIcaoCode("LPPT"));

        assertEquals(1,
                StreamSupport.stream(repo.findAll().spliterator(), false).count());
    }

    @Test
    void existsByIataCodeAndIcaoCodeRequiresBothOnSameAirport() {
        Airport a = new Airport(
                "Porto Airport",
                "Porto",
                "OPO",
                "LPPR",
                new AirportCoordinates(41.2, -8.6),
                69,
                "ACA1",
                "PT"
        );
        repo.save(a);

        assertTrue(repo.existsByIataCodeAndIcaoCode("OPO", "LPPR"));
        assertTrue(repo.existsByIataCodeAndIcaoCode("opo", "lppr"));
        assertFalse(repo.existsByIataCodeAndIcaoCode("OPO", "LPPT"));
        assertFalse(repo.existsByIataCodeAndIcaoCode("LIS", "LPPR"));
    }
}