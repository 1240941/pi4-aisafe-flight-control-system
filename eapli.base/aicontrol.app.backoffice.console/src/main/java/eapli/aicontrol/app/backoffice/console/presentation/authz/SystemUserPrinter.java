package eapli.aicontrol.app.backoffice.console.presentation.authz;

import eapli.aicontrol.usermanagement.application.BackofficeUserView;
import eapli.framework.visitor.Visitor;

public class SystemUserPrinter implements Visitor<BackofficeUserView> {
    @Override
    public void visit(final BackofficeUserView user) {
        System.out.printf("%-15s%-30s%-25s%-10s%n", user.username(),
                user.email(), user.name(), user.status());
    }
}
