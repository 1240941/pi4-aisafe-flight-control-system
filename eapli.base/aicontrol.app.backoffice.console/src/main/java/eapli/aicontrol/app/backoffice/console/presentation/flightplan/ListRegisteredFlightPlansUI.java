package eapli.aicontrol.app.backoffice.console.presentation.flightplan;

import eapli.aicontrol.flightplanmanagement.application.ListRegisteredFlightPlansController;
import eapli.aicontrol.flightplanmanagement.domain.FlightPlan;
import eapli.aicontrol.flightplanmanagement.domain.ImportedFlightPlan;
import eapli.framework.infrastructure.authz.application.exceptions.UnauthorizedException;
import eapli.framework.presentation.console.AbstractUI;

import java.util.List;

public class ListRegisteredFlightPlansUI extends AbstractUI {

    private final ListRegisteredFlightPlansController controller = new ListRegisteredFlightPlansController();

    @Override
    protected boolean doShow() {
        System.out.println("Registered and imported flight plans currently in the system.");
        try {
            printRegistered(controller.listRegistered());
            printImported(controller.listImported());
        } catch (final UnauthorizedException ex) {
            System.out.println("Not authorized (PILOT role required).");
        }
        return false;
    }

    private static void printRegistered(final List<FlightPlan> plans) {
        System.out.println();
        System.out.println("Registered flight plans (use designator for validation):");
        if (plans.isEmpty()) {
            System.out.println("  (none)");
            return;
        }
        for (final FlightPlan plan : plans) {
            System.out.printf(
                    "  %s | route %s | %s | %s | fuel %.0f kg | pilot %s | %s / %s%n",
                    plan.flightDesignator(),
                    plan.routeName(),
                    plan.aircraftRegistration(),
                    plan.departureDateTime(),
                    plan.fuelLoad(),
                    plan.pilotEmail(),
                    plan.status(),
                    plan.testStatus());
        }
    }

    private static void printImported(final List<ImportedFlightPlan> plans) {
        System.out.println();
        System.out.println("Imported DSL flight plans (US121):");
        if (plans.isEmpty()) {
            System.out.println("  (none)");
            return;
        }
        for (final ImportedFlightPlan plan : plans) {
            System.out.printf(
                    "  %s | %s | legs %d | %s -> %s%n",
                    plan.flightId(),
                    plan.kind(),
                    plan.legCount(),
                    plan.firstDepartureAirport(),
                    plan.lastArrivalAirport());
        }
    }

    @Override
    public String headline() {
        return "List flight plans";
    }
}
