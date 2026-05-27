package eapli.aicontrol.app.backoffice.console.presentation.flightplan;

import eapli.aicontrol.flightplanmanagement.application.ImportFlightPlanController;
import eapli.framework.infrastructure.authz.application.exceptions.UnauthorizedException;
import eapli.framework.presentation.console.AbstractUI;
import pt.isep.sem4pi.coreflightdsl.FlightPlanImportResult;
import pt.isep.sem4pi.coreflightdsl.domain.FlightPlanModel;
import pt.isep.sem4pi.coreflightdsl.domain.LegModel;

import java.nio.file.Path;
import java.util.Scanner;

public class ImportFlightPlanUI extends AbstractUI {

    private final ImportFlightPlanController controller = new ImportFlightPlanController();

    @Override
    protected boolean doShow() {
        System.out.println("Import a flight plan from a .flight file (Core Flight DSL).");
        System.out.println("The file is validated (lexical, syntactic, semantic) before use.");

        final Scanner scanner = new Scanner(System.in);
        System.out.print("Path to .flight file: ");
        final String rawPath = scanner.nextLine().trim();
        if (rawPath.isEmpty()) {
            System.out.println("No file path provided.");
            return false;
        }

        final Path path = Path.of(rawPath.replace("\"", ""));

        try {
            final FlightPlanImportResult result = controller.importFromPath(path);
            if (result.ok()) {
                printSuccess(result.plan().orElseThrow());
            } else {
                System.out.println("Import failed. Issues:");
                result.issues().forEach(issue -> System.out.println("  " + issue));
            }
        } catch (final UnauthorizedException ex) {
            System.out.println("Not authorized (PILOT role required).");
        } catch (final IllegalArgumentException ex) {
            System.out.println("Error: " + ex.getMessage());
        } catch (final Exception ex) {
            System.out.println("Unable to import flight plan: " + ex.getMessage());
        }

        return false;
    }

    private static void printSuccess(final FlightPlanModel plan) {
        System.out.println("Flight plan imported successfully.");
        System.out.println("  Flight id : " + plan.flightId());
        System.out.println("  Type      : " + plan.kind());
        plan.routeDesignator().ifPresent(route -> System.out.println("  Route     : " + route));
        plan.departureTimeRaw().ifPresent(time -> System.out.println("  Departure : " + time));
        System.out.println("  Legs      : " + plan.legs().size());
        int legIndex = 1;
        for (final LegModel leg : plan.legs()) {
            System.out.printf("    Leg %d: %s -> %s (%d segment(s), fuel %.0f %s)%n",
                    legIndex++,
                    leg.departureAirport(),
                    leg.arrivalAirport(),
                    leg.segments().size(),
                    leg.fuel().quantity().value(),
                    leg.fuel().quantity().unit());
        }
    }

    @Override
    public String headline() {
        return "Import flight plan from file";
    }
}
