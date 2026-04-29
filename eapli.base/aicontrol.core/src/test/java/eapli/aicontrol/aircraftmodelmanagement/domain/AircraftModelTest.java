package eapli.aicontrol.aircraftmodelmanagement.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AircraftModelTest {

    @Test
    void constructorRejectsInvalidArguments() {
        assertThrows(IllegalArgumentException.class, () -> new AircraftModel(" ", AircraftType.PASSENGER));
        assertThrows(IllegalArgumentException.class, () -> new AircraftModel("A320", null));
    }

    @Test
    void addCertifiedEngineRejectsBlankAndDuplicateNames() {
        final AircraftModel model = new AircraftModel("A320", AircraftType.PASSENGER);

        assertThrows(IllegalArgumentException.class, () -> model.addCertifiedEngine(" "));
        model.addCertifiedEngine("CFM56-5B");
        assertThrows(IllegalArgumentException.class, () -> model.addCertifiedEngine("CFM56-5B"));
    }

    @Test
    void storesTrimmedModelNameAndType() {
        final AircraftModel model = new AircraftModel(" A320 ", AircraftType.PASSENGER);

        assertEquals("A320", model.modelName());
        assertEquals(AircraftType.PASSENGER, model.type());
    }
}
