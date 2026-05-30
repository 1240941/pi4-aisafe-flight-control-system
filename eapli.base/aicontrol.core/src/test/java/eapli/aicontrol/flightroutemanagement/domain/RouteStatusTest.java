package eapli.aicontrol.flightroutemanagement.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RouteStatusTest {

    @Test
    void exposesExpectedValues() {
        assertEquals(2, RouteStatus.values().length);
        assertEquals(RouteStatus.ACTIVE, RouteStatus.valueOf("ACTIVE"));
        assertEquals(RouteStatus.SUSPENDED, RouteStatus.valueOf("SUSPENDED"));
    }
}
