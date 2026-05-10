package eapli.aicontrol.fleetmanagement.application;

import eapli.aicontrol.fleetmanagement.repositories.FleetAircraftRepository;
import eapli.aicontrol.infrastructure.persistence.PersistenceContext;

import java.lang.reflect.Method;

public final class FleetAircraftRepositoryProvider {
    private FleetAircraftRepositoryProvider() {}

    public static FleetAircraftRepository get() {
        try {
            final Object factory = PersistenceContext.repositories();
            final Method method = factory.getClass().getMethod("fleetAircraft");
            return (FleetAircraftRepository) method.invoke(factory);
        } catch (final Exception ex) {
            throw new IllegalStateException("Unable to load fleet aircraft repository from configured RepositoryFactory", ex);
        }
    }
}
