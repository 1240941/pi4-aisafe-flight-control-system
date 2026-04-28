package eapli.aicontrol.app.backoffice.console.presentation.authz;

import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.visitor.Visitor;

public class SystemUserPrinter implements Visitor<SystemUser> {
    @Override
    public void visit(final SystemUser user) {
        final String status = user.isActive() ? "Enabled" : "Disabled";
        System.out.printf("%-15s%-30s%-25s%-10s%n", user.username(),
                user.email(), user.name().firstName() + " " + user.name().lastName(), status);
    }
}
