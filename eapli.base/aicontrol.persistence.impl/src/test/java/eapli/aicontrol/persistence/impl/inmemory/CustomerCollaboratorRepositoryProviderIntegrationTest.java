package eapli.aicontrol.persistence.impl.inmemory;

import eapli.aicontrol.collaboratormanagement.application.CustomerCollaboratorRepositoryProvider;
import eapli.aicontrol.collaboratormanagement.repositories.CustomerCollaboratorRepository;
import eapli.aicontrol.infrastructure.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CustomerCollaboratorRepositoryProviderIntegrationTest {

    @Test
    void getLoadsInMemoryImplementationByDefault() {
        final CustomerCollaboratorRepository repo = CustomerCollaboratorRepositoryProvider.get();
        assertNotNull(repo);
        assertTrue(repo.getClass().getName().endsWith("InMemoryCustomerCollaboratorRepository"));
    }

    @Test
    void factoryExposesCustomerCollaboratorsMethod() {
        assertDoesNotThrow(() -> PersistenceContext.repositories().getClass().getMethod("customerCollaborators"));
    }
}
