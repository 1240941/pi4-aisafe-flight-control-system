package eapli.aicontrol.persistence.impl.inmemory;

import eapli.aicontrol.infrastructure.persistence.PersistenceContext;
import eapli.aicontrol.pilotmanagement.application.PilotRepositoryProvider;
import eapli.aicontrol.pilotmanagement.repositories.PilotRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PilotRepositoryProviderIntegrationTest {

    @Test
    void getLoadsInMemoryImplementationByDefault() {
        final PilotRepository repo = PilotRepositoryProvider.get();
        assertNotNull(repo);
        assertTrue(repo.getClass().getName().endsWith("InMemoryPilotRepository"));
    }

    @Test
    void factoryExposesPilotsMethod() {
        assertDoesNotThrow(() -> PersistenceContext.repositories().getClass().getMethod("pilots"));
    }
}
