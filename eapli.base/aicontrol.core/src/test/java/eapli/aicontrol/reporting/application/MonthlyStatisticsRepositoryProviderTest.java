package eapli.aicontrol.reporting.application;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MonthlyStatisticsRepositoryProviderTest {

    @Test
    void getFailsWithoutPersistenceContext() {
        assertThrows(IllegalStateException.class, MonthlyStatisticsRepositoryProvider::get);
    }

    @Test
    void getThrowsWithMeaningfulMessage() {
        try {
            MonthlyStatisticsRepositoryProvider.get();
        } catch (final IllegalStateException e) {
            assertTrue(e.getMessage().contains("Unable to load monthly statistics repository"),
                    "Exception message should mention the monthly statistics repository");
        }
    }
}
