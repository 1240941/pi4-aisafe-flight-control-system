package eapli.aicontrol.flightplanmanagement.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
class FlightPlanTest {

    @Test
    void acceptValidPlan() {
        final LocalDateTime departure = LocalDateTime.of(2026, 6, 1, 10, 0);
        final FlightPlan plan = new FlightPlan(
                "AI0801", "OPO-VSE", "CS-ALS01", departure, 3500,
                "pilot@alsafe.com", PlanStatus.DRAFT, PlanTestStatus.NOT_TESTED);

        assertEquals("AI0801", plan.flightDesignator());
        assertEquals(PlanStatus.DRAFT, plan.status());
        assertEquals(PlanTestStatus.NOT_TESTED, plan.testStatus());
    }

    @Test
    void rejectNonPositiveFuel() {
        assertThrows(IllegalArgumentException.class, () -> new FlightPlan(
                "AI0801", "OPO-VSE", "CS-ALS01", LocalDateTime.now(), 0,
                "pilot@alsafe.com", PlanStatus.DRAFT, PlanTestStatus.NOT_TESTED));
    }

    @Test
    void rejectBlankDesignator() {
        assertThrows(IllegalArgumentException.class, () -> new FlightPlan(
                " ", "OPO-VSE", "CS-ALS01", LocalDateTime.now(), 100,
                "pilot@alsafe.com", PlanStatus.DRAFT, PlanTestStatus.NOT_TESTED));
    }

    @Test
    void rejectNullDeparture() {
        assertThrows(NullPointerException.class, () -> new FlightPlan(
                "AI0801", "OPO-VSE", "CS-ALS01", null, 100,
                "pilot@alsafe.com", PlanStatus.DRAFT, PlanTestStatus.NOT_TESTED));
    }

    @Test
    void accessorsExposeAllFields() {
        final LocalDateTime departure = LocalDateTime.of(2026, 7, 1, 8, 15);
        final FlightPlan plan = new FlightPlan(
                "AI0803", "OPO-VSE", "CS-ALS02", departure, 5000,
                "pilot@alsafe.com", PlanStatus.DRAFT, PlanTestStatus.NOT_TESTED);
        assertEquals("CS-ALS02", plan.aircraftRegistration());
        assertEquals(departure, plan.departureDateTime());
        assertEquals(5000, plan.fuelLoad());
        assertEquals("pilot@alsafe.com", plan.pilotEmail());
    }

    @Test
    void validateCanBeCalledExplicitly() {
        final FlightPlan plan = new FlightPlan(
                "AI0802", "OPO-VSE", "CS-ALS01", LocalDateTime.now(), 100,
                "pilot@alsafe.com", PlanStatus.DRAFT, PlanTestStatus.NOT_TESTED);
        assertDoesNotThrow(plan::validate);
    }

    @Test
    void withStatusReturnsNewInstanceWithUpdatedStatuses() {
        final FlightPlan plan = new FlightPlan(
                "AI0802", "OPO-VSE", "CS-ALS01", LocalDateTime.now(), 100,
                "pilot@alsafe.com", PlanStatus.DRAFT, PlanTestStatus.NOT_TESTED);
        final FlightPlan updated = plan.withStatus(PlanStatus.VALIDATED, PlanTestStatus.TESTED);

        assertEquals(PlanStatus.DRAFT, plan.status());
        assertEquals(PlanStatus.VALIDATED, updated.status());
        assertEquals(PlanTestStatus.TESTED, updated.testStatus());
        assertEquals(plan.flightDesignator(), updated.flightDesignator());
    }

}
