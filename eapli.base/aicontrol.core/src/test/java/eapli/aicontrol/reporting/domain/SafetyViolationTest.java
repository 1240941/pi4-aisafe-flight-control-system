package eapli.aicontrol.reporting.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SafetyViolationTest {

    @Test
    void createsValidSafetyViolation() {
        final SafetyViolation v =
                new SafetyViolation(
                        "SEPARATION_BREACH",
                        120.5,
                        41.1,
                        -8.6,
                        41.2,
                        -8.7
                );

        assertEquals("SEPARATION_BREACH", v.type());
        assertEquals(120.5, v.simulatedTimeSeconds());
        assertEquals(41.1, v.latitudeA());
        assertEquals(-8.6, v.longitudeA());
        assertEquals(41.2, v.latitudeB());
        assertEquals(-8.7, v.longitudeB());
    }

    @Test
    void supportsZeroAndBoundaryValues() {
        final SafetyViolation v =
                new SafetyViolation(
                        "",
                        0.0,
                        0.0,
                        0.0,
                        0.0,
                        0.0
                );

        assertEquals("", v.type());
        assertEquals(0.0, v.simulatedTimeSeconds());
        assertEquals(0.0, v.latitudeA());
        assertEquals(0.0, v.longitudeA());
        assertEquals(0.0, v.latitudeB());
        assertEquals(0.0, v.longitudeB());
    }
}