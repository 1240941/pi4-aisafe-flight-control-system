package eapli.aicontrol.flightroutemanagement.application;

import eapli.aicontrol.flightroutemanagement.repositories.FlightRouteRepository;
import eapli.aicontrol.infrastructure.persistence.PersistenceContext;

import java.lang.reflect.Method;

public final class FlightRouteRepositoryProvider {

    private FlightRouteRepositoryProvider() {
    }

    public static FlightRouteRepository get() {
        try {
            final Object factory = PersistenceContext.repositories();
            final Method method = factory.getClass().getMethod("flightRoutes");
            return (FlightRouteRepository) method.invoke(factory);
        } catch (final Exception ex) {
            throw new IllegalStateException(
                    "Unable to load flight route repository from configured RepositoryFactory", ex);
        }
    }
}
