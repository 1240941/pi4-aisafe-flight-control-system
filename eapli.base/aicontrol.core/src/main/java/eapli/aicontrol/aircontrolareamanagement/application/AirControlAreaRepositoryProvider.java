package eapli.aicontrol.aircontrolareamanagement.application;

import eapli.aicontrol.aircontrolareamanagement.repositories.AirControlAreaRepository;
import eapli.aicontrol.infrastructure.persistence.PersistenceContext;

import java.lang.reflect.Method;

public final class AirControlAreaRepositoryProvider {

    private AirControlAreaRepositoryProvider() {
    }

    public static AirControlAreaRepository get() {
        try {
            final Object factory = PersistenceContext.repositories();
            final Method method = factory.getClass().getMethod("airControlAreas");
            return (AirControlAreaRepository) method.invoke(factory);
        } catch (final Exception ex) {
            throw new IllegalStateException(
                    "Unable to load AirControlArea repository from configured RepositoryFactory", ex);
        }
    }
}