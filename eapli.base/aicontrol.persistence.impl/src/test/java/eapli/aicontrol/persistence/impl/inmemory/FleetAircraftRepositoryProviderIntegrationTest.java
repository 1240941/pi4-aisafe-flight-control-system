package eapli.aicontrol.persistence.impl.inmemory;

import eapli.aicontrol.fleetmanagement.application.FleetAircraftRepositoryProvider;
import eapli.aicontrol.fleetmanagement.repositories.FleetAircraftRepository;
import eapli.aicontrol.infrastructure.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FleetAircraftRepositoryProviderIntegrationTest {

    @Test
    void getLoadsInMemoryImplementationByDefault() {
        final FleetAircraftRepository repo = FleetAircraftRepositoryProvider.get();
        assertNotNull(repo);
        assertTrue(repo.getClass().getName().endsWith("InMemoryFleetAircraftRepository"));
    }

    @Test
    void factoryExposesFleetAircraftMethod() {
        assertDoesNotThrow(() -> PersistenceContext.repositories().getClass().getMethod("fleetAircraft"));
    }
}
