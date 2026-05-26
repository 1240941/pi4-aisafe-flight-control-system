package eapli.aicontrol.app.backoffice.console.presentation.authz;

import eapli.aicontrol.usermanagement.application.DisableEnableUserController;
import eapli.framework.domain.repositories.ConcurrencyException;
import eapli.framework.domain.repositories.IntegrityViolationException;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.util.ArrayList;
import java.util.List;

/** Disable/enable backoffice users (administrator). */
public class DisableEnableUserUI extends AbstractUI {

    private final DisableEnableUserController controller = new DisableEnableUserController();

    @Override
    protected boolean doShow() {
        System.out.println("1 - Disable user (set INACTIVE)");
        System.out.println("2 - Enable user (set ACTIVE)");
        System.out.println("0 - Cancel");
        final int action = Console.readInteger("Choose option:");

        if (action == 0) {
            return false;
        }
        if (action == 1) {
            return runDisable();
        }
        if (action == 2) {
            return runEnable();
        }
        System.out.println("Invalid option.");
        return false;
    }

    private boolean runDisable() {
        final List<SystemUser> candidates = toList(controller.activeUsers());
        if (candidates.isEmpty()) {
            System.out.println("No active users to disable.");
            return false;
        }
        final SystemUser selected = selectUser(candidates, "DISABLE");
        if (selected == null) {
            return false;
        }
        try {
            controller.disableUser(selected);
            System.out.println("User disabled: " + selected.username());
        } catch (final IllegalArgumentException | IllegalStateException ex) {
            System.out.println("Unable to disable: " + ex.getMessage());
        } catch (final IntegrityViolationException | ConcurrencyException ex) {
            System.out.println("Unable to disable: " + ex.getMessage());
        }
        return false;
    }

    private boolean runEnable() {
        final List<SystemUser> candidates = toList(controller.inactiveUsers());
        if (candidates.isEmpty()) {
            System.out.println("No disabled users to enable.");
            return false;
        }
        final SystemUser selected = selectUser(candidates, "ENABLE");
        if (selected == null) {
            return false;
        }
        try {
            controller.enableUser(selected);
            System.out.println("User enabled: " + selected.username());
        } catch (final IllegalArgumentException | IllegalStateException ex) {
            System.out.println("Unable to enable: " + ex.getMessage());
        } catch (final IntegrityViolationException | ConcurrencyException ex) {
            System.out.println("Unable to enable: " + ex.getMessage());
        }
        return false;
    }

    private static List<SystemUser> toList(final Iterable<SystemUser> users) {
        final List<SystemUser> list = new ArrayList<>();
        for (final SystemUser user : users) {
            list.add(user);
        }
        return list;
    }

    private static SystemUser selectUser(final List<SystemUser> users, final String actionLabel) {
        System.out.println();
        System.out.printf("SELECT user to %s%n%n", actionLabel);
        System.out.printf("%-6s%-18s%-32s%-12s%n", "Nº", "Username", "Email", "Status");
        for (int i = 0; i < users.size(); i++) {
            final SystemUser user = users.get(i);
            final String status = user.isActive() ? "Enabled" : "Disabled";
            System.out.printf("%-6d%-18s%-32s%-12s%n", i + 1, user.username(), user.email(), status);
        }
        final int option = Console.readInteger("Enter user nº (0 to cancel):");
        if (option <= 0 || option > users.size()) {
            System.out.println("No user selected.");
            return null;
        }
        return users.get(option - 1);
    }

    @Override
    public String headline() {
        return "Disable / Enable user";
    }
}
