package eapli.aicontrol.persistence.impl.h2;

import eapli.aicontrol.flightroutemanagement.domain.FlightRoute;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class H2FlightRouteRepositoryTest {

    private static final String JDBC_URL = "jdbc:h2:~/eapliaicontrol";
    private static final String JDBC_USER = "sa";
    private static final String JDBC_PASSWORD = "";

    private H2FlightRouteRepository repo;

    @BeforeEach
    void setup() throws Exception {
        try (Connection conn = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
             Statement stmt = conn.createStatement()) {
            stmt.execute("drop table if exists flight_route");
        }
        repo = new H2FlightRouteRepository();
    }

    @Test
    void saveAndExistsByRouteNameIsCaseInsensitive() {
        final FlightRoute route = new FlightRoute("AL201", "ALSafe", "OPO", "LPPR", "VSE", "LPVZ");

        assertFalse(repo.existsByRouteName("al201"));

        final FlightRoute saved = repo.save(route);

        assertSame(route, saved);
        assertTrue(repo.existsByRouteName("AL201"));
        assertTrue(repo.existsByRouteName("al201"));
    }
}
