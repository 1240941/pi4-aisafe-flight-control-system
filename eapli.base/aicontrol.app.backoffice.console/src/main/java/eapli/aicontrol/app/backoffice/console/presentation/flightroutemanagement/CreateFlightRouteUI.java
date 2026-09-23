package eapli.aicontrol.app.backoffice.console.presentation.flightroutemanagement;

import eapli.aicontrol.flightroutemanagement.application.CreateFlightRouteController;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

public class CreateFlightRouteUI extends AbstractUI {

    private final CreateFlightRouteController controller = new CreateFlightRouteController();

    @Override
    protected boolean doShow() {
        final String routeName = Console.readNonEmptyLine("Route name (e.g. AI123):", "Route name is mandatory");
        final String departureIata = Console.readNonEmptyLine("Departure airport IATA (3 letters):",
                "Departure IATA is mandatory");
        final String departureIcao = Console.readNonEmptyLine("Departure airport ICAO (4 letters):",
                "Departure ICAO is mandatory");
        final String arrivalIata = Console.readNonEmptyLine("Arrival airport IATA (3 letters):",
                "Arrival IATA is mandatory");
        final String arrivalIcao = Console.readNonEmptyLine("Arrival airport ICAO (4 letters):",
                "Arrival ICAO is mandatory");

        try {
            controller.createFlightRoute(routeName, departureIata, departureIcao, arrivalIata, arrivalIcao);
            System.out.println("Flight route created successfully.");
        } catch (final IllegalArgumentException | IllegalStateException ex) {
            System.out.println("Unable to create flight route: " + ex.getMessage());
        }
        return false;
    }

    @Override
    public String headline() {
        return "Create Flight Route";
    }
}
