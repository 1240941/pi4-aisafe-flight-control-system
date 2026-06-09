package eapli.aicontrol.reporting.application;

import eapli.aicontrol.infrastructure.persistence.PersistenceContext;
import eapli.aicontrol.reporting.repositories.MonthlyStatisticsRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MonthlyStatisticsRepositoryProviderIntegrationTest {

    @Test
    void getLoadsInMemoryImplementationByDefault() {
        final MonthlyStatisticsRepository repo = MonthlyStatisticsRepositoryProvider.get();
        assertNotNull(repo);
        assertTrue(repo.getClass().getName().endsWith("InMemoryMonthlyStatisticsRepository"));
    }

    @Test
    void factoryExposesMonthlyStatisticsMethod() {
        assertDoesNotThrow(() -> PersistenceContext.repositories().getClass().getMethod("monthlyStatistics"));
    }
}
