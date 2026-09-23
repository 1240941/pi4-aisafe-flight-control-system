package eapli.aicontrol.persistence.impl.inmemory;

import eapli.aicontrol.airtransportcompanymanagement.application.AirTransportCompanyRepositoryProvider;
import eapli.aicontrol.airtransportcompanymanagement.repositories.AirTransportCompanyRepository;
import eapli.aicontrol.infrastructure.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AirTransportCompanyRepositoryProviderIntegrationTest {

    @Test
    void getLoadsInMemoryImplementationByDefault() {
        final AirTransportCompanyRepository repo = AirTransportCompanyRepositoryProvider.get();
        assertNotNull(repo);
        assertTrue(repo.getClass().getName().endsWith("InMemoryAirTransportCompanyRepository"));
    }

    @Test
    void factoryExposesAirTransportCompaniesMethod() {
        assertDoesNotThrow(() -> PersistenceContext.repositories().getClass().getMethod("airTransportCompanies"));
    }
}
