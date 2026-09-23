package eapli.aicontrol.airtransportcompanymanagement.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AirTransportCompanyTest {

    @Test
    void createValidAirTransportCompany() {
        final AirTransportCompany company = new AirTransportCompany("TAP Air Portugal", "pt");

        assertEquals("TAP Air Portugal", company.companyName());
        assertEquals("PT", company.countryIsoCode());
    }

    @Test
    void createValidAirTransportCompanyFromValueObjects() {
        final AirTransportCompany company = new AirTransportCompany(
                new AirTransportCompanyName("SkyLines"), new CountryIsoCode("de"));

        assertEquals("SkyLines", company.companyName());
        assertEquals("DE", company.countryIsoCode());
    }

    @Test
    void rejectBlankNameOrCountry() {
        assertThrows(IllegalArgumentException.class, () -> new AirTransportCompany(" ", "PT"));
        assertThrows(IllegalArgumentException.class, () -> new AirTransportCompany("TAP", " "));
    }

    @Test
    void rejectInvalidCountryLength() {
        assertThrows(IllegalArgumentException.class, () -> new AirTransportCompany("TAP", "PRT"));
    }

    @Test
    void rejectNullValueObjects() {
        assertThrows(IllegalArgumentException.class,
                () -> new AirTransportCompany((AirTransportCompanyName) null, new CountryIsoCode("PT")));
        assertThrows(IllegalArgumentException.class,
                () -> new AirTransportCompany(new AirTransportCompanyName("SkyLines"), null));
    }
}