package eapli.aicontrol.enginemodelmanagement.application;

import eapli.aicontrol.infrastructure.persistence.PersistenceContext;
import eapli.aicontrol.enginemodelmanagement.repositories.EngineModelRepository;

import java.lang.reflect.Method;

public final class EngineModelRepositoryProvider {
    private EngineModelRepositoryProvider() {
    }

    public static EngineModelRepository get() {
        try {
            final Object factory = PersistenceContext.repositories();
            final Method method = factory.getClass().getMethod("engineModels");
            return (EngineModelRepository) method.invoke(factory);
        } catch (final Exception ex) {
            throw new IllegalStateException("Unable to load engine model repository from configured RepositoryFactory", ex);
        }
    }
}
