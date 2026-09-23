package eapli.aicontrol.enginemodelmanagement.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EngineModelTest {

    @Test
    void createValidEngineModel() {
        final EngineModel model = new EngineModel("CFM56-7B", "CFM International", EngineType.TURBOFAN,
                121.4, "Jet A-1", 0.86);

        assertEquals("CFM56-7B", model.name());
        assertEquals("CFM International", model.manufacturerName());
        assertEquals(EngineType.TURBOFAN, model.type());
        assertEquals(121.4, model.power());
        assertEquals("Jet A-1", model.fuel());
        assertEquals(0.86, model.efficiency());
    }

    @Test
    void rejectBlankOrNullRequiredFields() {
        assertThrows(IllegalArgumentException.class,
                () -> new EngineModel(" ", "M", EngineType.TURBOFAN, 10, "F", 0.5));
        assertThrows(IllegalArgumentException.class,
                () -> new EngineModel("N", null, EngineType.TURBOFAN, 10, "F", 0.5));
        assertThrows(IllegalArgumentException.class,
                () -> new EngineModel("N", "M", EngineType.TURBOFAN, 10, " ", 0.5));
    }

    @Test
    void rejectInvalidPowerEfficiencyAndType() {
        assertThrows(IllegalArgumentException.class,
                () -> new EngineModel("N", "M", EngineType.TURBOFAN, 0, "F", 0.5));
        assertThrows(IllegalArgumentException.class,
                () -> new EngineModel("N", "M", EngineType.TURBOFAN, 10, "F", -0.1));
        assertThrows(NullPointerException.class,
                () -> new EngineModel("N", "M", null, 10, "F", 0.5));
    }

    @Test
    void trimsBusinessNameValues() {
        final EngineModel model = new EngineModel("  CFM56-7B  ", "  CFM International  ", EngineType.TURBOFAN,
                121.4, "  Jet A-1  ", 0.86);
        assertEquals("CFM56-7B", model.name());
        assertEquals("CFM International", model.manufacturerName());
        assertEquals("Jet A-1", model.fuel());
    }
}
