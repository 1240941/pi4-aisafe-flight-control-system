package eapli.aicontrol.weatherdatamanagement.application;

import eapli.aicontrol.infrastructure.persistence.PersistenceContext;
import eapli.aicontrol.weatherdatamanagement.repositories.WeatherDataRepository;

import java.lang.reflect.Method;

public final class WeatherDataRepositoryProvider {
    private WeatherDataRepositoryProvider() {
    }

    public static WeatherDataRepository get() {
        try {
            final Object factory = PersistenceContext.repositories();
            final Method method = factory.getClass().getMethod("weatherData");
            return (WeatherDataRepository) method.invoke(factory);
        } catch (final Exception ex) {
            throw new IllegalStateException("Unable to load weather data repository from configured RepositoryFactory", ex);
        }
    }
}
