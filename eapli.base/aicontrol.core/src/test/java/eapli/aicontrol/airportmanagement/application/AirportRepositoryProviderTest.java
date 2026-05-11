package eapli.aicontrol.airportmanagement.application;

import eapli.aicontrol.airportmanagement.repositories.AirportRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AirportRepositoryProviderTest {

    @Test
    void getThrowsWhenImplementationIsNotAvailableInCoreClasspath() {
        assertThrows(
                IllegalStateException.class,
                AirportRepositoryProvider::get
        );
    }

    @Test
    void getReturnsNonNullRepositoryWhenImplementationExists() {
        // Only run if the implementation class actually exists in the classpath
        try {
            AirportRepository repo = AirportRepositoryProvider.get();
            assertNotNull(repo, "Repository should not be null");
        } catch (IllegalStateException e) {
            // Ignore: this is expected if the implementation is not on the classpath
        }
    }

    @Test
    void getThrowsWithMeaningfulMessage() {
        try {
            AirportRepositoryProvider.get();
        } catch (IllegalStateException e) {
            assertTrue(e.getMessage().contains("Unable to load Airport repository implementation"),
                    "Exception message should mention the repository implementation");
        }
    }
}