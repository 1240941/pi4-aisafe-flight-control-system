package eapli.aicontrol.pilotmanagement.domain;

import jakarta.persistence.Entity;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;

class PilotOrmTest {

    @Test
    void pilotManagementPilotIsNotJpaEntityAfterPersistenceDecoupling() {
        assertFalse(Pilot.class.isAnnotationPresent(Entity.class));
    }
}
