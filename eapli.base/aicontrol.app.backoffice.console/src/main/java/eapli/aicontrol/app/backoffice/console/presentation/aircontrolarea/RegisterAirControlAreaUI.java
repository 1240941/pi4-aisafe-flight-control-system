package eapli.aicontrol.app.backoffice.console.presentation.aircontrolarea;

import eapli.aicontrol.aircontrolareamanagement.application.RegisterAirControlAreaController;
import eapli.aicontrol.aircontrolareamanagement.domain.AirControlArea;
import eapli.framework.presentation.console.AbstractUI;

import java.util.Scanner;

public class RegisterAirControlAreaUI extends AbstractUI {

    private final RegisterAirControlAreaController controller =
            new RegisterAirControlAreaController();

    @Override
    protected boolean doShow() {

        final Scanner scanner = new Scanner(System.in);

        System.out.println("=== Register Air Control Area ===");
        System.out.println("Define the area by its south-west and north-east corners.");
        System.out.println("North-East must be strictly north (higher latitude) AND east (higher longitude) of South-West.");

        System.out.print("Area Code: ");
        final String areaCode = scanner.nextLine();

        final double swLat = readDouble(scanner, "South-West Latitude:  ");
        final double swLon = readDouble(scanner, "South-West Longitude: ");
        final double neLat = readDouble(scanner, "North-East Latitude:  ");
        final double neLon = readDouble(scanner, "North-East Longitude: ");

        final double fuel = readDouble(scanner, "Min Fuel at Arrival: ");

        try {
            final AirControlArea area = controller.registerAirControlArea(
                    areaCode, fuel, swLat, swLon, neLat, neLon
            );

            System.out.println("Air Control Area created: " + area.areaCode());
            System.out.printf("  SW = (%.4f, %.4f), NE = (%.4f, %.4f)%n",
                    area.minLatitude(), area.minLongitude(),
                    area.maxLatitude(), area.maxLongitude());
        } catch (final Exception e) {
            System.out.println("Error: " + e.getMessage());
        }

        return false;
    }

    private static double readDouble(final Scanner scanner, final String prompt) {
        System.out.print(prompt);
        final String raw = scanner.nextLine();
        return Double.parseDouble(raw.trim().replace(',', '.'));
    }

    @Override
    public String headline() {
        return "Register Air Control Area";
    }
}
