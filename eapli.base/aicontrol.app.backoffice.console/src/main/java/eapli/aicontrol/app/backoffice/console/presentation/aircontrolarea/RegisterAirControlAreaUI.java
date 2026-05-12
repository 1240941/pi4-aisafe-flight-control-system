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

        System.out.print("Area Code: ");
        final String areaCode = scanner.nextLine();

        System.out.print("Corner 1 Latitude: ");
        final double lat1 = Double.parseDouble(scanner.nextLine());

        System.out.print("Corner 1 Longitude: ");
        final double lon1 = Double.parseDouble(scanner.nextLine());

        System.out.print("Corner 2 Latitude: ");
        final double lat2 = Double.parseDouble(scanner.nextLine());

        System.out.print("Corner 2 Longitude: ");
        final double lon2 = Double.parseDouble(scanner.nextLine());

        System.out.print("Min Fuel at Arrival: ");
        final double fuel = Double.parseDouble(scanner.nextLine());

        try {
            AirControlArea area = controller.registerAirControlArea(
                    areaCode,fuel, lat1, lon1, lat2, lon2
            );

            System.out.println("Air Control Area created: " + area.areaCode());
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }

        return false;
    }

    @Override
    public String headline() {
        return "Register Air Control Area";
    }
}