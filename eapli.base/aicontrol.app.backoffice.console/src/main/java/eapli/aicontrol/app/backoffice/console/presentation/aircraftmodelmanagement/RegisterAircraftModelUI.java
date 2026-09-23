package eapli.aicontrol.app.backoffice.console.presentation.aircraftmodelmanagement;

import eapli.aicontrol.aircraftmodelmanagement.application.RegisterAircraftModelController;
import eapli.aicontrol.aircraftmodelmanagement.domain.AircraftType;
import eapli.aicontrol.aircraftmodelmanagement.domain.CertifiedEngineReference;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.util.ArrayList;
import java.util.List;

public class RegisterAircraftModelUI extends AbstractUI {
    private final RegisterAircraftModelController controller = new RegisterAircraftModelController();

    @Override
    protected boolean doShow() {
        final String name = Console.readNonEmptyLine("Aircraft model name:", "Name is mandatory");
        final String manufacturer = Console.readNonEmptyLine("Aircraft manufacturer:", "Manufacturer is mandatory");
        final AircraftType type = readAircraftType();
        final int seats = Console.readInteger("Max passenger seats:");
        final double fuel = Console.readDouble("Max fuel capacity:");
        final double range = Console.readDouble("Max range:");
        final double oew = Console.readDouble("Operating empty weight:");
        final double mtow = Console.readDouble("Max takeoff weight:");
        final double mlw = Console.readDouble("Max landing weight:");
        final double lift = Console.readDouble("Lift coefficient:");
        final double drag = Console.readDouble("Drag coefficient:");
        final double wing = Console.readDouble("Wing area:");
        final double ceiling = Console.readDouble("Service ceiling:");
        final double speed = Console.readDouble("Cruise speed:");
        final List<CertifiedEngineReference> engines = readCertifiedEngines();

        try {
            controller.registerAircraftModel(name, manufacturer, type, seats, fuel, range, oew, mtow, mlw, lift, drag,
                    wing, ceiling, speed, engines);
            System.out.println("Aircraft model registered successfully.");
        } catch (final IllegalArgumentException | IllegalStateException ex) {
            System.out.println("Unable to register aircraft model: " + ex.getMessage());
        }
        return false;
    }

    private List<CertifiedEngineReference> readCertifiedEngines() {
        final List<CertifiedEngineReference> engines = new ArrayList<>();
        do {
            final String engineName = Console.readNonEmptyLine("Certified engine model name:",
                    "Engine model name is mandatory");
            final String engineMfr = Console.readNonEmptyLine("Certified engine manufacturer:",
                    "Engine manufacturer is mandatory");
            engines.add(new CertifiedEngineReference(engineName, engineMfr));
        } while (readYes("Add another certified engine?"));
        return engines;
    }

    private boolean readYes(final String prompt) {
        while (true) {
            final String raw = Console.readNonEmptyLine(prompt + " (y/n):", "Answer is mandatory").trim().toLowerCase();
            if ("y".equals(raw) || "yes".equals(raw)) {
                return true;
            }
            if ("n".equals(raw) || "no".equals(raw)) {
                return false;
            }
            System.out.println("Please answer y or n.");
        }
    }

    private AircraftType readAircraftType() {
        while (true) {
            final String raw = Console.readNonEmptyLine("Aircraft type (PASSENGER, CARGO, MIXED):",
                    "Aircraft type is mandatory");
            try {
                return AircraftType.valueOf(raw.trim().toUpperCase());
            } catch (final IllegalArgumentException ex) {
                System.out.println("Invalid type. Please try again.");
            }
        }
    }

    @Override
    public String headline() {
        return "Register Aircraft Model";
    }
}
