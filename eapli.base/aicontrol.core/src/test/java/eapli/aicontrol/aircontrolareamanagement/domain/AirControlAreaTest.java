package eapli.aicontrol.aircontrolareamanagement.domain;

import eapli.aicontrol.airportmanagement.domain.AirportCoordinates;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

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
        // Zero latitude range
        assertThrows(IllegalArgumentException.class, () ->
                new AirControlArea("PT_NORTH", 40.0, -9.0, 40.0, -7.0));

        // Zero longitude range
        assertThrows(IllegalArgumentException.class, () ->
                new AirControlArea("PT_NORTH", 40.0, -9.0, 42.0, -9.0));
    }

    @Test
    void rejectNullCoordinatesInContainmentCheck() {
        final AirControlArea area = new AirControlArea("PT_NORTH", 40.0, -9.0, 42.0, -7.0);
        assertThrows(IllegalArgumentException.class, () -> area.containsStrictly(null));
    }

    @Test
    void rejectAreaOutsideCoordinateRanges() {
        // Latitude out of bounds
        assertThrows(IllegalArgumentException.class, () ->
                new AirControlArea("PT_NORTH", -91.0, -9.0, 42.0, -7.0));
        assertThrows(IllegalArgumentException.class, () ->
                new AirControlArea("PT_NORTH", 40.0, -9.0, 91.0, -7.0));

        // Longitude out of bounds
        assertThrows(IllegalArgumentException.class, () ->
                new AirControlArea("PT_NORTH", 40.0, -181.0, 42.0, -7.0));
        assertThrows(IllegalArgumentException.class, () ->
                new AirControlArea("PT_NORTH", 40.0, -9.0, 42.0, 181.0));
    }

    @Test
    void rejectNegativeMinimumFuelAtArrival() {
        assertThrows(IllegalArgumentException.class, () ->
                new AirControlArea("PT_NORTH", 40.0, -9.0, 42.0, -7.0, -1.0));
    }

    @Test
    void ormConstructorCanBeInstantiatedViaReflection() throws Exception {
        final var ctor = AirControlArea.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        final AirControlArea area = ctor.newInstance();
        assertNotNull(area);
    }

    // ------------------- New Tests -------------------

    @Test
    void rejectsInvertedCornerOrder() {
        // North-East latitude must be strictly greater than South-West latitude.
        assertThrows(IllegalArgumentException.class, () ->
                new AirControlArea("PT_TEST", 42.0, -9.0, 40.0, -7.0));
        // North-East longitude must be strictly greater than South-West longitude.
        assertThrows(IllegalArgumentException.class, () ->
                new AirControlArea("PT_TEST", 40.0, -7.0, 42.0, -9.0));
    }

    @Test
    void containsStrictlyReturnsFalseForOutsideCoordinates() {
        final AirControlArea area = new AirControlArea("PT_NORTH", 40.0, -9.0, 42.0, -7.0);

        // North outside
        assertFalse(area.containsStrictly(new AirportCoordinates(43.0, -8.0)));
        // South outside
        assertFalse(area.containsStrictly(new AirportCoordinates(39.0, -8.0)));
        // West outside
        assertFalse(area.containsStrictly(new AirportCoordinates(41.0, -10.0)));
        // East outside
        assertFalse(area.containsStrictly(new AirportCoordinates(41.0, -6.0)));
    }

    @Test
    void containsStrictlyReturnsTrueForExactCenter() {
        final AirControlArea area = new AirControlArea("PT_CENTER", 40.0, -9.0, 42.0, -7.0);
        final double centerLat = (area.minLatitude() + area.maxLatitude()) / 2.0;
        final double centerLon = (area.minLongitude() + area.maxLongitude()) / 2.0;
        final AirportCoordinates centerPoint = new AirportCoordinates(centerLat, centerLon);
        assertTrue(area.containsStrictly(centerPoint));
    }
    @Test
    void rejectsReversedCornersInBothAxes() {
        // The previous behaviour silently normalised any corner order via Math.min/max,
        // which masked operator mistakes (e.g. swapping NE with SW or typing the
        // latitude in the longitude field). The constructor now refuses such input.
        assertThrows(IllegalArgumentException.class, () ->
                new AirControlArea("PT_SWAP", 42.0, -7.0, 40.0, -9.0, 100.0));
    }

    @Test
    void containsStrictlyReturnsFalseOnEdges() {
        final AirControlArea area = new AirControlArea("PT_EDGE", 40.0, -9.0, 42.0, -7.0);
        // Test each boundary
        assertFalse(area.containsStrictly(new AirportCoordinates(40.0, -8.0))); // min latitude
        assertFalse(area.containsStrictly(new AirportCoordinates(42.0, -8.0))); // max latitude
        assertFalse(area.containsStrictly(new AirportCoordinates(41.0, -9.0))); // min longitude
        assertFalse(area.containsStrictly(new AirportCoordinates(41.0, -7.0))); // max longitude
    }

    @Test
    void containsStrictlyWorksRepeatedlyWithSamePoint() {
        final AirControlArea area = new AirControlArea("PT_REPEAT", 40.0, -9.0, 42.0, -7.0);
        final AirportCoordinates point = new AirportCoordinates(41.0, -8.0);
        for (int i = 0; i < 5; i++) {
            assertTrue(area.containsStrictly(point));
        }
    }

    @Test
    void minFuelAtArrivalZeroIsValid() {
        final AirControlArea area = new AirControlArea("PT_ZERO", 40.0, -9.0, 42.0, -7.0, 0.0);
        assertEquals(0.0, area.minFuelAtArrival());
    }

    @Test
    void largeCoordinateValuesAreAccepted() {
        final AirControlArea area = new AirControlArea("PT_LARGE", 85.0, -179.0, 89.0, 179.0, 100.0);
        assertTrue(area.containsStrictly(new AirportCoordinates(86.0, 0.0)));
        assertFalse(area.containsStrictly(new AirportCoordinates(90.0, 0.0))); // outside max latitude
    }

    @Test
    void minFuelAtArrivalWithDecimalIsAccepted() {
        final AirControlArea area = new AirControlArea("PT_DECIMAL", 40.0, -9.0, 42.0, -7.0, 123.45);
        assertEquals(123.45, area.minFuelAtArrival());
    }

    @Test
    void areaCodeNormalizationTrimsSpaces() {
        final AirControlArea area = new AirControlArea("  PT_TRIM  ", 40.0, -9.0, 42.0, -7.0);
        assertEquals("PT_TRIM", area.areaCode());
    }
}