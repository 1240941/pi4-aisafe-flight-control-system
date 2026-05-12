package eapli.aicontrol.airportmanagement.application;

import eapli.aicontrol.airportmanagement.repositories.AirportRepository;
import eapli.aicontrol.infrastructure.persistence.PersistenceContext;

import java.lang.reflect.Method;

public final class AirportRepositoryProvider {

    private AirportRepositoryProvider() {
    }

    public static AirportRepository get() {
        try {
            final Object factory = PersistenceContext.repositories();
            final Method method = factory.getClass().getMethod("airports");
            return (AirportRepository) method.invoke(factory);
        } catch (final Exception ex) {
            throw new IllegalStateException(
                    "Unable to load Airport repository from configured RepositoryFactory", ex);
        }
    }
}