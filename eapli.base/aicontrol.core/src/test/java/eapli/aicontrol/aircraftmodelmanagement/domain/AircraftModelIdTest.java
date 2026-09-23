package eapli.aicontrol.aircraftmodelmanagement.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AircraftModelIdTest {

    @Test
    void rejectsBlankModelName() {
        assertThrows(IllegalArgumentException.class, () -> new AircraftModelId(" ", "Airbus"));
    }

    @Test
    void rejectsBlankManufacturerName() {
        assertThrows(IllegalArgumentException.class, () -> new AircraftModelId("A320", " "));
    }

    @Test
    void singleArgConstructorUsesLegacyManufacturerPlaceholder() {
        final AircraftModelId id = new AircraftModelId("A320-200");
        assertEquals("A320-200", id.modelName());
        assertEquals(AircraftModelId.LEGACY_UNSPECIFIED_MANUFACTURER, id.manufacturerName());
    }

    @Test
    void normalizesAndImplementsEquality() {
        final AircraftModelId left = new AircraftModelId(" A320-200 ", " Airbus ");
        final AircraftModelId right = new AircraftModelId("A320-200", "Airbus");

        assertEquals("A320-200", left.modelName());
        assertEquals("Airbus", left.manufacturerName());
        assertEquals(left, right);
        assertEquals(left.hashCode(), right.hashCode());
        assertTrue(left.equals(left));
        assertNotEquals(left, null);
        assertNotEquals(left, "not-an-id");
        assertNotEquals(left, new AircraftModelId("A321", "Airbus"));
    }
}
