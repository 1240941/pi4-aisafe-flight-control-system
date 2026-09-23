package eapli.aicontrol.airportmanagement.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;

class AirportCoordinatesTest {

    @Test
    void createValidCoordinates() {
        final AirportCoordinates coordinates = new AirportCoordinates(41.1579, -8.6291);
        assertEquals(41.1579, coordinates.latitude());
        assertEquals(-8.6291, coordinates.longitude());
    }

    @Test
    void rejectLatitudeOutsideRange() {
        assertThrows(IllegalArgumentException.class,
                () -> new AirportCoordinates(91.0, -8.6291));
    }

    @Test
    void rejectLongitudeOutsideRange() {
        assertThrows(IllegalArgumentException.class,
                () -> new AirportCoordinates(41.1579, -181.0));
    }

    @Test
    void ormConstructorCanBeInstantiatedViaReflection() throws Exception {
        final var ctor = AirportCoordinates.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        final AirportCoordinates coordinates = ctor.newInstance();
        assertEquals(0.0, coordinates.latitude());
        assertEquals(0.0, coordinates.longitude());
    }
}
