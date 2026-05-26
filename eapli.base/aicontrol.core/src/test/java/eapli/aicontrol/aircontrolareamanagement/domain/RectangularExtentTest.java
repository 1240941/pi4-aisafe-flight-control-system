package eapli.aicontrol.aircontrolareamanagement.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RectangularExtentTest {

    @Test
    void rejectsNullCorners() {
        GeoCoordinates c1 = new GeoCoordinates(10, 10);

        assertThrows(IllegalArgumentException.class,
                () -> new RectangularExtent(null, c1));

        assertThrows(IllegalArgumentException.class,
                () -> new RectangularExtent(c1, null));
    }

    @Test
    void rejectsZeroLatitudeRange() {
        GeoCoordinates c1 = new GeoCoordinates(10, 10);
        GeoCoordinates c2 = new GeoCoordinates(10, 20);

        assertThrows(IllegalArgumentException.class,
                () -> new RectangularExtent(c1, c2));
    }

    @Test
    void rejectsZeroLongitudeRange() {
        GeoCoordinates c1 = new GeoCoordinates(10, 10);
        GeoCoordinates c2 = new GeoCoordinates(20, 10);

        assertThrows(IllegalArgumentException.class,
                () -> new RectangularExtent(c1, c2));
    }

    @Test
    void computesMinMaxCorrectly() {
        RectangularExtent extent = new RectangularExtent(
                new GeoCoordinates(10, 20),
                new GeoCoordinates(30, 40)
        );

        assertEquals(10, extent.minLatitude());
        assertEquals(30, extent.maxLatitude());
        assertEquals(20, extent.minLongitude());
        assertEquals(40, extent.maxLongitude());
    }

    @Test
    void rejectsInvertedCornerOrder() {
        // North-East corner placed at lower latitude than South-West must be rejected,
        // not silently normalised. Same for longitude.
        assertThrows(IllegalArgumentException.class, () -> new RectangularExtent(
                new GeoCoordinates(30, 40),
                new GeoCoordinates(10, 20)
        ));
    }

    @Test
    void rejectsInvertedLatitudeOnly() {
        assertThrows(IllegalArgumentException.class, () -> new RectangularExtent(
                new GeoCoordinates(30, 20),
                new GeoCoordinates(10, 40)
        ));
    }

    @Test
    void rejectsInvertedLongitudeOnly() {
        assertThrows(IllegalArgumentException.class, () -> new RectangularExtent(
                new GeoCoordinates(10, 40),
                new GeoCoordinates(30, 20)
        ));
    }

    @Test
    void equalityWorks() {
        RectangularExtent a = new RectangularExtent(
                new GeoCoordinates(10, 20),
                new GeoCoordinates(30, 40)
        );

        RectangularExtent b = new RectangularExtent(
                new GeoCoordinates(10, 20),
                new GeoCoordinates(30, 40)
        );

        RectangularExtent c = new RectangularExtent(
                new GeoCoordinates(15, 25),
                new GeoCoordinates(35, 45)
        );

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, c);
        assertFalse(a.equals(null));
        assertFalse(a.equals("some string"));
        assertTrue(a.equals(a));
    }

    @Test
    void containsPointInsideExtent() {
        RectangularExtent extent = new RectangularExtent(
                new GeoCoordinates(10, 20),
                new GeoCoordinates(30, 40)
        );

        GeoCoordinates inside = new GeoCoordinates(15, 25);
        GeoCoordinates boundary = new GeoCoordinates(10, 25);

        assertTrue(inside.latitude() > extent.minLatitude() && inside.latitude() < extent.maxLatitude());
        assertTrue(inside.longitude() > extent.minLongitude() && inside.longitude() < extent.maxLongitude());

        assertFalse(boundary.latitude() > extent.minLatitude() && boundary.latitude() < extent.maxLatitude());
    }
    @Test
    void hashCodeConsistency() {
        RectangularExtent extent = new RectangularExtent(
                new GeoCoordinates(10, 20),
                new GeoCoordinates(30, 40)
        );
        int initialHash = extent.hashCode();
        for (int i = 0; i < 10; i++) {
            assertEquals(initialHash, extent.hashCode(), "hashCode should be consistent across calls");
        }
    }

    @Test
    void equalityIsReflexiveSymmetricTransitive() {
        RectangularExtent a = new RectangularExtent(
                new GeoCoordinates(10, 20),
                new GeoCoordinates(30, 40)
        );
        RectangularExtent b = new RectangularExtent(
                new GeoCoordinates(10, 20),
                new GeoCoordinates(30, 40)
        );
        RectangularExtent c = new RectangularExtent(
                new GeoCoordinates(10, 20),
                new GeoCoordinates(30, 40)
        );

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
    void containsStrictlyReturnsFalseForOutsidePoints() {
        RectangularExtent extent = new RectangularExtent(
                new GeoCoordinates(10, 20),
                new GeoCoordinates(30, 40)
        );

        assertFalse(containsStrictly(extent, new GeoCoordinates(9, 30)));   // South
        assertFalse(containsStrictly(extent, new GeoCoordinates(31, 30)));  // North
        assertFalse(containsStrictly(extent, new GeoCoordinates(20, 19)));  // West
        assertFalse(containsStrictly(extent, new GeoCoordinates(20, 41)));  // East
    }

    @Test
    void containsStrictlyReturnsTrueForCenterPoint() {
        RectangularExtent extent = new RectangularExtent(
                new GeoCoordinates(10, 20),
                new GeoCoordinates(30, 40)
        );
        double centerLat = (extent.minLatitude() + extent.maxLatitude()) / 2.0;
        double centerLon = (extent.minLongitude() + extent.maxLongitude()) / 2.0;

        GeoCoordinates center = new GeoCoordinates(centerLat, centerLon);
        assertTrue(containsStrictly(extent, center));
    }

    @Test
    void decimalCoordinatesAreHandledCorrectly() {
        RectangularExtent extent = new RectangularExtent(
                new GeoCoordinates(10.123, 20.456),
                new GeoCoordinates(30.789, 40.987)
        );

        GeoCoordinates inside = new GeoCoordinates(15.5, 25.5);
        assertTrue(containsStrictly(extent, inside));

        GeoCoordinates outside = new GeoCoordinates(10.0, 25.5);
        assertFalse(containsStrictly(extent, outside));
    }

    @Test
    void cornersAreAccessibleByName() {
        RectangularExtent extent = new RectangularExtent(
                new GeoCoordinates(10, 20),
                new GeoCoordinates(30, 40)
        );

        assertEquals(new GeoCoordinates(10, 20), extent.southWest());
        assertEquals(new GeoCoordinates(30, 40), extent.northEast());
    }

    private boolean containsStrictly(RectangularExtent extent, GeoCoordinates point) {
        return point.latitude() > extent.minLatitude() &&
                point.latitude() < extent.maxLatitude() &&
                point.longitude() > extent.minLongitude() &&
                point.longitude() < extent.maxLongitude();
    }
}