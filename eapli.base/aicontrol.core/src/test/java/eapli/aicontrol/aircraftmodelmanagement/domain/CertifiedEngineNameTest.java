package eapli.aicontrol.aircraftmodelmanagement.domain;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CertifiedEngineNameTest {

    @Test
    void rejectsBlankValue() {
        assertThrows(IllegalArgumentException.class, () -> new CertifiedEngineName(" "));
    }

    @Test
    void noArgConstructorForOrm() throws Exception {
        final Constructor<CertifiedEngineName> ctor = CertifiedEngineName.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        final CertifiedEngineName instance = ctor.newInstance();
        assertNotNull(instance);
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
