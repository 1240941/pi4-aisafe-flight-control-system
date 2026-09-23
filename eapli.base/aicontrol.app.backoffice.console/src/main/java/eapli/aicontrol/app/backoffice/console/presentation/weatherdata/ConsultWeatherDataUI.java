package eapli.aicontrol.app.backoffice.console.presentation.weatherdata;

import eapli.aicontrol.weatherdatamanagement.application.ConsultWeatherDataController;
import eapli.aicontrol.weatherdatamanagement.domain.WeatherDataEntry;
import eapli.framework.infrastructure.authz.application.exceptions.UnauthorizedException;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class ConsultWeatherDataUI extends AbstractUI {
    private final ConsultWeatherDataController controller = new ConsultWeatherDataController();

    @Override
    protected boolean doShow() {
        final String areaCode = Console.readNonEmptyLine("Air control area code:", "Area code is mandatory");
        final LocalDate day = readDay();

        try {
            final Iterable<WeatherDataEntry> rows = controller.consultWeatherDataEntries(areaCode, day);
            printResults(areaCode, day, rows);
        } catch (final UnauthorizedException ex) {
            System.out.println("Not authorized (WEATHER_PERSON, PILOT, or FLIGHT_CONTROL_OPERATOR required).");
        } catch (final IllegalArgumentException | IllegalStateException ex) {
            System.out.println("Unable to consult weather data: " + ex.getMessage());
        }
        return false;
    }

    private static LocalDate readDay() {
        while (true) {
            final String raw = Console.readNonEmptyLine(
                    "Day (yyyy-MM-dd):", "Day is mandatory");
            try {
                return LocalDate.parse(raw.trim());
            } catch (final DateTimeParseException ex) {
                System.out.println("Invalid date. Use yyyy-MM-dd.");
            }
        }
    }

    private static void printResults(final String areaCode, final LocalDate day, final Iterable<WeatherDataEntry> rows) {
        System.out.printf("Weather data for area %s on %s:%n", areaCode.trim(), day);
        boolean any = false;
        for (final WeatherDataEntry entry : rows) {
            any = true;
            final var w = entry.weatherData();
            final String source = w.dataSourceId().filter(id -> !id.isBlank()).orElse("(manual)");
            System.out.printf(
                    "  id=%d | %s | windDir=%.1f deg | windSpeed=%.2f m/s | dataSourceId=%s | recordedBy=%s%n",
                    entry.id(), w.date(), w.windDirection(), w.windSpeed(), source, w.weatherPersonEmail());
        }
        if (!any) {
            System.out.println("  (no observations for this area and day)");
        }
    }

    @Override
    public String headline() {
        return "Consult Weather Data";
    }
}
