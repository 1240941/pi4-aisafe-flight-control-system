package eapli.aicontrol.app.backoffice.console.presentation;

import eapli.aicontrol.app.backoffice.console.presentation.authz.ListUsersUI;
import eapli.aicontrol.app.backoffice.console.presentation.enginemodel.RegisterEngineModelUI;
import eapli.framework.actions.Actions;
import eapli.framework.actions.menu.Menu;
import eapli.framework.presentation.console.AbstractUI;
import eapli.framework.presentation.console.ExitWithMessageAction;
import eapli.framework.presentation.console.menu.MenuItemRenderer;
import eapli.framework.presentation.console.menu.MenuRenderer;
import eapli.framework.presentation.console.menu.VerticalMenuRenderer;

public class MainMenu extends AbstractUI {
    private static final int EXIT_OPTION = 0;
    private static final int USERS_MENU_OPTION = 1;
    private static final int ENGINE_MODELS_MENU_OPTION = 2;

    @Override
    protected boolean doShow() {
        final Menu menu = new Menu();
        final Menu usersMenu = new Menu("Users >");
        usersMenu.addItem(1, "List users", new ListUsersUI()::show);
        usersMenu.addItem(0, "Return", Actions.SUCCESS);
        menu.addSubMenu(USERS_MENU_OPTION, usersMenu);

        final Menu engineModelsMenu = new Menu("Engine Models >");
        engineModelsMenu.addItem(1, "Register engine model", new RegisterEngineModelUI()::show);
        engineModelsMenu.addItem(0, "Return", Actions.SUCCESS);
        menu.addSubMenu(ENGINE_MODELS_MENU_OPTION, engineModelsMenu);
        menu.addItem(EXIT_OPTION, "Exit", new ExitWithMessageAction("Bye"));

        final MenuRenderer renderer = new VerticalMenuRenderer(menu, MenuItemRenderer.DEFAULT);
        return renderer.render();
    }

    @Override
    public String headline() {
        return "AIControl Backoffice";
    }
}
