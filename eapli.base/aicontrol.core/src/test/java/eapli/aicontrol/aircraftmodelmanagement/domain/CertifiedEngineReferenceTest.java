package eapli.aicontrol.aircraftmodelmanagement.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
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

    @Test
    void equalsAndHashCode() {
        final CertifiedEngineReference left = new CertifiedEngineReference("CFM56-5B", "CFM");
        final CertifiedEngineReference same = new CertifiedEngineReference(" CFM56-5B ", " CFM ");
        final CertifiedEngineReference other = new CertifiedEngineReference("LEAP-1A", "CFM");

        assertEquals(left, same);
        assertEquals(left.hashCode(), same.hashCode());
        assertNotEquals(left, other);
        assertNotEquals(left, null);
    }

    @Test
    void protectedConstructorForOrm() throws Exception {
        final var ctor = CertifiedEngineReference.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        ctor.newInstance();
    }
}
