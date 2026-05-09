package eapli.aicontrol.aircraftmodelmanagement.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CertifiedEngineReferenceTest {

    @Test
    void rejectsBlankEngineName() {
        assertThrows(IllegalArgumentException.class,
                () -> new CertifiedEngineReference(" ", "CFM International"));
    }

    @Test
    void rejectsBlankManufacturer() {
        assertThrows(IllegalArgumentException.class, () -> new CertifiedEngineReference("CFM56-5B", " "));
    }

    @Test
    void normalizesComponents() {
        final CertifiedEngineReference ref = new CertifiedEngineReference(" CFM56-5B ", " CFM ");
        assertEquals("CFM56-5B", ref.engineModelName());
        assertEquals("CFM", ref.engineManufacturerName());
    }
}
