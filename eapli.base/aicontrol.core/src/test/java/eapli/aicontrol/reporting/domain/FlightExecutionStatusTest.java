package eapli.aicontrol.reporting.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FlightExecutionStatusTest {

    @Test
    void createsValidFlightExecutionStatus() {
        final FlightExecutionStatus status =
                new FlightExecutionStatus(101, "LIS-PORTO", "COMPLETED");

        assertEquals(101, status.flightNumber());
        assertEquals("LIS-PORTO", status.route());
        assertEquals("COMPLETED", status.status());
    }

    @Test
    void storesValuesExactlyAsProvided() {
        final FlightExecutionStatus status =
                new FlightExecutionStatus(0, "", "");

        assertEquals(0, status.flightNumber());
        assertEquals("", status.route());
        assertEquals("", status.status());
    }

    @Test
    void supportsMultipleDistinctInstances() {
        final FlightExecutionStatus s1 =
                new FlightExecutionStatus(1, "A-B", "OK");

        final FlightExecutionStatus s2 =
                new FlightExecutionStatus(2, "A-B", "OK");

        assertNotEquals(s1.flightNumber(), s2.flightNumber());
        assertEquals(s1.route(), s2.route());
        assertEquals(s1.status(), s2.status());
    }

    @Test
    void classHasNoMutation() {
        final FlightExecutionStatus status =
                new FlightExecutionStatus(42, "X-Y", "FAILED");

        assertEquals(42, status.flightNumber());
        assertEquals("X-Y", status.route());
        assertEquals("FAILED", status.status());

        // no setters exist → values must remain stable
        assertEquals(42, status.flightNumber());
        assertEquals("X-Y", status.route());
        assertEquals("FAILED", status.status());
    }
}