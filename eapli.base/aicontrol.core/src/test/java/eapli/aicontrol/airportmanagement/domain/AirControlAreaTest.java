package eapli.aicontrol.airportmanagement.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

class AirControlAreaTest {

    @Test
    void createValidAirControlArea() {
        final AirControlArea area = new AirControlArea("PT_NORTH", 40.0, -9.0, 42.0, -7.0, 500.0);
        assertEquals("PT_NORTH", area.areaCode());
        assertEquals(40.0, area.minLatitude());
        assertEquals(42.0, area.maxLatitude());
        assertEquals(-9.0, area.minLongitude());
        assertEquals(-7.0, area.maxLongitude());
        assertEquals(500.0, area.minFuelAtArrival());
    }

    @Test
    void rejectBlankAreaCode() {
        assertThrows(IllegalArgumentException.class, () -> new AirControlArea(" ", 40.0, -9.0, 42.0, -7.0));
    }

    @Test
    void boundaryCoordinateIsNotStrictlyInsideArea() {
        final AirControlArea area = new AirControlArea("PT_NORTH", 40.0, -9.0, 42.0, -7.0);
        final AirportCoordinates boundaryPoint = new AirportCoordinates(40.0, -8.5);

        assertFalse(area.containsStrictly(boundaryPoint));
    }

    @Test
    void insideCoordinateIsStrictlyInsideArea() {
        final AirControlArea area = new AirControlArea("PT_NORTH", 40.0, -9.0, 42.0, -7.0);
        final AirportCoordinates insidePoint = new AirportCoordinates(41.0, -8.0);

        assertTrue(area.containsStrictly(insidePoint));
    }

    @Test
    void rejectZeroRangeArea() {
        assertThrows(IllegalArgumentException.class, () -> new AirControlArea("PT_NORTH", 40.0, -9.0, 40.0, -7.0));
        assertThrows(IllegalArgumentException.class, () -> new AirControlArea("PT_NORTH", 40.0, -9.0, 42.0, -9.0));
    }

    @Test
    void rejectNullCoordinatesInContainmentCheck() {
        final AirControlArea area = new AirControlArea("PT_NORTH", 40.0, -9.0, 42.0, -7.0);
        assertThrows(IllegalArgumentException.class, () -> area.containsStrictly(null));
    }

    @Test
    void rejectAreaOutsideCoordinateRanges() {
        assertThrows(IllegalArgumentException.class, () -> new AirControlArea("PT_NORTH", -91.0, -9.0, 42.0, -7.0));
        assertThrows(IllegalArgumentException.class, () -> new AirControlArea("PT_NORTH", 40.0, -181.0, 42.0, -7.0));
    }

    @Test
    void rejectNegativeMinimumFuelAtArrival() {
        assertThrows(IllegalArgumentException.class, () -> new AirControlArea("PT_NORTH", 40.0, -9.0, 42.0, -7.0, -1.0));
    }

    @Test
    void ormConstructorCanBeInstantiatedViaReflection() throws Exception {
        final var ctor = AirControlArea.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        final AirControlArea area = ctor.newInstance();
        assertNotNull(area);
    }
}
