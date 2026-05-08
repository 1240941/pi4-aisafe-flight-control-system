package eapli.aicontrol.airtransportcompanymanagement.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AirTransportCompanyNameTest {

    @Test
    void createValidNameAndTrim() {
        final AirTransportCompanyName name = new AirTransportCompanyName("  SkyLines  ");

        assertEquals("SkyLines", name.name());
    }

    @Test
    void rejectBlankOrNullName() {
        assertThrows(IllegalArgumentException.class, () -> new AirTransportCompanyName(" "));
        assertThrows(IllegalArgumentException.class, () -> new AirTransportCompanyName(null));
    }

    @Test
    void equalityAndHashCodeUseNormalizedName() {
        final AirTransportCompanyName a = new AirTransportCompanyName("SkyLines");
        final AirTransportCompanyName b = new AirTransportCompanyName("SkyLines");
        final AirTransportCompanyName c = new AirTransportCompanyName("AeroX");

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, c);
        assertEquals(a, a);
        assertNotEquals(a, "SkyLines");
    }
}