package eapli.aicontrol.pilotmanagement.application;

import eapli.aicontrol.infrastructure.persistence.PersistenceContext;
import eapli.aicontrol.pilotmanagement.repositories.PilotRepository;

import java.lang.reflect.Method;

public final class PilotRepositoryProvider {

    private PilotRepositoryProvider() {
    }

    public static PilotRepository get() {
        try {
            final Object factory = PersistenceContext.repositories();
            final Method method = factory.getClass().getMethod("pilots");
            return (PilotRepository) method.invoke(factory);
        } catch (final Exception ex) {
            throw new IllegalStateException(
                    "Unable to load Pilot repository from configured RepositoryFactory", ex);
        }
    }
}