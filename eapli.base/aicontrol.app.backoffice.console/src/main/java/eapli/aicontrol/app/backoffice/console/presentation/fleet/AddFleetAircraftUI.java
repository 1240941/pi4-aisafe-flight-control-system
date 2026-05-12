package eapli.aicontrol.app.backoffice.console.presentation.fleet;

import eapli.aicontrol.fleetmanagement.application.AddAircraftToFleetController;
import eapli.aicontrol.fleetmanagement.domain.OperationalStatus;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.time.LocalDate;

public class AddFleetAircraftUI extends AbstractUI {

    private final AddAircraftToFleetController controller = new AddAircraftToFleetController();

    @Override
    protected boolean doShow() {
        final String registration = Console.readNonEmptyLine("Aircraft registration:", "Registration is mandatory");
        final String modelName = Console.readNonEmptyLine("Aircraft model name:", "Model is mandatory");
        final String manufacturerName = Console.readNonEmptyLine("Manufacturer name:", "Manufacturer is mandatory");
        final LocalDate manufactureDate = readDate("Manufacture date (yyyy-MM-dd):");
        final OperationalStatus status = readOperationalStatus();
        final String countryIso = Console.readNonEmptyLine("Country of registration (ISO 3166-1 alpha-2):",
                "Country code is mandatory");
        final String engineModel = Console.readNonEmptyLine("Engine model (must be certified for the model):",
                "Engine model is mandatory");
        final String engineMaker = Console.readNonEmptyLine("Engine manufacturer:",
                "Engine manufacturer is mandatory");
        final int economy = Console.readInteger("Economy seats:");
        final int business = Console.readInteger("Business seats:");
        final int firstClass = Console.readInteger("First class seats:");

        try {
            final var saved = controller.addAircraft(
                    registration, modelName, manufacturerName, manufactureDate, status,
                    countryIso, engineModel, engineMaker, economy, business, firstClass);
            System.out.printf("Aircraft added: %s | %s | total seats configured=%d%n",
                    saved.registration(), saved.operationalStatus(), saved.totalPassengerSeatsConfigured());
        } catch (final IllegalArgumentException | IllegalStateException ex) {
            System.out.println("Unable to add aircraft: " + ex.getMessage());
        }
        return false;
    }

    private static LocalDate readDate(final String prompt) {
        while (true) {
            final String line = Console.readNonEmptyLine(prompt, "Date is required");
            try {
                return LocalDate.parse(line.trim());
            } catch (final Exception ex) {
                System.out.println("Invalid date; use yyyy-MM-dd.");
            }
        }
    }

    private static OperationalStatus readOperationalStatus() {
        System.out.println("Operational status:");
        System.out.println("1 - ACTIVE");
        System.out.println("2 - MAINTENANCE");
        System.out.println("3 - RETIRED");
        final int opt = Console.readInteger("Choose (1-3):");
        return switch (opt) {
            case 1 -> OperationalStatus.ACTIVE;
            case 2 -> OperationalStatus.MAINTENANCE;
            case 3 -> OperationalStatus.RETIRED;
            default -> throw new IllegalArgumentException("Unknown operational status option");
        };
    }

    @Override
    public String headline() {
        return "Add aircraft to company fleet (US070)";
    }
}
