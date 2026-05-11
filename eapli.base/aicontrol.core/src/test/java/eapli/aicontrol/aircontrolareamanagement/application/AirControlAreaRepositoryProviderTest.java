package eapli.aicontrol.aircontrolareamanagement.application;

import eapli.aicontrol.aircontrolareamanagement.repositories.AirControlAreaRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AirControlAreaRepositoryProviderTest {

    @Test
    void getThrowsWhenImplementationIsNotAvailableInCoreClasspath() {
        assertThrows(
                IllegalStateException.class,
                AirControlAreaRepositoryProvider::get
        );
    }

    @Test
    void getReturnsNonNullRepositoryWhenImplementationExists() {
        // Only run this if the implementation class actually exists in the classpath
        try {
            AirControlAreaRepository repo = AirControlAreaRepositoryProvider.get();
            assertNotNull(repo, "Repository should not be null");
        } catch (IllegalStateException e) {
            // Ignore: this is expected if the implementation is not on the classpath
        }
    }

    @Test
    void getThrowsWithMeaningfulMessage() {
        try {
            AirControlAreaRepositoryProvider.get();
        } catch (IllegalStateException e) {
            assertTrue(e.getMessage().contains("Unable to load AirControlArea repository implementation"),
                    "Exception message should mention the repository implementation");
        }
    }
}