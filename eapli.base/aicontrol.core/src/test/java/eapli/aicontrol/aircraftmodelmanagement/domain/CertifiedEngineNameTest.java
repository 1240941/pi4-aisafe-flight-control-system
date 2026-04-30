package eapli.aicontrol.aircraftmodelmanagement.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CertifiedEngineNameTest {

    @Test
    void rejectsBlankValue() {
        assertThrows(IllegalArgumentException.class, () -> new CertifiedEngineName(" "));
    }

    @Test
    void normalizesValueAndImplementsEquality() {
        final CertifiedEngineName left = new CertifiedEngineName(" CFM56-5B ");
        final CertifiedEngineName right = new CertifiedEngineName("CFM56-5B");

        assertEquals("CFM56-5B", left.value());
        assertEquals(left, right);
        assertEquals(left.hashCode(), right.hashCode());
        assertTrue(left.equals(left));
    }
}
