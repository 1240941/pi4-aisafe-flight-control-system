package eapli.aicontrol.reporting.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ReportValueObjectsTest {

    @Test
    void areaCodeTrimsAndExposesValue() {
        final AreaCode code = new AreaCode(" PT_NORTH ");
        assertEquals("PT_NORTH", code.code());
        assertEquals(code, new AreaCode("PT_NORTH"));
        assertNotEquals(code, new AreaCode("PT_SOUTH"));
    }

    @Test
    void areaCodeRejectsBlank() {
        assertThrows(IllegalArgumentException.class, () -> new AreaCode(" "));
    }

    @Test
    void userEmailTrimsAndExposesAddress() {
        final UserEmail email = new UserEmail(" fco@aicontrol.local ");
        assertEquals("fco@aicontrol.local", email.address());
        assertEquals(email, new UserEmail("fco@aicontrol.local"));
        assertNotEquals(email, new UserEmail("other@aicontrol.local"));
    }

    @Test
    void userEmailRejectsBlank() {
        assertThrows(IllegalArgumentException.class, () -> new UserEmail(null));
    }

    @Test
    void flightDesignatorTrimsAndExposesValue() {
        final FlightDesignator designator = new FlightDesignator(" AL1121 ");
        assertEquals("AL1121", designator.designator());
        assertEquals(designator, new FlightDesignator("AL1121"));
        assertNotEquals(designator, new FlightDesignator("AL1122"));
    }

    @Test
    void flightDesignatorRejectsBlank() {
        assertThrows(IllegalArgumentException.class, () -> new FlightDesignator(""));
    }

    @Test
    void simulationViolationSummaryExposesCounters() {
        final SimulationViolationSummary summary =
                new SimulationViolationSummary(3, 1, 2, 1);
        assertEquals(3, summary.simulationsInPeriod());
        assertEquals(1, summary.simulationsFailed());
        assertEquals(2, summary.lossOfSeparationEvents());
        assertEquals(1, summary.predictedConflictEvents());
        assertEquals(summary, new SimulationViolationSummary(3, 1, 2, 1));
        assertNotEquals(summary, SimulationViolationSummary.empty());
    }

    @Test
    void simulationViolationSummaryRejectsNegativeCounters() {
        assertThrows(IllegalArgumentException.class,
                () -> new SimulationViolationSummary(-1, 0, 0, 0));
    }

    @Test
    void emptyViolationSummaryIsZeroed() {
        final SimulationViolationSummary empty = SimulationViolationSummary.empty();
        assertEquals(0, empty.simulationsInPeriod());
        assertEquals(0, empty.simulationsFailed());
    }

    @Test
    void valueObjectHashCodesAreStable() {
        assertEquals(new AreaCode("PT_NORTH").hashCode(), new AreaCode("PT_NORTH").hashCode());
        assertEquals(new UserEmail("fco@x.com").hashCode(), new UserEmail("fco@x.com").hashCode());
        assertEquals(new FlightDesignator("AL1").hashCode(), new FlightDesignator("AL1").hashCode());
        assertEquals(new SimulationViolationSummary(1, 0, 0, 0).hashCode(),
                new SimulationViolationSummary(1, 0, 0, 0).hashCode());
    }

    @Test
    void equalsRejectsDifferentTypes() {
        final AreaCode code = new AreaCode("PT_NORTH");
        assertNotEquals(code, "PT_NORTH");
    }
}
