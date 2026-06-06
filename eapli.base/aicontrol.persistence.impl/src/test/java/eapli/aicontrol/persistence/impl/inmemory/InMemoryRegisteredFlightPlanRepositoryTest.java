package eapli.aicontrol.persistence.impl.inmemory;

import eapli.aicontrol.flightplanmanagement.domain.FlightPlan;
import eapli.aicontrol.flightplanmanagement.domain.PlanStatus;
import eapli.aicontrol.flightplanmanagement.domain.PlanTestStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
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

    @Test
    void existsRegisteredDepartureStrictlyAfterWhenDepartureAfterDate() {
        repository.saveRegistered(new FlightPlan(
                "AI9001",
                "AL101",
                "CS-ALS01",
                LocalDateTime.of(2026, 8, 2, 9, 0),
                1000,
                "pilot@alsafe.com",
                PlanStatus.DRAFT,
                PlanTestStatus.NOT_TESTED));

        assertTrue(repository.existsRegisteredDepartureStrictlyAfter("AL101", LocalDate.of(2026, 8, 1)));
        assertFalse(repository.existsRegisteredDepartureStrictlyAfter("AL101", LocalDate.of(2026, 8, 2)));
    }

    @Test
    void existsAssignedToPilotEmailChecksRegisteredPlansOnly() {
        assertFalse(repository.existsAssignedToPilotEmail("pilot@alsafe.com"));

        repository.saveRegistered(new FlightPlan(
                "AI0801",
                "AI101",
                "CS-ALS01",
                LocalDateTime.of(2026, 6, 1, 14, 0),
                3500,
                "pilot@alsafe.com",
                PlanStatus.DRAFT,
                PlanTestStatus.NOT_TESTED));

        assertTrue(repository.existsAssignedToPilotEmail("PILOT@ALSAFE.COM"));
        assertFalse(repository.existsAssignedToPilotEmail("other@alsafe.com"));
    }

    @Test
    void existsAssignedToPilotEmailReturnsFalseForBlankEmail() {
        assertFalse(repository.existsAssignedToPilotEmail(null));
        assertFalse(repository.existsAssignedToPilotEmail("   "));
    }

    @Test
    void findRegisteredByFlightDesignatorReturnsSavedPlan() {
        assertTrue(repository.findRegisteredByFlightDesignator("AI0801").isEmpty());

        final FlightPlan saved = repository.saveRegistered(new FlightPlan(
                "AI0801",
                "AI101",
                "CS-ALS01",
                LocalDateTime.of(2026, 6, 1, 14, 0),
                3500,
                "pilot@alsafe.com",
                PlanStatus.DRAFT,
                PlanTestStatus.NOT_TESTED));

        assertEquals(saved, repository.findRegisteredByFlightDesignator("ai0801").orElseThrow());
        assertTrue(repository.findRegisteredByFlightDesignator("UNKNOWN").isEmpty());
        assertTrue(repository.findRegisteredByFlightDesignator(null).isEmpty());
        assertTrue(repository.findRegisteredByFlightDesignator("  ").isEmpty());
    }
}
