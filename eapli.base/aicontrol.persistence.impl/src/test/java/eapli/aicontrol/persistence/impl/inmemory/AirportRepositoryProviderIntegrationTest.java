package eapli.aicontrol.persistence.impl.inmemory;

import eapli.aicontrol.airportmanagement.application.AirportRepositoryProvider;
import eapli.aicontrol.airportmanagement.repositories.AirportRepository;
import eapli.aicontrol.infrastructure.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AirportRepositoryProviderIntegrationTest {

    @Test
    void getLoadsInMemoryImplementationByDefault() {
        final AirportRepository repo = AirportRepositoryProvider.get();
        assertNotNull(repo);
        assertTrue(repo.getClass().getName().endsWith("InMemoryAirportRepository"));
    }

    @Test
    void factoryExposesAirportsMethod() {
        assertDoesNotThrow(() -> PersistenceContext.repositories().getClass().getMethod("airports"));
    }
}
