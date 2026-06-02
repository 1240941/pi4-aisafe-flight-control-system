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
        final FlightRoute route = new FlightRoute("AL401", "ALSafe", "OPO", "LPPR", "VSE", "LPVZ");

        assertFalse(repo.existsByRouteName("al401"));

        final FlightRoute saved = repo.save(route);

        assertEquals("AL401", saved.routeName());
        assertTrue(repo.existsByRouteName("AL401"));
        assertTrue(repo.existsByRouteName("al401"));
    }

    @Test
    void findByRouteNameReturnsSavedRoute() {
        final FlightRoute route = new FlightRoute("AL402", "ALSafe", "OPO", "LPPR", "LIS", "LPPT");
        repo.save(route);

        assertTrue(repo.findByRouteName("al402").isPresent());
        assertEquals("AL402", repo.findByRouteName("AL402").orElseThrow().routeName());
        assertTrue(repo.findByRouteName("unknown").isEmpty());
    }
}
