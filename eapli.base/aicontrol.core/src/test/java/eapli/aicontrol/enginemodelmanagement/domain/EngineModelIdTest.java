package eapli.aicontrol.enginemodelmanagement.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EngineModelIdTest {

    @Test
    void createValidId() {
        final EngineModelId id = new EngineModelId("CFM56-7B", "CFM International");
        assertEquals("CFM56-7B", id.name());
        assertEquals("CFM International", id.manufacturerName());
    }

    @Test
    void rejectsBlankValues() {
        assertThrows(IllegalArgumentException.class, () -> new EngineModelId(" ", "M"));
        assertThrows(IllegalArgumentException.class, () -> new EngineModelId("N", ""));
    }

    @Test
    void equalityAndHashCodeByFields() {
        final EngineModelId a = new EngineModelId("CFM56-7B", "CFM International");
        final EngineModelId b = new EngineModelId("CFM56-7B", "CFM International");

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertTrue(a.equals(a));
    }
}
