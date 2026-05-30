package eapli.aicontrol.aircraftmodelmanagement.domain;

import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Entity;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AircraftModelOrmTest {

    @Test
    void aircraftModelUsesJpaMapping() throws Exception {
        assertTrue(AircraftModel.class.isAnnotationPresent(Entity.class));
        assertTrue(AircraftModelId.class.isAnnotationPresent(Embeddable.class));
        assertTrue(CertifiedEngineReference.class.isAnnotationPresent(Embeddable.class));

        final ElementCollection collection = AircraftModel.class
                .getDeclaredField("certifiedEngines")
                .getAnnotation(ElementCollection.class);
        assertNotNull(collection);
    }
}
