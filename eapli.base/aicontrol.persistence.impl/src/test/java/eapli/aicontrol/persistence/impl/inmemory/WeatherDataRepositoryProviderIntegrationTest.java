package eapli.aicontrol.persistence.impl.inmemory;

import eapli.aicontrol.infrastructure.persistence.PersistenceContext;
import eapli.aicontrol.weatherdatamanagement.application.WeatherDataRepositoryProvider;
import eapli.aicontrol.weatherdatamanagement.repositories.WeatherDataRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WeatherDataRepositoryProviderIntegrationTest {

    @Test
    void getLoadsInMemoryImplementationByDefault() {
        final WeatherDataRepository repo = WeatherDataRepositoryProvider.get();
        assertNotNull(repo);
        assertTrue(repo.getClass().getName().endsWith("InMemoryWeatherDataRepository"));
    }

    @Test
    void factoryExposesWeatherDataMethod() {
        assertDoesNotThrow(() -> PersistenceContext.repositories().getClass().getMethod("weatherData"));
    }
}
