package eapli.aicontrol.persistence.impl.jpa;

import eapli.aicontrol.flightplanmanagement.domain.FlightPlan;
import eapli.aicontrol.flightplanmanagement.domain.PlanStatus;
import eapli.aicontrol.flightplanmanagement.domain.PlanTestStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JpaRegisteredFlightPlanRepositoryTest {

    private JpaFlightPlanRepository repository;

    @BeforeEach
    void setup() {
        repository = new JpaFlightPlanRepository();
        repository.deleteRegisteredForTests();
    }

    @Test
    void saveRegisteredAndExistsByDesignatorWork() {
        assertFalse(repository.existsByFlightDesignator("AI-JPA"));

        repository.saveRegistered(new FlightPlan(
                "AI-JPA",
                "AI101",
                "CS-ALS01",
                LocalDateTime.of(2026, 6, 1, 14, 0),
                3500,
                "pilot@alsafe.com",
                PlanStatus.DRAFT,
                PlanTestStatus.NOT_TESTED));

        assertTrue(repository.existsByFlightDesignator("ai-jpa"));
    }
}
