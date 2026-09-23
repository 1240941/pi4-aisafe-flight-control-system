package eapli.aicontrol.fleetmanagement.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FleetAircraftTest {

    private static FleetAircraft sample() {
        return new FleetAircraft("CS-TST", "Tap Air", "A320neo", "Airbus", 180,
                LocalDate.of(2015, 6, 1), OperationalStatus.ACTIVE,
                "PT", "LEAP-1A", "CFM International", 150, 20, 10);
    }

    @Test
    void createAndExposeState() {
        final FleetAircraft a = sample();

        assertEquals("CS-TST", a.registration());
        assertEquals("Tap Air", a.companyName());
        assertEquals("A320neo", a.modelName());
        assertEquals("Airbus", a.manufacturerName());
        assertEquals(180, a.maxPassengerSeats());
        assertEquals(LocalDate.of(2015, 6, 1), a.manufactureDate());
        assertEquals(OperationalStatus.ACTIVE, a.operationalStatus());
        assertEquals("PT", a.countryIsoCode());
        assertEquals("LEAP-1A", a.engineModelName());
        assertEquals("CFM International", a.engineManufacturerName());
        assertEquals(180, a.totalPassengerSeatsConfigured());
    }

    @Test
    void trimsRegistrationAndCompanyFields() {
        final FleetAircraft a = new FleetAircraft("  CS-TST  ", "  Tap Air  ", "A320neo", "Airbus", 180,
                LocalDate.of(2015, 6, 1), OperationalStatus.ACTIVE,
                "pt", "LEAP-1A", "CFM International", 180, 0, 0);

        assertEquals("CS-TST", a.registration());
        assertEquals("Tap Air", a.companyName());
        assertEquals("PT", a.countryIsoCode());
    }

    @Test
    void ageInYearsUsesWholeCalendarYears() {
        final FleetAircraft a = new FleetAircraft("CS-TST", "Tap Air", "A320neo", "Airbus", 180,
                LocalDate.of(2020, 1, 1), OperationalStatus.ACTIVE,
                "PT", "LEAP-1A", "CFM International", 180, 0, 0);

        assertEquals(5, a.ageInYearsAt(LocalDate.of(2025, 12, 31)));
        assertEquals(0, a.ageInYearsAt(LocalDate.of(2020, 6, 1)));
    }

    @Test
    void ageRejectsNullToday() {
        assertThrows(NullPointerException.class, () -> sample().ageInYearsAt(null));
    }

    @Test
    void rejectBlankRegistrationOrCompany() {
        assertThrows(IllegalArgumentException.class,
                () -> new FleetAircraft(" ", "Tap Air", "A320neo", "Airbus", 180,
                        LocalDate.of(2015, 6, 1), OperationalStatus.ACTIVE,
                        "PT", "LEAP-1A", "CFM International", 1, 0, 0));
        assertThrows(IllegalArgumentException.class,
                () -> new FleetAircraft("CS-TST", " ", "A320neo", "Airbus", 180,
                        LocalDate.of(2015, 6, 1), OperationalStatus.ACTIVE,
                        "PT", "LEAP-1A", "CFM International", 1, 0, 0));
    }

    @Test
    void rejectBlankEngineFields() {
        assertThrows(IllegalArgumentException.class,
                () -> new FleetAircraft("CS-TST", "Tap Air", "A320neo", "Airbus", 180,
                        LocalDate.of(2015, 6, 1), OperationalStatus.ACTIVE,
                        "PT", " ", "CFM International", 1, 0, 0));
    }

    @Test
    void rejectInvalidCountryCode() {
        assertThrows(IllegalArgumentException.class,
                () -> new FleetAircraft("CS-TST", "Tap Air", "A320neo", "Airbus", 180,
                        LocalDate.of(2015, 6, 1), OperationalStatus.ACTIVE,
                        "PRT", "LEAP-1A", "CFM International", 1, 0, 0));
    }

    @Test
    void rejectNegativeSeats() {
        assertThrows(IllegalArgumentException.class,
                () -> new FleetAircraft("CS-TST", "Tap Air", "A320neo", "Airbus", 180,
                        LocalDate.of(2015, 6, 1), OperationalStatus.ACTIVE,
                        "PT", "LEAP-1A", "CFM International", -1, 0, 0));
    }

    @Test
    void rejectZeroTotalSeats() {
        assertThrows(IllegalArgumentException.class,
                () -> new FleetAircraft("CS-TST", "Tap Air", "A320neo", "Airbus", 180,
                        LocalDate.of(2015, 6, 1), OperationalStatus.ACTIVE,
                        "PT", "LEAP-1A", "CFM International", 0, 0, 0));
    }

    @Test
    void rejectWhenTotalSeatsExceedModelCapacity() {
        assertThrows(IllegalArgumentException.class,
                () -> new FleetAircraft("CS-TST", "Tap Air", "A320neo", "Airbus", 180,
                        LocalDate.of(2015, 6, 1), OperationalStatus.ACTIVE,
                        "PT", "LEAP-1A", "CFM International", 100, 50, 40));
    }

    @Test
    void rejectNullRequiredArguments() {
        final LocalDate d = LocalDate.of(2015, 6, 1);

        assertThrows(NullPointerException.class,
                () -> new FleetAircraft(null, "Co", "M", "Mfg", 180, d, OperationalStatus.ACTIVE,
                        "PT", "E", "Mfg2", 1, 0, 0));
        assertThrows(NullPointerException.class,
                () -> new FleetAircraft("R", null, "M", "Mfg", 180, d, OperationalStatus.ACTIVE,
                        "PT", "E", "Mfg2", 1, 0, 0));
        assertThrows(NullPointerException.class,
                () -> new FleetAircraft("R", "Co", null, "Mfg", 180, d, OperationalStatus.ACTIVE,
                        "PT", "E", "Mfg2", 1, 0, 0));
        assertThrows(NullPointerException.class,
                () -> new FleetAircraft("R", "Co", "M", null, 180, d, OperationalStatus.ACTIVE,
                        "PT", "E", "Mfg2", 1, 0, 0));
        assertThrows(NullPointerException.class,
                () -> new FleetAircraft("R", "Co", "M", "Mfg", 180, null, OperationalStatus.ACTIVE,
                        "PT", "E", "Mfg2", 1, 0, 0));
        assertThrows(NullPointerException.class,
                () -> new FleetAircraft("R", "Co", "M", "Mfg", 180, d, null,
                        "PT", "E", "Mfg2", 1, 0, 0));
        assertThrows(IllegalArgumentException.class,
                () -> new FleetAircraft("R", "Co", "M", "Mfg", 180, d, OperationalStatus.ACTIVE,
                        null, "E", "Mfg2", 1, 0, 0));
        assertThrows(NullPointerException.class,
                () -> new FleetAircraft("R", "Co", "M", "Mfg", 180, d, OperationalStatus.ACTIVE,
                        "PT", null, "Mfg2", 1, 0, 0));
        assertThrows(NullPointerException.class,
                () -> new FleetAircraft("R", "Co", "M", "Mfg", 180, d, OperationalStatus.ACTIVE,
                        "PT", "E", null, 1, 0, 0));
    }

    @Test
    void decommissionTransitionsToRetired() {
        final FleetAircraft a = sample();
        a.decommission();
        assertEquals(OperationalStatus.RETIRED, a.operationalStatus());
    }

    @Test
    void decommissionRejectsAlreadyRetired() {
        final FleetAircraft a = new FleetAircraft("CS-TST", "Tap Air", "A320neo", "Airbus", 180,
                LocalDate.of(2015, 6, 1), OperationalStatus.RETIRED,
                "PT", "LEAP-1A", "CFM International", 180, 0, 0);
        assertThrows(IllegalStateException.class, a::decommission);
    }
}
