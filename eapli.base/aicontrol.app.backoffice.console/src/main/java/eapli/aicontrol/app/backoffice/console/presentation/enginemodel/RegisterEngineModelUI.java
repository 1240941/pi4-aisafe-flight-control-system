package eapli.aicontrol.app.backoffice.console.presentation.enginemodel;

import eapli.aicontrol.enginemodelmanagement.application.RegisterEngineModelController;
import eapli.aicontrol.enginemodelmanagement.domain.EngineType;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

public class RegisterEngineModelUI extends AbstractUI {
    private final RegisterEngineModelController controller = new RegisterEngineModelController();

    @Override
    protected boolean doShow() {
        final String name = Console.readNonEmptyLine("Model name:", "Model name is mandatory");
        final String manufacturer = Console.readNonEmptyLine("Manufacturer:", "Manufacturer is mandatory");
        final EngineType type = readEngineType();
        final double power = Console.readDouble("Power:");
        final String fuel = Console.readNonEmptyLine("Fuel:", "Fuel is mandatory");
        final double efficiency = Console.readDouble("Efficiency:");

        try {
            controller.registerEngineModel(name, manufacturer, type, power, fuel, efficiency);
            System.out.println("Engine model registered successfully.");
        } catch (final IllegalArgumentException ex) {
            System.out.println("Unable to register engine model: " + ex.getMessage());
        }
        return false;
    }

    private EngineType readEngineType() {
        while (true) {
            final String raw = Console.readNonEmptyLine(
                    "Engine type (TURBOPROP, TURBOFAN, TURBOJET, RAMJET, ELECTRIC_PROPELLER):",
                    "Engine type is mandatory");
            try {
                return EngineType.valueOf(raw.trim().toUpperCase());
            } catch (final IllegalArgumentException ex) {
                System.out.println("Invalid type. Please try again.");
            }
        }
    }

    @Override
    public String headline() {
        return "Register Engine Model";
    }
}
