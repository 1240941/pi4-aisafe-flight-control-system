package eapli.aicontrol.aircraftmodelmanagement.domain;

import jakarta.persistence.Entity;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AircraftModelOrmTest {

    @Test
    void aircraftModelIsNotJpaEntityAfterPersistenceDecoupling() {
        assertFalse(AircraftModel.class.isAnnotationPresent(Entity.class));
        assertTrue(AircraftModelId.class.isAnnotationPresent(jakarta.persistence.Embeddable.class));
        assertTrue(CertifiedEngineReference.class.isAnnotationPresent(jakarta.persistence.Embeddable.class));
    }
}
