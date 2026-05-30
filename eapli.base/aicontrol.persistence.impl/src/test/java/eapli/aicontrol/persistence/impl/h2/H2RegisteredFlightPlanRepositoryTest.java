package eapli.aicontrol.persistence.impl.h2;

import eapli.aicontrol.flightplanmanagement.domain.FlightPlan;
import eapli.aicontrol.flightplanmanagement.domain.PlanStatus;
import eapli.aicontrol.flightplanmanagement.domain.PlanTestStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class H2RegisteredFlightPlanRepositoryTest {

    private static final String JDBC_URL = "jdbc:h2:~/eapliaicontrol";
    private static final String JDBC_USER = "sa";
    private static final String JDBC_PASSWORD = "";

    private final H2FlightPlanRepository repository = new H2FlightPlanRepository();

    @BeforeEach
    void cleanupTable() throws Exception {
        try (Connection conn = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
             Statement stmt = conn.createStatement()) {
            stmt.execute("delete from REGISTERED_FLIGHT_PLAN");
        }
    }

    @Test
    void saveRegisteredAndExistsByDesignatorWork() {
        assertFalse(repository.existsByFlightDesignator("AI0801"));

        final FlightPlan plan = new FlightPlan(
                "AI0801",
                "AI101",
                "CS-ALS01",
                LocalDateTime.of(2026, 6, 1, 14, 0),
                3500,
                "pilot@alsafe.com",
                PlanStatus.DRAFT,
                PlanTestStatus.NOT_TESTED);
        repository.saveRegistered(plan);

        assertTrue(repository.existsByFlightDesignator("ai0801"));
    }
}
