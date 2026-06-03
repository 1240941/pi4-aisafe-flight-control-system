package eapli.aicontrol.fleetmanagement.domain;

import jakarta.persistence.Entity;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;

class FleetAircraftOrmTest {

    @Test
    void fleetAircraftIsNotJpaEntityAfterPersistenceDecoupling() {
        assertFalse(FleetAircraft.class.isAnnotationPresent(Entity.class));
    }
}
