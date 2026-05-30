package eapli.aicontrol.flightroutemanagement.application;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class FlightRouteRepositoryProviderTest {

    @Test
    void getFailsWithoutPersistenceContext() {
        assertThrows(IllegalStateException.class, FlightRouteRepositoryProvider::get);
    }
}
