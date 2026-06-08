package eapli.aicontrol.app.backoffice.console.presentation.flightplan;

import eapli.aicontrol.flightplanmanagement.application.AddWeatherDataToFlightPlanController;
import eapli.aicontrol.flightplanmanagement.domain.FlightPlan;
import eapli.aicontrol.weatherdatamanagement.application.ConsultWeatherDataController;
import eapli.aicontrol.weatherdatamanagement.domain.WeatherData;
import eapli.aicontrol.weatherdatamanagement.domain.WeatherDataEntry;
import eapli.framework.infrastructure.authz.application.exceptions.UnauthorizedException;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class AddWeatherDataToFlightPlanUI extends AbstractUI {

    private final AddWeatherDataToFlightPlanController controller = new AddWeatherDataToFlightPlanController();
    private final ConsultWeatherDataController consultController = new ConsultWeatherDataController();

    @Override
    protected boolean doShow() {
        System.out.println("Add weather data to one of your registered flight plans (US082).");
        System.out.println("Browse existing observations (US043) and select one by id.");

        final String flightDesignator = Console.readNonEmptyLine(
                "Flight designator:", "Flight designator is mandatory");

        try {
            final long weatherId = selectWeatherObservation();
            final FlightPlan plan = controller.addWeatherByReference(flightDesignator, weatherId);
            printSuccess(plan);
        } catch (final UnauthorizedException ex) {
            System.out.println("Not authorized (PILOT role required).");
        } catch (final IllegalArgumentException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
        return false;
    }

    private long selectWeatherObservation() {
        final String areaCode = Console.readNonEmptyLine("Air control area code:", "Area code is mandatory");
        final LocalDate day = readDay();
        final List<WeatherDataEntry> entries = new ArrayList<>();
        for (final WeatherDataEntry entry : consultController.consultWeatherDataEntries(areaCode, day)) {
            entries.add(entry);
        }
        if (entries.isEmpty()) {
            throw new IllegalArgumentException("no weather observations for area " + areaCode.trim() + " on " + day);
        }
        System.out.printf("Observations for %s on %s:%n", areaCode.trim(), day);
        for (final WeatherDataEntry entry : entries) {
            final WeatherData w = entry.weatherData();
            System.out.printf(
                    "  id=%d | at=%s | windDir=%.1f deg | windSpeed=%.2f m/s | dataSourceId=%s | recordedBy=%s%n",
                    entry.id(),
                    w.date(),
                    w.windDirection(),
                    w.windSpeed(),
                    formatDataSourceId(w.dataSourceId()),
                    w.weatherPersonEmail());
        }
        return readLong("Weather data id to associate:");
    }

    private static String formatDataSourceId(final java.util.Optional<String> dataSourceId) {
        return dataSourceId.filter(id -> !id.isBlank()).orElse("(manual)");
    }

    private static LocalDate readDay() {
        while (true) {
            final String raw = Console.readNonEmptyLine("Day (yyyy-MM-dd):", "Day is mandatory");
            try {
                return LocalDate.parse(raw.trim());
            } catch (final DateTimeParseException ex) {
                System.out.println("Invalid date. Use yyyy-MM-dd.");
            }
        }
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
