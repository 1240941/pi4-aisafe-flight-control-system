package eapli.aicontrol.aircraftmodelmanagement.application;

import eapli.aicontrol.aircraftmodelmanagement.repositories.AircraftModelRepository;
import eapli.aicontrol.infrastructure.persistence.PersistenceContext;

import java.lang.reflect.Method;

public final class AircraftModelRepositoryProvider {
    private AircraftModelRepositoryProvider() {
    }

    public static AircraftModelRepository get() {
        try {
            final Object factory = PersistenceContext.repositories();
            final Method method = factory.getClass().getMethod("aircraftModels");
            return (AircraftModelRepository) method.invoke(factory);
        } catch (final Exception ex) {
            throw new IllegalStateException("Unable to load aircraft model repository from configured RepositoryFactory", ex);
        }
    }
}
