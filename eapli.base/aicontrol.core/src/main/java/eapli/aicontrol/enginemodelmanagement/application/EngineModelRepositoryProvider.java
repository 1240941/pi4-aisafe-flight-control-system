package eapli.aicontrol.enginemodelmanagement.application;

import eapli.aicontrol.enginemodelmanagement.repositories.EngineModelRepository;

public final class EngineModelRepositoryProvider {
    private static final String DEFAULT_IMPL = "eapli.aicontrol.persistence.impl.h2.H2EngineModelRepository";

    private EngineModelRepositoryProvider() {
    }

    public static EngineModelRepository get() {
        try {
            final Object instance = Class.forName(DEFAULT_IMPL).getDeclaredConstructor().newInstance();
            return (EngineModelRepository) instance;
        } catch (final Exception ex) {
            throw new IllegalStateException("Unable to load engine model repository implementation: " + DEFAULT_IMPL, ex);
        }
    }
}
