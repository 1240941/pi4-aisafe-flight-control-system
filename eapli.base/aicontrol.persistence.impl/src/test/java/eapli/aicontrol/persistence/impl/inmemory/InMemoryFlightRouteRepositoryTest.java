package eapli.aicontrol.persistence.impl.inmemory;

import eapli.aicontrol.flightroutemanagement.domain.FlightRoute;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryFlightRouteRepositoryTest {

    private InMemoryFlightRouteRepository repo;

    @BeforeEach
    void setup() {
        repo = new InMemoryFlightRouteRepository();
    }

    @Test
    void saveAndExistsByRouteNameIsCaseInsensitive() {
        final FlightRoute route = new FlightRoute("AL201", "ALSafe", "OPO", "LPPR", "VSE", "LPVZ");

        assertFalse(repo.existsByRouteName("al201"));

        final FlightRoute saved = repo.save(route);

        assertSame(route, saved);
        assertTrue(repo.existsByRouteName("AL201"));
        assertTrue(repo.existsByRouteName("al201"));
    }

    @Test
    void findByRouteNameReturnsSavedRoute() {
        final FlightRoute route = new FlightRoute("AL202", "ALSafe", "OPO", "LPPR", "LIS", "LPPT");
        repo.save(route);

        assertTrue(repo.findByRouteName("al202").isPresent());
        assertEquals("AL202", repo.findByRouteName("AL202").orElseThrow().routeName());
        assertTrue(repo.findByRouteName("unknown").isEmpty());
    }
}
