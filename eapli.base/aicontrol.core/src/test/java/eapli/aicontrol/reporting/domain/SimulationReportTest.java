package eapli.aicontrol.reporting.domain;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SimulationReportTest {

    @Test
    void createsValidSimulationReport() {
        final FlightExecutionStatus f1 =
                new FlightExecutionStatus(1, "A-B", "OK");

        final FlightExecutionStatus f2 =
                new FlightExecutionStatus(2, "C-D", "FAILED");

        final SafetyViolation v1 =
                new SafetyViolation("SEPARATION", 10.0, 1, 1, 2, 2);

        final SimulationReport report =
                new SimulationReport(
                        true,
                        2,
                        List.of(f1, f2),
                        List.of(v1)
                );

        assertTrue(report.passed());
        assertEquals(2, report.totalFlights());
        assertEquals(2, report.flightStatuses().size());
        assertEquals(1, report.violations().size());
    }

    @Test
    void defensiveCopyPreventsExternalModification() {
        final FlightExecutionStatus f1 =
                new FlightExecutionStatus(1, "A-B", "OK");

        final SafetyViolation v1 =
                new SafetyViolation("TYPE", 1.0, 0, 0, 0, 0);

        final var flights = new java.util.ArrayList<FlightExecutionStatus>();
        flights.add(f1);

        final var violations = new java.util.ArrayList<SafetyViolation>();
        violations.add(v1);

        final SimulationReport report =
                new SimulationReport(true, 1, flights, violations);

        flights.add(new FlightExecutionStatus(2, "X-Y", "OK"));
        violations.add(new SafetyViolation("NEW", 2.0, 0, 0, 0, 0));

        // report must be unaffected due to List.copyOf()
        assertEquals(1, report.flightStatuses().size());
        assertEquals(1, report.violations().size());
    }

    @Test
    void returnedListsAreUnmodifiable() {
        final SimulationReport report =
                new SimulationReport(
                        true,
                        0,
                        List.of(),
                        List.of()
                );

        assertThrows(UnsupportedOperationException.class,
                () -> report.flightStatuses().add(
                        new FlightExecutionStatus(1, "A-B", "OK")
                ));

        assertThrows(UnsupportedOperationException.class,
                () -> report.violations().add(
                        new SafetyViolation("T", 1, 0, 0, 0, 0)
                ));
    }
}