package eapli.aicontrol.app.backoffice.console.presentation.weatherdata;

import eapli.aicontrol.weatherdatamanagement.application.RegisterWeatherDataController;
import eapli.framework.infrastructure.authz.application.exceptions.UnauthorizedException;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

public class RegisterWeatherDataUI extends AbstractUI {
    private final RegisterWeatherDataController controller = new RegisterWeatherDataController();

    @Override
    protected boolean doShow() {
        final String areaCode = Console.readNonEmptyLine("Air control area code:", "Area code is mandatory");
        final LocalDateTime date = readObservationDate();
        final double windDirection = Console.readDouble("Wind direction (degrees, 0-360):");
        final double windSpeed = Console.readDouble("Wind speed (m/s):");

        try {
            controller.registerWeatherData(areaCode, date, windDirection, windSpeed);
            System.out.println("Weather data registered successfully.");
        } catch (final UnauthorizedException ex) {
            System.out.println("Not authorized for US041 (WEATHER_PERSON role required).");
        } catch (final IllegalArgumentException | IllegalStateException ex) {
            System.out.println("Unable to register weather data: " + ex.getMessage());
        }
        return false;
    }

    private LocalDateTime readObservationDate() {
        while (true) {
            final String raw = Console.readNonEmptyLine(
                    "Observation date-time (ISO, e.g. 2026-05-11T10:30:00):", "Date-time is mandatory");
            try {
                return LocalDateTime.parse(raw.trim());
            } catch (final DateTimeParseException ex) {
                System.out.println("Invalid date-time. Use ISO format yyyy-MM-ddTHH:mm:ss");
            }
        }
    }

    @Override
    public String headline() {
        return "Register Weather Data";
    }
}
