package eapli.aicontrol.app.backoffice.console.infrastructure.bootstrap;

import eapli.aicontrol.airportmanagement.application.AirportRepositoryProvider;
import eapli.aicontrol.flightroutemanagement.application.CreateFlightRouteService;
import eapli.aicontrol.flightroutemanagement.application.FlightRouteRepositoryProvider;
import eapli.aicontrol.flightroutemanagement.repositories.FlightRouteRepository;
import eapli.aicontrol.usermanagement.repositories.DomainUserRepositoryProvider;

/**
 * Seeds a sample flight route for demonstration (US073).
 * Requires airports ({@link AirportBootstrapper}) and ATCC user ({@link UserBootstrapper}).
 */
public class FlightRouteBootstrapper {

    private final FlightRouteRepository flightRouteRepository = FlightRouteRepositoryProvider.get();
    private final CreateFlightRouteService service = new CreateFlightRouteService(
            flightRouteRepository,
            AirportRepositoryProvider.get(),
            DomainUserRepositoryProvider.get());

    public boolean execute() {
        if (flightRouteRepository.existsByRouteName("AL101")) {
            return true;
        }
        try {
            service.createFlightRoute("AL101", "OPO", "LPPR", "VSE", "LPVZ", "atcc.alsafe@alsafe.com");
            return true;
        } catch (final IllegalArgumentException | IllegalStateException ex) {
            return true;
        } catch (final Exception ex) {
            return false;
        }
    }
}
