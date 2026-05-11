package eapli.aicontrol.app.backoffice.console.presentation.fleet;

import eapli.aicontrol.fleetmanagement.application.DecommissionFleetAircraftController;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

public class DecommissionFleetUI extends AbstractUI {

    private final DecommissionFleetAircraftController controller = new DecommissionFleetAircraftController();

    @Override
    protected boolean doShow() {
        final String registration = Console.readNonEmptyLine("Aircraft registration:", "Registration is mandatory");
        try {
            controller.decommissionAircraft(registration);
            System.out.println("Aircraft decommissioned (RETIRED).");
        } catch (final IllegalArgumentException | IllegalStateException ex) {
            System.out.println("Unable to decommission: " + ex.getMessage());
        }
        return false;
    }

    @Override
    public String headline() {
        return "Decommission aircraft (US071)";
    }
}
