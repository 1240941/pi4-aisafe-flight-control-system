package eapli.aicontrol.airportmanagement.application;

import eapli.aicontrol.airportmanagement.repositories.AirportRepository;

public final class AirportRepositoryProvider {

    private static final String IMPL =
            "eapli.aicontrol.persistence.impl.h2.H2AirportRepository";

    private AirportRepositoryProvider() {}

    public static AirportRepository get() {
        try {
            return (AirportRepository) Class.forName(IMPL)
                    .getDeclaredConstructor()
                    .newInstance();
        } catch (Exception ex) {
            throw new IllegalStateException(
                    "Unable to load Airport repository implementation: " + IMPL, ex);
        }
    }
}