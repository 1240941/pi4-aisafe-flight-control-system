package eapli.aicontrol.persistence.impl.jpa;

import eapli.aicontrol.airportmanagement.domain.Airport;
import eapli.aicontrol.airportmanagement.domain.AirportCoordinates;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.stream.StreamSupport;

import static org.junit.jupiter.api.Assertions.*;

class JpaAirportRepositoryTest {

    private JpaAirportRepository repo;

    @BeforeEach
    void setup() {
        repo = new JpaAirportRepository();
        repo.deleteAllForTests();
    }

    @Test
    void saveExistsFindAll() {
        final Airport airport = new Airport(
                "Lisbon Airport",
                "Lisbon",
                "LIS",
                "LPPT",
                new AirportCoordinates(10, 20),
                100,
                "ACA1",
                "PT");

        assertFalse(repo.existsByIataCode("LIS"));

        repo.save(airport);

        assertTrue(repo.existsByIataCode("LIS"));
        assertTrue(repo.existsByIcaoCode("LPPT"));
        assertEquals(1, StreamSupport.stream(repo.findAll().spliterator(), false).count());
    }

    @Test
    void existsByIataCodeAndIcaoCodeRequiresBothOnSameAirport() {
        repo.save(new Airport(
                "Porto Airport",
                "Porto",
                "OPO",
                "LPPR",
                new AirportCoordinates(41.2, -8.6),
                69,
                "ACA1",
                "PT"));

        assertTrue(repo.existsByIataCodeAndIcaoCode("OPO", "LPPR"));
        assertTrue(repo.existsByIataCodeAndIcaoCode("opo", "lppr"));
        assertFalse(repo.existsByIataCodeAndIcaoCode("OPO", "LPPT"));
        assertFalse(repo.existsByIataCodeAndIcaoCode("LIS", "LPPR"));
    }
}
