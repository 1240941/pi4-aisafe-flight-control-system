package eapli.aicontrol.flightroutemanagement.application;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FlightRouteRepositoryProviderTest {

    @Test
    void getFailsWithoutPersistenceContext() {
        assertThrows(IllegalStateException.class, FlightRouteRepositoryProvider::get);
    }

    @Test
    void getThrowsWithMeaningfulMessage() {
        try {
            FlightRouteRepositoryProvider.get();
        } catch (final IllegalStateException e) {
            assertTrue(e.getMessage().contains("Unable to load flight route repository"),
                    "Exception message should mention the flight route repository");
        }
    }
}
