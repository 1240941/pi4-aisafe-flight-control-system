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
                "AI0801", "OPO-VSE", "CS-AIS01", departure, 3500,
                "pilot@aisafe.com", PlanStatus.DRAFT, PlanTestStatus.NOT_TESTED);

        assertEquals("AI0801", plan.flightDesignator());
        assertEquals(PlanStatus.DRAFT, plan.status());
        assertEquals(PlanTestStatus.NOT_TESTED, plan.testStatus());
    }

    @Test
    void rejectNonPositiveFuel() {
        assertThrows(IllegalArgumentException.class, () -> new FlightPlan(
                "AI0801", "OPO-VSE", "CS-AIS01", LocalDateTime.now(), 0,
                "pilot@aisafe.com", PlanStatus.DRAFT, PlanTestStatus.NOT_TESTED));
    }

    @Test
    void rejectBlankDesignator() {
        assertThrows(IllegalArgumentException.class, () -> new FlightPlan(
                " ", "OPO-VSE", "CS-AIS01", LocalDateTime.now(), 100,
                "pilot@aisafe.com", PlanStatus.DRAFT, PlanTestStatus.NOT_TESTED));
    }

    @Test
    void rejectNullDeparture() {
        assertThrows(NullPointerException.class, () -> new FlightPlan(
                "AI0801", "OPO-VSE", "CS-AIS01", null, 100,
                "pilot@aisafe.com", PlanStatus.DRAFT, PlanTestStatus.NOT_TESTED));
    }

    @Test
    void accessorsExposeAllFields() {
        final LocalDateTime departure = LocalDateTime.of(2026, 7, 1, 8, 15);
        final FlightPlan plan = new FlightPlan(
                "AI0803", "OPO-VSE", "CS-AIS02", departure, 5000,
                "pilot@aisafe.com", PlanStatus.DRAFT, PlanTestStatus.NOT_TESTED);
        assertEquals("CS-AIS02", plan.aircraftRegistration());
        assertEquals(departure, plan.departureDateTime());
        assertEquals(5000, plan.fuelLoad());
        assertEquals("pilot@aisafe.com", plan.pilotEmail());
    }

    @Test
    void validateCanBeCalledExplicitly() {
        final FlightPlan plan = new FlightPlan(
                "AI0802", "OPO-VSE", "CS-AIS01", LocalDateTime.now(), 100,
                "pilot@aisafe.com", PlanStatus.DRAFT, PlanTestStatus.NOT_TESTED);
        assertDoesNotThrow(plan::validate);
    }

    @Test
    void withStatusReturnsNewInstanceWithUpdatedStatuses() {
        final FlightPlan plan = new FlightPlan(
                "AI0802", "OPO-VSE", "CS-AIS01", LocalDateTime.now(), 100,
                "pilot@aisafe.com", PlanStatus.DRAFT, PlanTestStatus.NOT_TESTED);
        final FlightPlan updated = plan.withStatus(PlanStatus.VALIDATED, PlanTestStatus.TESTED);

        assertEquals(PlanStatus.DRAFT, plan.status());
        assertEquals(PlanStatus.VALIDATED, updated.status());
        assertEquals(PlanTestStatus.TESTED, updated.testStatus());
        assertEquals(plan.flightDesignator(), updated.flightDesignator());
    }

    @Test
    void voidTestDueToWeatherChangeVoidsTestedPlanAndRevertsValidatedStatus() {
        final FlightPlan tested = new FlightPlan(
                "AI9001", "AI101", "CS-AIS01", LocalDateTime.now(), 100,
                "pilot@aisafe.com", PlanStatus.VALIDATED, PlanTestStatus.TESTED);
        final FlightPlan updated = tested.voidTestDueToWeatherChange();

        assertEquals(PlanStatus.DRAFT, updated.status());
        assertEquals(PlanTestStatus.VOIDED_BY_WEATHER, updated.testStatus());
    }

    @Test
    void voidTestDueToWeatherChangeLeavesDraftUntestedUnchanged() {
        final FlightPlan plan = new FlightPlan(
                "AI9002", "AI101", "CS-AIS01", LocalDateTime.now(), 100,
                "pilot@aisafe.com", PlanStatus.DRAFT, PlanTestStatus.NOT_TESTED);
        final FlightPlan updated = plan.voidTestDueToWeatherChange();

        assertEquals(PlanStatus.DRAFT, updated.status());
        assertEquals(PlanTestStatus.NOT_TESTED, updated.testStatus());
    }

    @Test
    void associateWeatherDataIdAppendsReference() {
        final FlightPlan plan = new FlightPlan(
                "AI9003", "AI101", "CS-AIS01", LocalDateTime.now(), 100,
                "pilot@aisafe.com", PlanStatus.DRAFT, PlanTestStatus.NOT_TESTED);
        final FlightPlan updated = plan.associateWeatherDataId(42L);

        assertEquals(java.util.List.of(42L), updated.weatherDataIds());
        assertEquals(java.util.List.of(), plan.weatherDataIds());
    }

    @Test
    void associateWeatherDataIdRejectsNonPositiveId() {
        final FlightPlan plan = new FlightPlan(
                "AI9004", "AI101", "CS-AIS01", LocalDateTime.now(), 100,
                "pilot@aisafe.com", PlanStatus.DRAFT, PlanTestStatus.NOT_TESTED);
        assertThrows(IllegalArgumentException.class, () -> plan.associateWeatherDataId(0));
    }

}
