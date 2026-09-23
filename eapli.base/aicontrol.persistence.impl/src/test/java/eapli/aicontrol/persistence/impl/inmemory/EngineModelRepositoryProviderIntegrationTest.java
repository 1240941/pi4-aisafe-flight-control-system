package eapli.aicontrol.persistence.impl.inmemory;

import eapli.aicontrol.enginemodelmanagement.application.EngineModelRepositoryProvider;
import eapli.aicontrol.enginemodelmanagement.repositories.EngineModelRepository;
import eapli.aicontrol.infrastructure.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EngineModelRepositoryProviderIntegrationTest {

    @Test
    void getLoadsInMemoryImplementationByDefault() {
        final EngineModelRepository repo = EngineModelRepositoryProvider.get();
        assertNotNull(repo);
        assertTrue(repo.getClass().getName().endsWith("InMemoryEngineModelRepository"));
    }

    @Test
    void factoryExposesEngineModelsMethod() {
        assertDoesNotThrow(() -> PersistenceContext.repositories().getClass().getMethod("engineModels"));
    }
}
