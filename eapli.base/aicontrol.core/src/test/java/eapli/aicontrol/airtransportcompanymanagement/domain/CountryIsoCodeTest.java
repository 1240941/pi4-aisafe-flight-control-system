package eapli.aicontrol.airtransportcompanymanagement.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CountryIsoCodeTest {

    @Test
    void createValidIsoCodeUppercaseAndTrim() {
        final CountryIsoCode code = new CountryIsoCode(" pt ");

        assertEquals("PT", code.code());
    }

    @Test
    void rejectBlankNullOrInvalidLength() {
        assertThrows(IllegalArgumentException.class, () -> new CountryIsoCode(" "));
        assertThrows(IllegalArgumentException.class, () -> new CountryIsoCode(null));
        assertThrows(IllegalArgumentException.class, () -> new CountryIsoCode("PRT"));
    }

    @Test
    void equalityAndHashCodeUseNormalizedCode() {
        final CountryIsoCode a = new CountryIsoCode("pt");
        final CountryIsoCode b = new CountryIsoCode("PT");
        final CountryIsoCode c = new CountryIsoCode("DE");

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, c);
        assertEquals(a, a);
        assertNotEquals(a, "PT");
    }
}