package eapli.aicontrol.app.backoffice.console.presentation.airport;

import eapli.aicontrol.airportmanagement.application.RegisterAirportController;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

public class RegisterAirportUI extends AbstractUI {
    private final RegisterAirportController controller = new RegisterAirportController();

    @Override
    protected boolean doShow() {
        final String name = Console.readNonEmptyLine("Airport name:", "Airport name is mandatory");
        final String town = Console.readNonEmptyLine("Town:", "Town is mandatory");
        final String iataCode = Console.readNonEmptyLine("IATA code:", "IATA code is mandatory");
        final String icaoCode = Console.readNonEmptyLine("ICAO code:", "ICAO code is mandatory");
        final double latitude = Console.readDouble("Latitude:");
        final double longitude = Console.readDouble("Longitude:");
        final double elevationInMeters = Console.readDouble("Elevation (meters):");
        final String airControlAreaId = Console.readNonEmptyLine("Air control area code:", "Area code is mandatory");
        final String countryId = Console.readNonEmptyLine("Country ISO code:", "Country is mandatory");

        try {
            controller.registerAirport(name, town, iataCode, icaoCode, latitude, longitude,
                    elevationInMeters, airControlAreaId, countryId);
            System.out.println("Airport registered successfully.");
        } catch (final IllegalArgumentException ex) {
            System.out.println("Unable to register airport: " + ex.getMessage());
        }

        return false;
    }

    @Override
    public String headline() {
        return "Register Airport";
    }
}
