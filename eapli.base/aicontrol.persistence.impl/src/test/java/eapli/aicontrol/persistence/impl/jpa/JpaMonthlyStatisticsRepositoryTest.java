package eapli.aicontrol.persistence.impl.jpa;

import eapli.aicontrol.flightplanmanagement.domain.FlightPlan;
import eapli.aicontrol.flightplanmanagement.domain.PlanStatus;
import eapli.aicontrol.flightplanmanagement.domain.PlanTestStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JpaMonthlyStatisticsRepositoryTest {

    private JpaFlightPlanRepository flightPlans;
    private JpaMonthlyStatisticsRepository repository;

    @BeforeEach
    void setUp() {
        flightPlans = new JpaFlightPlanRepository();
        flightPlans.deleteRegisteredForTests();
        repository = new JpaMonthlyStatisticsRepository();
    }

    @Test
    void countRegisteredPlansByPeriodAndStatusForArea() {
        flightPlans.saveRegistered(new FlightPlan(
                "AI-JPA-112",
                "AI101",
                "CS-AIS01",
                LocalDateTime.of(2026, 6, 5, 12, 0),
                3500,
                "pilot@aisafe.com",
                PlanStatus.DRAFT,
                PlanTestStatus.NOT_TESTED));

        assertEquals(0L, repository.countDeparturesInPeriod("PT_NORTH", 2026, 6));
        assertEquals(0L, repository.countRegisteredPlansByStatusInPeriod("PT_NORTH", 2026, 6).get(PlanStatus.DRAFT));
        assertEquals(0L, repository.countRegisteredPlansByStatusInPeriod("PT_NORTH", 2026, 6).get(PlanStatus.VALIDATED));
    }

    @Test
    void rejectsBlankAreaCode() {
        assertThrows(IllegalArgumentException.class, () -> repository.countActiveRoutes(" "));
    }
}
