package eapli.aicontrol.persistence.impl.inmemory;

import eapli.aicontrol.flightroutemanagement.application.FlightRouteRepositoryProvider;
import eapli.aicontrol.flightroutemanagement.repositories.FlightRouteRepository;
import eapli.aicontrol.infrastructure.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FlightRouteRepositoryProviderIntegrationTest {

    @Test
    void getLoadsInMemoryImplementationByDefault() {
        final FlightRouteRepository repo = FlightRouteRepositoryProvider.get();
        assertNotNull(repo);
        assertTrue(repo.getClass().getName().endsWith("InMemoryFlightRouteRepository"));
    }

    @Test
    void factoryExposesFlightRoutesMethod() {
        assertDoesNotThrow(() -> PersistenceContext.repositories().getClass().getMethod("flightRoutes"));
    }
}
