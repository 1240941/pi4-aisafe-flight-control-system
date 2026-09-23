package eapli.aicontrol.app.backoffice.console.presentation.flightroutemanagement;

import eapli.aicontrol.flightroutemanagement.application.DeactivateFlightRouteController;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class DeactivateFlightRouteUI extends AbstractUI {

    private final DeactivateFlightRouteController controller = new DeactivateFlightRouteController();

    @Override
    protected boolean doShow() {
        final String routeName = Console.readNonEmptyLine("Route name:", "Route name is mandatory");
        final String dateText = Console.readNonEmptyLine("Deactivation date (yyyy-MM-dd):", "Date is mandatory");
        try {
            controller.deactivateRoute(routeName, LocalDate.parse(dateText.trim()));
            System.out.println("Flight route deactivation scheduled successfully.");
        } catch (final DateTimeParseException ex) {
            System.out.println("Invalid date format. Use yyyy-MM-dd.");
        } catch (final IllegalArgumentException | IllegalStateException ex) {
            System.out.println("Unable to deactivate flight route: " + ex.getMessage());
        }
        return false;
    }

    @Override
    public String headline() {
        return "Deactivate Flight Route";
    }
}
