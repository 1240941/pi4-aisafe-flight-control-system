package eapli.aicontrol.fleetmanagement.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FleetAircraftTest {

    private static FleetAircraft sample() {
        return new FleetAircraft("CS-TST", "Tap Air", "A320neo", "Airbus", 180,
                LocalDate.of(2015, 6, 1), OperationalStatus.ACTIVE);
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
    }

    @Test
    void trimsRegistrationAndCompanyFields() {
        final FleetAircraft a = new FleetAircraft("  CS-TST  ", "  Tap Air  ", "A320neo", "Airbus", 180,
                LocalDate.of(2015, 6, 1), OperationalStatus.ACTIVE);

        assertEquals("CS-TST", a.registration());
        assertEquals("Tap Air", a.companyName());
    }

    @Test
    void ageInYearsUsesWholeCalendarYears() {
        final FleetAircraft a = new FleetAircraft("CS-TST", "Tap Air", "A320neo", "Airbus", 180,
                LocalDate.of(2020, 1, 1), OperationalStatus.ACTIVE);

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
                        LocalDate.of(2015, 6, 1), OperationalStatus.ACTIVE));
        assertThrows(IllegalArgumentException.class,
                () -> new FleetAircraft("CS-TST", " ", "A320neo", "Airbus", 180,
                        LocalDate.of(2015, 6, 1), OperationalStatus.ACTIVE));
    }

    @Test
    void rejectNullRequiredArguments() {
        final LocalDate d = LocalDate.of(2015, 6, 1);

        assertThrows(NullPointerException.class,
                () -> new FleetAircraft(null, "Co", "M", "Mfg", 180, d, OperationalStatus.ACTIVE));
        assertThrows(NullPointerException.class,
                () -> new FleetAircraft("R", null, "M", "Mfg", 180, d, OperationalStatus.ACTIVE));
        assertThrows(NullPointerException.class,
                () -> new FleetAircraft("R", "Co", null, "Mfg", 180, d, OperationalStatus.ACTIVE));
        assertThrows(NullPointerException.class,
                () -> new FleetAircraft("R", "Co", "M", null, 180, d, OperationalStatus.ACTIVE));
        assertThrows(NullPointerException.class,
                () -> new FleetAircraft("R", "Co", "M", "Mfg", 180, null, OperationalStatus.ACTIVE));
        assertThrows(NullPointerException.class,
                () -> new FleetAircraft("R", "Co", "M", "Mfg", 180, d, null));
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
                LocalDate.of(2015, 6, 1), OperationalStatus.RETIRED);
        assertThrows(IllegalStateException.class, a::decommission);
    }
}
