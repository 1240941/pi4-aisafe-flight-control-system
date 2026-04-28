package eapli.aicontrol.app.backoffice.console.presentation.authz;

import eapli.aicontrol.usermanagement.application.ListUsersController;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.presentation.console.AbstractListUI;
import eapli.framework.visitor.Visitor;

public class ListUsersUI extends AbstractListUI<SystemUser> {
    private final ListUsersController controller = new ListUsersController();

    @Override
    public String headline() {
        return "List Users";
    }

    @Override
    protected String emptyMessage() {
        return "No users found.";
    }

    @Override
    protected Iterable<SystemUser> elements() {
        return controller.allUsers();
    }

    @Override
    protected Visitor<SystemUser> elementPrinter() {
        return new SystemUserPrinter();
    }

    @Override
    protected String elementName() {
        return "User";
    }

    @Override
    protected String listHeader() {
        return String.format("#  %-15s%-30s%-25s%-10s", "USERNAME", "EMAIL", "NAME", "STATUS");
    }
}
