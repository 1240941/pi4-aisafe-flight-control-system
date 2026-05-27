package eapli.aicontrol.flightplanmanagement.application;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class FlightPlanRepositoryProviderTest {

    @Test
    void getThrowsWhenImplementationIsNotAvailableInCoreClasspath() {
        assertThrows(IllegalStateException.class, FlightPlanRepositoryProvider::get);
    }
}
