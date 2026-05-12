package eapli.aicontrol.app.backoffice.console.presentation.fleet;

import eapli.aicontrol.fleetmanagement.application.ListFleetController;
import eapli.aicontrol.fleetmanagement.domain.FleetAircraft;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.util.List;

public class ListFleetUI extends AbstractUI {

    private final ListFleetController controller = new ListFleetController();

    @Override
    protected boolean doShow() {
        System.out.println("1 - List entire fleet (US072)");
        System.out.println("2 - List fleet by model (US072a)");
        System.out.println("3 - List fleet by maker (US072b)");
        System.out.println("4 - List fleet by capacity (US072c)");
        System.out.println("5 - List fleet by age in years (US072d)");
        final int option = Console.readInteger("Choose option (0 to cancel):");
        if (option == 0) {
            return false;
        }
        try {
            final List<FleetAircraft> rows = switch (option) {
                case 1 -> controller.listFleet();
                case 2 -> controller.listFleetByModel(
                        Console.readNonEmptyLine("Model name:", "Model is mandatory"));
                case 3 -> controller.listFleetByMaker(
                        Console.readNonEmptyLine("Manufacturer name:", "Manufacturer is mandatory"));
                case 4 -> controller.listFleetByCapacity(
                        Console.readInteger("Passenger capacity (exact):"));
                case 5 -> controller.listFleetByAgeYears(
                        Console.readInteger("Aircraft age (whole years):"));
                default -> throw new IllegalArgumentException("Unknown option");
            };
            printFleet(rows);
        } catch (final IllegalArgumentException | IllegalStateException ex) {
            System.out.println("Unable to list fleet: " + ex.getMessage());
        }
        return false;
    }

    private static void printFleet(final List<FleetAircraft> rows) {
        if (rows.isEmpty()) {
            System.out.println("(no aircraft match)");
            return;
        }
        for (final FleetAircraft a : rows) {
            System.out.printf("%s | %s | %s | %s | modelMax=%d | configured E/B/F=%d/%d/%d | regCountry=%s | %s | engine=%s (%s)%n",
                    a.registration(), a.companyName(), a.modelName(), a.manufacturerName(),
                    a.maxPassengerSeats(),
                    a.economySeats(), a.businessSeats(), a.firstSeats(),
                    a.countryIsoCode(), a.manufactureDate(), a.operationalStatus(),
                    a.engineModelName(), a.engineManufacturerName());
        }
    }

    @Override
    public String headline() {
        return "Fleet listing (Air Transport Company collaborator)";
    }
}
