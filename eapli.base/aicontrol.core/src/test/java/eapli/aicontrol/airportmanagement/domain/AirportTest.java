package eapli.aicontrol.airportmanagement.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AirportTest {

    @Test
    void createValidAirport() {
        final AirportCoordinates coordinates = new AirportCoordinates(41.1579, -8.6291);
        final Airport airport = new Airport("Porto Airport", "Maia", "OPO", "LPPR", coordinates, 69.0, "PT_NORTH", "PT");

        assertEquals("Porto Airport", airport.name());
        assertEquals("Maia", airport.town());
        assertEquals("OPO", airport.iataCode());
        assertEquals("LPPR", airport.icaoCode());
        assertEquals(69.0, airport.elevationInMeters());
        assertEquals("PT_NORTH", airport.airControlAreaId());
        assertEquals("PT", airport.countryId());
        assertEquals(41.1579, airport.coordinates().latitude());
        assertEquals(-8.6291, airport.coordinates().longitude());
    }

    @Test
    void rejectInvalidElevation() {
        final AirportCoordinates coordinates = new AirportCoordinates(41.1579, -8.6291);

        assertThrows(IllegalArgumentException.class,
                () -> new Airport("Porto Airport", "Maia", "OPO", "LPPR", coordinates, -1.0, "PT_NORTH"));
    }

    @Test
    void rejectMissingAirControlAreaAssociation() {
        final AirportCoordinates coordinates = new AirportCoordinates(41.1579, -8.6291);

        assertThrows(IllegalArgumentException.class,
                () -> new Airport("Porto Airport", "Maia", "OPO", "LPPR", coordinates, 69.0, " "));
    }

    @Test
    void rejectInvalidCodeSizes() {
        final AirportCoordinates coordinates = new AirportCoordinates(41.1579, -8.6291);

        assertThrows(IllegalArgumentException.class,
                () -> new Airport("Porto Airport", "Maia", "OP", "LPPR", coordinates, 69.0, "PT_NORTH"));
        assertThrows(IllegalArgumentException.class,
                () -> new Airport("Porto Airport", "Maia", "OPO", "LPP", coordinates, 69.0, "PT_NORTH"));
    }

    @Test
    void rejectNullCoordinates() {
        assertThrows(IllegalArgumentException.class,
                () -> new Airport("Porto Airport", "Maia", "OPO", "LPPR", null, 69.0, "PT_NORTH"));
    }

    @Test
    void rejectBlankNameOrTown() {
        final AirportCoordinates coordinates = new AirportCoordinates(41.1579, -8.6291);

        assertThrows(IllegalArgumentException.class,
                () -> new Airport(" ", "Maia", "OPO", "LPPR", coordinates, 69.0, "PT_NORTH"));
        assertThrows(IllegalArgumentException.class,
                () -> new Airport("Porto Airport", " ", "OPO", "LPPR", coordinates, 69.0, "PT_NORTH"));
    }

    @Test
    void normalizeCodesToUppercase() {
        final AirportCoordinates coordinates = new AirportCoordinates(41.1579, -8.6291);
        final Airport airport = new Airport("Porto Airport", "Maia", "opo", "lppr", coordinates, 69.0, "PT_NORTH");

        assertEquals("OPO", airport.iataCode());
        assertEquals("LPPR", airport.icaoCode());
    }

    @Test
    void rejectNullRequiredTextFields() {
        final AirportCoordinates coordinates = new AirportCoordinates(41.1579, -8.6291);

        assertThrows(IllegalArgumentException.class,
                () -> new Airport(null, "Maia", "OPO", "LPPR", coordinates, 69.0, "PT_NORTH"));
        assertThrows(IllegalArgumentException.class,
                () -> new Airport("Porto Airport", null, "OPO", "LPPR", coordinates, 69.0, "PT_NORTH"));
        assertThrows(IllegalArgumentException.class,
                () -> new Airport("Porto Airport", "Maia", null, "LPPR", coordinates, 69.0, "PT_NORTH"));
        assertThrows(IllegalArgumentException.class,
                () -> new Airport("Porto Airport", "Maia", "OPO", "LPPR", coordinates, 69.0, "PT_NORTH", null));
    }

    @Test
    void ormConstructorCanBeInstantiatedViaReflection() throws Exception {
        final var ctor = Airport.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        final Airport airport = ctor.newInstance();
        assertEquals(0.0, airport.elevationInMeters());
    }
}
