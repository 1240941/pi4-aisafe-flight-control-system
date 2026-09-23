package eapli.aicontrol.app.backoffice.console.infrastructure.bootstrap;

import eapli.aicontrol.flightroutemanagement.application.FlightRouteRepositoryProvider;
import eapli.aicontrol.flightroutemanagement.domain.FlightRoute;
import eapli.aicontrol.flightroutemanagement.repositories.FlightRouteRepository;

/**
 * Seeds a sample flight route for demonstration (US073).
 * Requires airports ({@link AirportBootstrapper}) and company AISafe.
 */
public class FlightRouteBootstrapper {

    private static final String DEMO_ROUTE = "AI101";

    private final FlightRouteRepository flightRouteRepository = FlightRouteRepositoryProvider.get();

    public boolean execute() {
        if (flightRouteRepository.existsByRouteName(DEMO_ROUTE)) {
            return true;
        }
        try {
            flightRouteRepository.save(new FlightRoute(
                    DEMO_ROUTE, "AISafe", "OPO", "LPPR", "VSE", "LPVZ"));
            return true;
        } catch (final IllegalArgumentException ex) {
            System.err.println("Flight route bootstrap failed: " + ex.getMessage());
            return false;
        } catch (final Exception ex) {
            System.err.println("Flight route bootstrap failed: " + ex.getMessage());
            ex.printStackTrace(System.err);
            return false;
        }
    }
}
