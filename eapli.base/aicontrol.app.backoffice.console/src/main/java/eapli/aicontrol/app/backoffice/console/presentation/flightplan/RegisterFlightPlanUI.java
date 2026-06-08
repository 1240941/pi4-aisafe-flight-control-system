package eapli.aicontrol.app.backoffice.console.presentation.flightplan;

import eapli.aicontrol.flightplanmanagement.application.RegisterFlightPlanController;
import eapli.aicontrol.flightplanmanagement.domain.FlightPlan;
import eapli.aicontrol.flightplanmanagement.domain.PlanStatus;
import eapli.aicontrol.flightplanmanagement.domain.PlanTestStatus;
import eapli.framework.infrastructure.authz.application.exceptions.UnauthorizedException;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

public class RegisterFlightPlanUI extends AbstractUI {

    private final RegisterFlightPlanController controller = new RegisterFlightPlanController();

    @Override
    protected boolean doShow() {
        System.out.println("Register a flight plan for an existing active route.");
        System.out.println("Demo route after bootstrap: AI101 (AISafe, OPO → VSE).");
        System.out.println("The plan is saved as DRAFT / NOT_TESTED (validation is US085).");

        final String routeName = Console.readNonEmptyLine("Route name:", "Route name is mandatory");
        final String flightDesignator = Console.readNonEmptyLine(
                "Flight designator:", "Flight designator is mandatory");
        final String aircraftRegistration = Console.readNonEmptyLine(
                "Aircraft registration:", "Aircraft registration is mandatory");
        final LocalDateTime departure = readDepartureDateTime();
        final double fuelLoad = readFuelLoad();
        final String pilotEmail = Console.readNonEmptyLine(
                "Assigned pilot email:", "Assigned pilot email is mandatory");
        final String dslContent = readOptionalDslContent();

        try {
            final FlightPlan plan = controller.registerFlightPlan(
                    routeName,
                    flightDesignator,
                    aircraftRegistration,
                    departure,
                    fuelLoad,
                    pilotEmail,
                    dslContent);
            printSuccess(plan);
        } catch (final UnauthorizedException ex) {
            System.out.println("Not authorized (PILOT role required).");
        } catch (final IllegalArgumentException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
        return false;
    }

    private static LocalDateTime readDepartureDateTime() {
        while (true) {
            final String raw = Console.readNonEmptyLine(
                    "Departure date/time (yyyy-MM-ddTHH:mm):", "Departure date/time is mandatory");
            try {
                return LocalDateTime.parse(raw.trim());
            } catch (final DateTimeParseException ex) {
                System.out.println("Invalid date/time. Use yyyy-MM-ddTHH:mm (e.g. 2026-06-01T14:30).");
            }
        }
    }

    private static String readOptionalDslContent() {
        System.out.println("Flight plan DSL (optional). Paste lines; empty line to finish:");
        final StringBuilder builder = new StringBuilder();
        while (true) {
            final String line = Console.readLine("");
            if (line == null || line.isBlank()) {
                break;
            }
            if (!builder.isEmpty()) {
                builder.append(System.lineSeparator());
            }
            builder.append(line);
        }
        return builder.isEmpty() ? null : builder.toString();
    }

    private static double readFuelLoad() {
        while (true) {
            final String raw = Console.readNonEmptyLine("Fuel load (kg):", "Fuel load is mandatory");
            try {
                final double value = Double.parseDouble(raw.trim());
                if (value <= 0) {
                    System.out.println("Fuel load must be positive.");
                    continue;
                }
                return value;
            } catch (final NumberFormatException ex) {
                System.out.println("Invalid number.");
            }
        }
    }

    private static void printSuccess(final FlightPlan plan) {
        System.out.println("Flight plan registered successfully.");
        System.out.println("  Designator : " + plan.flightDesignator());
        System.out.println("  Route      : " + plan.routeName());
        System.out.println("  Aircraft   : " + plan.aircraftRegistration());
        System.out.println("  Departure  : " + plan.departureDateTime());
        System.out.println("  Fuel (kg)  : " + plan.fuelLoad());
        System.out.println("  Pilot      : " + plan.pilotEmail());
        System.out.println("  Status     : " + plan.status() + " (expected " + PlanStatus.DRAFT + ")");
        System.out.println("  Test status: " + plan.testStatus() + " (expected " + PlanTestStatus.NOT_TESTED + ")");
        if (plan.dslContent() != null) {
            System.out.println("  DSL stored  : yes (" + plan.dslContent().length() + " chars, not validated at registration)");
        }
    }

    @Override
    public String headline() {
        return "Register flight plan";
    }
}
