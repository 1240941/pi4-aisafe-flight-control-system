package eapli.aicontrol.persistence.impl.jpa;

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

    @Test
    void existsRegisteredDepartureStrictlyAfterUsesRegisteredPlans() {
        repository.saveRegistered(new FlightPlan(
                "AI9003",
                "AL201",
                "CS-ALS01",
                LocalDateTime.of(2026, 8, 2, 9, 0),
                1000,
                "pilot@alsafe.com",
                PlanStatus.DRAFT,
                PlanTestStatus.NOT_TESTED));

        assertTrue(repository.existsRegisteredDepartureStrictlyAfter("AL201", LocalDate.of(2026, 8, 1)));
        assertFalse(repository.existsRegisteredDepartureStrictlyAfter("AL201", LocalDate.of(2026, 8, 2)));
    }

    @Test
    void existsAssignedToPilotEmailChecksRegisteredPlans() {
        assertFalse(repository.existsAssignedToPilotEmail("pilot@alsafe.com"));

        repository.saveRegistered(new FlightPlan(
                "AI-JPA2",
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
        assertTrue(repository.findRegisteredByFlightDesignator("AI-JPA3").isEmpty());

        final FlightPlan saved = repository.saveRegistered(new FlightPlan(
                "AI-JPA3",
                "AI101",
                "CS-ALS01",
                LocalDateTime.of(2026, 6, 1, 14, 0),
                3500,
                "pilot@alsafe.com",
                PlanStatus.DRAFT,
                PlanTestStatus.NOT_TESTED));

        final FlightPlan found = repository.findRegisteredByFlightDesignator("ai-jpa3").orElseThrow();
        assertEquals(saved.flightDesignator(), found.flightDesignator());
        assertEquals(saved.routeName(), found.routeName());
        assertEquals(saved.pilotEmail(), found.pilotEmail());
        assertTrue(repository.findRegisteredByFlightDesignator("UNKNOWN").isEmpty());
        assertTrue(repository.findRegisteredByFlightDesignator(null).isEmpty());
        assertTrue(repository.findRegisteredByFlightDesignator("  ").isEmpty());
    }
}
