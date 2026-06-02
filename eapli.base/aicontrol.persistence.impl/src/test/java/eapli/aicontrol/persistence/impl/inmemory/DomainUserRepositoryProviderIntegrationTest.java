package eapli.aicontrol.usermanagement.repositories;

import eapli.aicontrol.infrastructure.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DomainUserRepositoryProviderIntegrationTest {

    @Test
    void getLoadsInMemoryImplementationByDefault() {
        final DomainUserRepository repo = DomainUserRepositoryProvider.get();
        assertNotNull(repo);
        assertTrue(repo.getClass().getName().endsWith("InMemoryDomainUserRepository"));
    }

    @Test
    void factoryExposesDomainUsersMethod() {
        assertDoesNotThrow(() -> PersistenceContext.repositories().getClass().getMethod("domainUsers"));
    }
}
