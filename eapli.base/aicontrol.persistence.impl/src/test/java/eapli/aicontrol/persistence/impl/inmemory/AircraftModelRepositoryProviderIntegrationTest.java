package eapli.aicontrol.persistence.impl.inmemory;

import eapli.aicontrol.aircraftmodelmanagement.application.AircraftModelRepositoryProvider;
import eapli.aicontrol.aircraftmodelmanagement.repositories.AircraftModelRepository;
import eapli.aicontrol.infrastructure.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AircraftModelRepositoryProviderIntegrationTest {

    @Test
    void getLoadsInMemoryImplementationByDefault() {
        final AircraftModelRepository repo = AircraftModelRepositoryProvider.get();
        assertNotNull(repo);
        assertTrue(repo.getClass().getName().endsWith("InMemoryAircraftModelRepository"));
    }

    @Test
    void factoryExposesAircraftModelsMethod() {
        assertDoesNotThrow(() -> PersistenceContext.repositories().getClass().getMethod("aircraftModels"));
    }
}
