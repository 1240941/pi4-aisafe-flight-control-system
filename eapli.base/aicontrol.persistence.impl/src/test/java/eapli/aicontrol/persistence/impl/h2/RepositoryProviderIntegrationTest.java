package eapli.aicontrol.persistence.impl.h2;

import eapli.aicontrol.fleetmanagement.application.FleetAircraftRepositoryProvider;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RepositoryProviderIntegrationTest {

    @Test
    void fleetAircraftRepositoryProviderLoadsH2Implementation() {
        final var repository = FleetAircraftRepositoryProvider.get();
        assertNotNull(repository);
        assertTrue(repository.getClass().getName().endsWith("H2FleetAircraftRepository"));
    }
}
