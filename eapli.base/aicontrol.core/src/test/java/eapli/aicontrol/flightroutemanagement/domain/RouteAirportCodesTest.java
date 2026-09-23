package eapli.aicontrol.flightroutemanagement.domain;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RouteAirportCodesTest {

    @Test
    void normalizesCodes() {
        final RouteAirportCodes codes = new RouteAirportCodes(" opo ", " lppr ");
        assertEquals("OPO", codes.iataCode());
        assertEquals("LPPR", codes.icaoCode());
    }

    @Test
    void rejectsInvalidLength() {
        assertThrows(IllegalArgumentException.class, () -> new RouteAirportCodes("OP", "LPPR"));
        assertThrows(IllegalArgumentException.class, () -> new RouteAirportCodes("OPO", "LPR"));
        assertThrows(IllegalArgumentException.class, () -> new RouteAirportCodes(null, "LPPR"));
        assertThrows(IllegalArgumentException.class, () -> new RouteAirportCodes("OPO", "  "));
    }

    @Test
    void equalsAndHashCode() {
        final RouteAirportCodes left = new RouteAirportCodes("OPO", "LPPR");
        final RouteAirportCodes same = new RouteAirportCodes("opo", "lppr");
        final RouteAirportCodes other = new RouteAirportCodes("LIS", "LPPT");

        assertEquals(left, same);
        assertEquals(left.hashCode(), same.hashCode());
        assertNotEquals(left, other);
        assertNotEquals(left, null);
    }

    @Test
    void protectedConstructorForOrm() throws Exception {
        final Constructor<RouteAirportCodes> ctor = RouteAirportCodes.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        final RouteAirportCodes empty = ctor.newInstance();
        assertNotEquals(new RouteAirportCodes("OPO", "LPPR"), empty);
    }
}
