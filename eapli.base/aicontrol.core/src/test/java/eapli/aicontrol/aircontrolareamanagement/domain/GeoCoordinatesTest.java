package eapli.aicontrol.aircontrolareamanagement.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GeoCoordinatesTest {

    @Test
    void rejectsInvalidLatitude() {
        assertThrows(IllegalArgumentException.class,
                () -> new GeoCoordinates(100, 0)); // > 90
        assertThrows(IllegalArgumentException.class,
                () -> new GeoCoordinates(-100, 0)); // < -90
    }

    @Test
    void rejectsInvalidLongitude() {
        assertThrows(IllegalArgumentException.class,
                () -> new GeoCoordinates(0, 200)); // > 180
        assertThrows(IllegalArgumentException.class,
                () -> new GeoCoordinates(0, -200)); // < -180
    }

    @Test
    void storesValuesCorrectly() {
        GeoCoordinates geo = new GeoCoordinates(10, 20);
        assertEquals(10, geo.latitude());
        assertEquals(20, geo.longitude());
    }

    @Test
    void equalityWorks() {
        GeoCoordinates a = new GeoCoordinates(10, 20);
        GeoCoordinates b = new GeoCoordinates(10, 20);

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertTrue(a.equals(a));
    }

    @Test
    void inequalityWorks() {
        GeoCoordinates a = new GeoCoordinates(10, 20);
        GeoCoordinates b = new GeoCoordinates(15, 20);
        GeoCoordinates c = new GeoCoordinates(10, 25);

        assertNotEquals(a, b);
        assertNotEquals(a, c);
        assertFalse(a.equals(null));
        assertFalse(a.equals("some string")); // different type
    }

    @Test
    void toStringReturnsReadableFormat() {
        GeoCoordinates geo = new GeoCoordinates(10, 20);
        String str = geo.toString();
        assertTrue(str.contains("10"));
        assertTrue(str.contains("20"));
    }

    @Test
    void boundaryValuesAreAccepted() {
        GeoCoordinates northPole = new GeoCoordinates(90, 0);
        GeoCoordinates southPole = new GeoCoordinates(-90, 0);
        GeoCoordinates primeMeridian = new GeoCoordinates(0, 0);
        GeoCoordinates dateLineEast = new GeoCoordinates(0, 180);
        GeoCoordinates dateLineWest = new GeoCoordinates(0, -180);

        assertEquals(90, northPole.latitude());
        assertEquals(-90, southPole.latitude());
        assertEquals(0, primeMeridian.longitude());
        assertEquals(180, dateLineEast.longitude());
        assertEquals(-180, dateLineWest.longitude());
    }
    @Test
    void equalsIsReflexiveSymmetricTransitive() {
        GeoCoordinates a = new GeoCoordinates(10, 20);
        GeoCoordinates b = new GeoCoordinates(10, 20);
        GeoCoordinates c = new GeoCoordinates(10, 20);

        // Reflexive
        assertTrue(a.equals(a));

        // Symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // Transitive
        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }

    @Test
    void hashCodeConsistency() {
        GeoCoordinates geo = new GeoCoordinates(15, 30);
        int initialHash = geo.hashCode();
        for (int i = 0; i < 10; i++) {
            assertEquals(initialHash, geo.hashCode(), "hashCode should be consistent across calls");
        }
    }

    @Test
    void nearBoundaryValues() {
        // Slightly inside valid range
        GeoCoordinates nearNorth = new GeoCoordinates(89.9999, 0);
        GeoCoordinates nearSouth = new GeoCoordinates(-89.9999, 0);
        GeoCoordinates nearEast = new GeoCoordinates(0, 179.9999);
        GeoCoordinates nearWest = new GeoCoordinates(0, -179.9999);

        assertEquals(89.9999, nearNorth.latitude());
        assertEquals(-89.9999, nearSouth.latitude());
        assertEquals(179.9999, nearEast.longitude());
        assertEquals(-179.9999, nearWest.longitude());
    }

    @Test
    void negativeZeroValues() {
        GeoCoordinates geo = new GeoCoordinates(-0.0, -0.0);
        assertEquals(0.0, geo.latitude());
        assertEquals(0.0, geo.longitude());
    }

    @Test
    void largeNumberOfInstancesEquality() {
        GeoCoordinates base = new GeoCoordinates(10, 20);
        for (int i = 0; i < 100; i++) {
            GeoCoordinates copy = new GeoCoordinates(10, 20);
            assertEquals(base, copy);
            assertEquals(base.hashCode(), copy.hashCode());
        }
    }

    @Test
    void toStringContainsLatitudeAndLongitude() {
        GeoCoordinates geo = new GeoCoordinates(12.34, 56.78);
        String str = geo.toString();
        assertTrue(str.contains("12.34"));
        assertTrue(str.contains("56.78"));
    }
}