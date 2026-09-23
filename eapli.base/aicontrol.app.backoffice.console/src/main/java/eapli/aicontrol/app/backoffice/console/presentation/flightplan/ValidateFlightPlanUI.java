package eapli.aicontrol.app.backoffice.console.presentation.flightplan;

import eapli.aicontrol.flightplanmanagement.domain.FlightPlan;
import eapli.aicontrol.flightplanmanagement.domain.PlanStatus;
import eapli.aicontrol.flightplanvalidation.application.ValidateFlightPlanController;
import eapli.aicontrol.flightplanvalidation.domain.FlightPlanValidationReport;
import eapli.aicontrol.flightplanvalidation.domain.ValidationIssue;
import eapli.framework.infrastructure.authz.application.exceptions.UnauthorizedException;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

public class ValidateFlightPlanUI extends AbstractUI {

    private final ValidateFlightPlanController controller = new ValidateFlightPlanController();

    @Override
    protected boolean doShow() {
        System.out.println("Validate/test a registered flight plan (US085).");
        System.out.println("The plan must exist and you must be the assigned pilot or belong to the route company.");
        System.out.println("Physics simulation requires simulator.enabled=true and simulator.executable in application.properties.");

        final String designator = Console.readNonEmptyLine(
                "Flight designator:", "Flight designator is mandatory");

        try {
            final FlightPlanValidationReport report = controller.validateFlightPlan(designator.trim());
            printReport(report);
        } catch (final UnauthorizedException ex) {
            System.out.println("Not authorized (PILOT role required).");
        } catch (final IllegalArgumentException ex) {
            System.out.println("Error: " + ex.getMessage());
            System.out.println("Tip: use Flight Plans > List flight plans to see available designators.");
        }
        return false;
    }

    private static void printReport(final FlightPlanValidationReport report) {
        System.out.println();
        System.out.println("Validation result for " + report.flightDesignator() + ": "
                + (report.ok() ? "PASS" : "FAIL"));
        report.weatherSnapshotId().ifPresent(id ->
                System.out.println("  Weather snapshot: " + id));

        if (report.ok()) {
            report.updatedPlan().ifPresent(ValidateFlightPlanUI::printValidatedPlan);
            return;
        }

        System.out.println("  Issues:");
        for (final ValidationIssue issue : report.issues()) {
            System.out.println("    [" + issue.scope() + "] " + issue.code() + " — " + issue.message());
        }
    }

    private static void printValidatedPlan(final FlightPlan plan) {
        System.out.println("  Plan status     : " + plan.status() + " (expected " + PlanStatus.VALIDATED + ")");
        System.out.println("  Test status     : " + plan.testStatus());
        System.out.println("  Aircraft        : " + plan.aircraftRegistration());
        System.out.println("  Departure       : " + plan.departureDateTime());
    }

    @Override
    public String headline() {
        return "Validate flight plan";
    }
}
