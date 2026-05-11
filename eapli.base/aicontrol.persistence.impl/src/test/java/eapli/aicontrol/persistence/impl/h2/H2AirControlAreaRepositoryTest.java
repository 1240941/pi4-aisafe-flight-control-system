package eapli.aicontrol.persistence.impl.h2;

import eapli.aicontrol.aircontrolareamanagement.domain.AirControlArea;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

class H2AirControlAreaRepositoryTest {

    private static final String JDBC_URL = "jdbc:h2:~/eapliaicontrol";
    private static final String JDBC_USER = "sa";
    private static final String JDBC_PASSWORD = "";

    private final H2AirControlAreaRepository repo = new H2AirControlAreaRepository();

    @BeforeEach
    void cleanup() throws Exception {
        try (Connection conn = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
             Statement stmt = conn.createStatement()) {
            stmt.execute("delete from AIR_CONTROL_AREA");
        }
    }

    @Test
    void saveExistsFindBy() {
        AirControlArea a = new AirControlArea(
                "ACA1",
                45.0,   // valid latitude
                1.0,    // cornerOneLongitude
                46.0,   // cornerTwoLatitude
                2.0,    // cornerTwoLongitude
                10.0    // optional minFuelAtArrival
        );

        assertFalse(repo.existsByAreaCode("ACA1"));

        repo.save(a);

        assertTrue(repo.existsByAreaCode("ACA1"));
        assertTrue(repo.findByAreaCode("ACA1").isPresent());
    }
}