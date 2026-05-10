package eapli.aicontrol.persistence.impl.h2;

import eapli.aicontrol.collaboratormanagement.application.CustomerCollaboratorRepositoryProvider;
import eapli.aicontrol.enginemodelmanagement.application.EngineModelRepositoryProvider;
import eapli.aicontrol.fleetmanagement.application.FleetAircraftRepositoryProvider;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RepositoryProviderIntegrationTest {

    @Test
    void engineModelRepositoryProviderLoadsH2Implementation() {
        final var repository = EngineModelRepositoryProvider.get();
        assertNotNull(repository);
        assertTrue(repository.getClass().getName().endsWith("H2EngineModelRepository"));
    }

    @Test
    void customerCollaboratorRepositoryProviderLoadsH2Implementation() {
        final var repository = CustomerCollaboratorRepositoryProvider.get();
        assertNotNull(repository);
        assertTrue(repository.getClass().getName().endsWith("H2CustomerCollaboratorRepository"));
    }

    @Test
    void fleetAircraftRepositoryProviderLoadsH2Implementation() {
        final var repository = FleetAircraftRepositoryProvider.get();
        assertNotNull(repository);
        assertTrue(repository.getClass().getName().endsWith("H2FleetAircraftRepository"));
    }
}
