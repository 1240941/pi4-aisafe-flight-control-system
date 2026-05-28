package eapli.aicontrol.app.backoffice.console.presentation.aircraftmodelmanagement;

import eapli.aicontrol.aircraftmodelmanagement.application.AddCertifiedEngineController;
import eapli.aicontrol.aircraftmodelmanagement.application.AircraftModelRepositoryProvider;
import eapli.aicontrol.enginemodelmanagement.application.EngineModelRepositoryProvider;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

public class AddCertifiedEngineUI extends AbstractUI {

    private final AddCertifiedEngineController controller = new AddCertifiedEngineController(
            AircraftModelRepositoryProvider.get(),
            EngineModelRepositoryProvider.get()
    );

    @Override
    protected boolean doShow() {
        final String aircraftModelName = Console.readNonEmptyLine("Aircraft model name:", "Aircraft model is mandatory");
        final String aircraftManufacturer = Console.readNonEmptyLine("Aircraft manufacturer:",
                "Aircraft manufacturer is mandatory");
        final String engineModelName = Console.readNonEmptyLine("Engine model name:", "Engine model is mandatory");
        final String engineManufacturer = Console.readNonEmptyLine("Engine manufacturer:",
                "Engine manufacturer is mandatory");

        try {
            controller.addCertifiedEngine(aircraftModelName, aircraftManufacturer, engineModelName, engineManufacturer);
            System.out.println("Certified engine added successfully.");
        } catch (final IllegalArgumentException | IllegalStateException ex) {
            System.out.println("Unable to add certified engine: " + ex.getMessage());
        }
        return false;
    }

    @Override
    public String headline() {
        return "Add Certified Engine";
    }
}
