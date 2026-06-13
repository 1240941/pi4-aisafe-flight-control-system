package eapli.aicontrol.persistence.impl.inmemory;

import eapli.aicontrol.aircontrolareamanagement.application.AirControlAreaRepositoryProvider;
import eapli.aicontrol.aircontrolareamanagement.repositories.AirControlAreaRepository;
import eapli.aicontrol.infrastructure.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AirControlAreaRepositoryProviderIntegrationTest {

    @Test
    void getLoadsInMemoryImplementationByDefault() {
        final AirControlAreaRepository repo = AirControlAreaRepositoryProvider.get();
        assertNotNull(repo);
        assertTrue(repo.getClass().getName().endsWith("InMemoryAirControlAreaRepository"));
    }

    @Test
    void factoryExposesAirControlAreasMethod() {
        assertDoesNotThrow(() -> PersistenceContext.repositories().getClass().getMethod("airControlAreas"));
    }
}
