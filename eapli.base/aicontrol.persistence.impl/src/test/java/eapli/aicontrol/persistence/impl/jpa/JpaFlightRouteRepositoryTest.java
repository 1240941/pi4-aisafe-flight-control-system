package eapli.aicontrol.persistence.impl.jpa;

import eapli.aicontrol.flightroutemanagement.domain.FlightRoute;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JpaFlightRouteRepositoryTest {

    private JpaFlightRouteRepository repo;

    @BeforeEach
    void setup() {
        repo = new JpaFlightRouteRepository();
        repo.deleteAllForTests();
    }

    @Test
    void saveAndExistsByRouteNameIsCaseInsensitive() {
        final FlightRoute route = new FlightRoute("AI401", "AISafe", "OPO", "LPPR", "VSE", "LPVZ");

        assertFalse(repo.existsByRouteName("ai401"));

        final FlightRoute saved = repo.save(route);

        assertEquals("AI401", saved.routeName());
        assertTrue(repo.existsByRouteName("AI401"));
        assertTrue(repo.existsByRouteName("ai401"));
    }

    @Test
    void findByRouteNameReturnsSavedRoute() {
        final FlightRoute route = new FlightRoute("AI402", "AISafe", "OPO", "LPPR", "LIS", "LPPT");
        repo.save(route);

        assertTrue(repo.findByRouteName("ai402").isPresent());
        assertEquals("AI402", repo.findByRouteName("AI402").orElseThrow().routeName());
        assertTrue(repo.findByRouteName("unknown").isEmpty());
    }
}
