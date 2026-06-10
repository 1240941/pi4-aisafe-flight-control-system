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
        final FlightRoute route = new FlightRoute("AI201", "AISafe", "OPO", "LPPR", "VSE", "LPVZ");

        assertFalse(repo.existsByRouteName("ai201"));

        final FlightRoute saved = repo.save(route);

        assertSame(route, saved);
        assertTrue(repo.existsByRouteName("AI201"));
        assertTrue(repo.existsByRouteName("ai201"));
    }

    @Test
    void findByRouteNameReturnsSavedRoute() {
        final FlightRoute route = new FlightRoute("AI202", "AISafe", "OPO", "LPPR", "LIS", "LPPT");
        repo.save(route);

        assertTrue(repo.findByRouteName("ai202").isPresent());
        assertEquals("AI202", repo.findByRouteName("AI202").orElseThrow().routeName());
        assertTrue(repo.findByRouteName("unknown").isEmpty());
    }
}
