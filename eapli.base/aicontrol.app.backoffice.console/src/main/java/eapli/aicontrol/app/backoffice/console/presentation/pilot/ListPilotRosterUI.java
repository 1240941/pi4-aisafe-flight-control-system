package eapli.aicontrol.app.backoffice.console.presentation.pilot;

import eapli.aicontrol.pilotmanagement.application.ListPilotRosterController;
import eapli.aicontrol.pilotmanagement.application.PilotRepositoryProvider;
import eapli.aicontrol.pilotmanagement.domain.Pilot;
import eapli.aicontrol.pilotmanagement.repositories.PilotRepository;
import eapli.aicontrol.usermanagement.repositories.DomainUserRepositoryProvider;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.presentation.console.AbstractUI;

import java.util.List;

public class ListPilotRosterUI extends AbstractUI {

    private final ListPilotRosterController controller =
            new ListPilotRosterController(
                    AuthzRegistry.authorizationService(),
                    PilotRepositoryProvider.get(),
                    DomainUserRepositoryProvider.get()
            );

    @Override
    protected boolean doShow() {

        System.out.println("=== Pilot Roster ===");

        try {
            final List<Pilot> pilots = controller.listRoster();

            if (pilots.isEmpty()) {
                System.out.println("No pilots found for your company.");
                return false;
            }

            System.out.printf("%-30s %-20s %-15s%n", "Email", "Name", "Position");

            for (final Pilot p : pilots) {
                System.out.printf(
                        "%-30s %-20s %-15s%n",
                        p.email().address(),
                        p.name(),
                        p.position()
                );
            }

        } catch (final IllegalStateException | IllegalArgumentException ex) {
            System.out.println("Error: " + ex.getMessage());
        }

        return false;
    }

    @Override
    public String headline() {
        return "Pilot Roster";
    }
}