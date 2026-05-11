package eapli.aicontrol.aircontrolareamanagement.application;

import eapli.aicontrol.aircontrolareamanagement.repositories.AirControlAreaRepository;

public final class AirControlAreaRepositoryProvider {
    private static final String DEFAULT_IMPL =
            "eapli.aicontrol.persistence.impl.h2.H2AirControlAreaRepository";

    private AirControlAreaRepositoryProvider() {
    }

    public static AirControlAreaRepository get() {
        try {
            final Object instance = Class.forName(DEFAULT_IMPL)
                    .getDeclaredConstructor()
                    .newInstance();
            return (AirControlAreaRepository) instance;
        } catch (final Exception ex) {
            throw new IllegalStateException(
                    "Unable to load AirControlArea repository implementation: " + DEFAULT_IMPL, ex);
        }
    }
}