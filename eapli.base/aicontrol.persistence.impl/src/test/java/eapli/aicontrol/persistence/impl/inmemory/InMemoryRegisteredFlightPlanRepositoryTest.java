package eapli.aicontrol.persistence.impl.inmemory;

import eapli.aicontrol.flightplanmanagement.domain.FlightPlan;
import eapli.aicontrol.flightplanmanagement.domain.PlanStatus;
import eapli.aicontrol.flightplanmanagement.domain.PlanTestStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryRegisteredFlightPlanRepositoryTest {

    private InMemoryFlightPlanRepository repository;

    @BeforeEach
    void setup() {
        repository = new InMemoryFlightPlanRepository();
    }

    @Test
    void saveRegisteredAndExistsByDesignatorWork() {
        assertFalse(repository.existsByFlightDesignator("AI0801"));

        repository.saveRegistered(new FlightPlan(
                "AI0801",
                "AI101",
                "CS-ALS01",
                LocalDateTime.of(2026, 6, 1, 14, 0),
                3500,
                "pilot@alsafe.com",
                PlanStatus.DRAFT,
                PlanTestStatus.NOT_TESTED));

        assertTrue(repository.existsByFlightDesignator("ai0801"));
    }
}
