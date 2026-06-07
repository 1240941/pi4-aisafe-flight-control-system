package eapli.aicontrol.app.backoffice.console.presentation.flightplan;

import eapli.aicontrol.flightplanmanagement.application.AddWeatherDataToFlightPlanController;
import eapli.aicontrol.flightplanmanagement.domain.FlightPlan;
import eapli.framework.infrastructure.authz.application.exceptions.UnauthorizedException;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

public class AddWeatherDataToFlightPlanUI extends AbstractUI {

    private final AddWeatherDataToFlightPlanController controller = new AddWeatherDataToFlightPlanController();

    @Override
    protected boolean doShow() {
        System.out.println("Add weather data to one of your registered flight plans (US082).");
        System.out.println("Use a plan you registered (US080) where you are the assigned pilot.");

        final String flightDesignator = Console.readNonEmptyLine(
                "Flight designator:", "Flight designator is mandatory");
        final String mode = Console.readLine("Mode: [1] existing weather id  [2] inline wind data").trim();

        try {
            final FlightPlan plan = "2".equals(mode)
                    ? addInline(flightDesignator)
                    : addByReference(flightDesignator);
            printSuccess(plan);
        } catch (final UnauthorizedException ex) {
            System.out.println("Not authorized (PILOT role required).");
        } catch (final IllegalArgumentException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
        return false;
    }

    private FlightPlan addByReference(final String flightDesignator) {
        final long weatherId = readLong("Existing weather data id:");
        return controller.addWeatherByReference(flightDesignator, weatherId);
    }

    private FlightPlan addInline(final String flightDesignator) {
        final String areaCode = Console.readNonEmptyLine("Area code:", "Area code is mandatory");
        final LocalDateTime observation = readDateTime("Observation date/time (yyyy-MM-ddTHH:mm):");
        final double direction = readDouble("Wind direction (degrees 0-360):");
        final double speed = readDouble("Wind speed (m/s, positive):");
        return controller.addWeatherInline(flightDesignator, areaCode, observation, direction, speed);
    }

    private static long readLong(final String prompt) {
        while (true) {
            final String raw = Console.readNonEmptyLine(prompt, "Value is mandatory");
            try {
                final long value = Long.parseLong(raw.trim());
                if (value <= 0) {
                    System.out.println("Id must be positive.");
                    continue;
                }
                return value;
            } catch (final NumberFormatException ex) {
                System.out.println("Invalid number.");
            }
        }
    }

    private static double readDouble(final String prompt) {
        while (true) {
            final String raw = Console.readNonEmptyLine(prompt, "Value is mandatory");
            try {
                return Double.parseDouble(raw.trim());
            } catch (final NumberFormatException ex) {
                System.out.println("Invalid number.");
            }
        }
    }

    private static LocalDateTime readDateTime(final String prompt) {
        while (true) {
            final String raw = Console.readNonEmptyLine(prompt, "Date/time is mandatory");
            try {
                return LocalDateTime.parse(raw.trim());
            } catch (final DateTimeParseException ex) {
                System.out.println("Invalid date/time. Use yyyy-MM-ddTHH:mm.");
            }
        }
    }

    private static void printSuccess(final FlightPlan plan) {
        System.out.println("Weather data added to flight plan.");
        System.out.println("  Designator   : " + plan.flightDesignator());
        System.out.println("  Status       : " + plan.status());
        System.out.println("  Test status  : " + plan.testStatus());
        System.out.println("  Weather ids  : " + plan.weatherDataIds());
    }

    @Override
    public String headline() {
        return "Add weather data to flight plan";
    }
}
