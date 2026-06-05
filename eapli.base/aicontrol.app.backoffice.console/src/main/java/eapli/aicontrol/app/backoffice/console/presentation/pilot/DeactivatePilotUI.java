package eapli.aicontrol.app.backoffice.console.presentation.pilot;

import eapli.aicontrol.pilotmanagement.application.DeactivatePilotController;
import eapli.aicontrol.pilotmanagement.domain.Pilot;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

public class DeactivatePilotUI extends AbstractUI {

    private final DeactivatePilotController controller = new DeactivatePilotController();

    @Override
    protected boolean doShow() {
        final String pilotEmail = Console.readNonEmptyLine("Pilot email:", "Pilot email is mandatory");

        try {
            final Pilot pilot = controller.deactivatePilot(pilotEmail);
            System.out.println("Pilot deactivated successfully. Status: " + pilot.pilotStatus());
        } catch (final IllegalArgumentException | IllegalStateException ex) {
            System.out.println("Unable to deactivate pilot: " + ex.getMessage());
        }
        return false;
    }

    @Override
    public String headline() {
        return "Deactivate Pilot";
    }
}
