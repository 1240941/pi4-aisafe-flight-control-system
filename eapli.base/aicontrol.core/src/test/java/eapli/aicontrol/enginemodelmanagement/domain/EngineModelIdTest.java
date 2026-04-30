package eapli.aicontrol.enginemodelmanagement.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EngineModelIdTest {

    @Test
    void createsValidIdAndTrimsValues() {
        final EngineModelId id = new EngineModelId("  CFM56-7B  ", "  CFM International  ");

        assertEquals("CFM56-7B", id.modelName());
        assertEquals("CFM International", id.manufacturerName());
    }

    @Test
    void rejectsBlankFields() {
        assertThrows(IllegalArgumentException.class, () -> new EngineModelId(" ", "CFM International"));
        assertThrows(IllegalArgumentException.class, () -> new EngineModelId("CFM56-7B", " "));
    }

    @Test
    void equalsAndHashCodeUseBothParts() {
        final EngineModelId a = new EngineModelId("CFM56-7B", "CFM International");
        final EngineModelId b = new EngineModelId("CFM56-7B", "CFM International");
        final EngineModelId c = new EngineModelId("CFM56-7B", "GE Aerospace");

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertTrue(!a.equals(c));
    }
}
