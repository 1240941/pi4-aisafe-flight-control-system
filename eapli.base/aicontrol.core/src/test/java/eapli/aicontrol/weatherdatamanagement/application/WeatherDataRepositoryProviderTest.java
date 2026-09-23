package eapli.aicontrol.weatherdatamanagement.application;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class WeatherDataRepositoryProviderTest {

    @Test
    void getThrowsWhenImplementationIsNotAvailableInCoreClasspath() {
        assertThrows(IllegalStateException.class, WeatherDataRepositoryProvider::get);
    }
}
