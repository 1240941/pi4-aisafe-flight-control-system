package eapli.aicontrol.aircraftmodelmanagement.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AircraftModelIdTest {

    @Test
    void rejectsBlankModelName() {
        assertThrows(IllegalArgumentException.class, () -> new AircraftModelId(" "));
    }

    @Test
    void normalizesModelNameAndImplementsEquality() {
        final AircraftModelId left = new AircraftModelId(" A320-200 ");
        final AircraftModelId right = new AircraftModelId("A320-200");

        assertEquals("A320-200", left.modelName());
        assertEquals(left, right);
        assertEquals(left.hashCode(), right.hashCode());
        assertTrue(left.equals(left));
    }
}
