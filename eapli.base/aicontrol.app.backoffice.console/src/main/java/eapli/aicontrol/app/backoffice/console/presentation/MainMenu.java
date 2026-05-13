package eapli.aicontrol.app.backoffice.console.presentation;

import eapli.aicontrol.app.backoffice.console.presentation.aircontrolarea.RegisterAirControlAreaUI;
import eapli.aicontrol.app.backoffice.console.presentation.authz.ListUsersUI;
import eapli.aicontrol.app.backoffice.console.presentation.costumerscollaborator.ListCustomerCollaboratorsUI;
import eapli.aicontrol.app.backoffice.console.presentation.usermanagement.RegisterUserUI;
import eapli.aicontrol.app.backoffice.console.presentation.airtransportcompany.RegisterAirTransportCompanyUI;
import eapli.aicontrol.app.backoffice.console.presentation.airport.RegisterAirportUI;
import eapli.aicontrol.app.backoffice.console.presentation.aircraftmodelmanagement.RegisterAircraftModelUI;
import eapli.aicontrol.app.backoffice.console.presentation.enginemodel.RegisterEngineModelUI;
import eapli.aicontrol.app.backoffice.console.presentation.fleet.AddFleetAircraftUI;
import eapli.aicontrol.app.backoffice.console.presentation.fleet.DecommissionFleetUI;
import eapli.aicontrol.app.backoffice.console.presentation.fleet.ListFleetUI;
import eapli.aicontrol.app.backoffice.console.presentation.weatherdata.RegisterWeatherDataUI;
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
    private static final int AIRCRAFT_MODELS_MENU_OPTION = 3;
    private static final int AIRPORTS_MENU_OPTION = 4;
    private static final int AIR_TRANSPORT_COMPANIES_MENU_OPTION = 5;
    private static final int WEATHER_DATA_MENU_OPTION = 6;
    private static final int FLEET_MENU_OPTION = 7;
    private static final int AIR_CONTROL_AREAS_MENU_OPTION = 7;
    private static final int COLLABORATORS_MENU_OPTION = 8;

    @Override
    protected boolean doShow() {
        final Menu menu = new Menu();
        final Menu usersMenu = new Menu("Users >");
        usersMenu.addItem(1, "List users", new ListUsersUI()::show);
        usersMenu.addItem(2, "Register user", new RegisterUserUI()::show);
        usersMenu.addItem(0, "Return", Actions.SUCCESS);
        menu.addSubMenu(USERS_MENU_OPTION, usersMenu);

        final Menu engineModelsMenu = new Menu("Engine Models >");
        engineModelsMenu.addItem(1, "Register engine model", new RegisterEngineModelUI()::show);
        engineModelsMenu.addItem(0, "Return", Actions.SUCCESS);
        menu.addSubMenu(ENGINE_MODELS_MENU_OPTION, engineModelsMenu);

        final Menu aircraftModelsMenu = new Menu("Aircraft Models >");
        aircraftModelsMenu.addItem(1, "Register aircraft model", new RegisterAircraftModelUI()::show);
        aircraftModelsMenu.addItem(0, "Return", Actions.SUCCESS);
        menu.addSubMenu(AIRCRAFT_MODELS_MENU_OPTION, aircraftModelsMenu);

        final Menu airportsMenu = new Menu("Airports >");
        airportsMenu.addItem(1, "Register airport", new RegisterAirportUI()::show);
        airportsMenu.addItem(0, "Return", Actions.SUCCESS);
        menu.addSubMenu(AIRPORTS_MENU_OPTION, airportsMenu);

        final Menu companiesMenu = new Menu("Air Transport Companies >");
        companiesMenu.addItem(1, "Register air transport company", new RegisterAirTransportCompanyUI()::show);
        companiesMenu.addItem(0, "Return", Actions.SUCCESS);
        menu.addSubMenu(AIR_TRANSPORT_COMPANIES_MENU_OPTION, companiesMenu);

        final Menu weatherMenu = new Menu("Weather Data >");
        weatherMenu.addItem(1, "Register weather data (US041)", new RegisterWeatherDataUI()::show);
        weatherMenu.addItem(0, "Return", Actions.SUCCESS);
        menu.addSubMenu(WEATHER_DATA_MENU_OPTION, weatherMenu);

        final Menu fleetMenu = new Menu("Fleet >");
        fleetMenu.addItem(1, "Add aircraft to fleet (US070)", new AddFleetAircraftUI()::show);
        fleetMenu.addItem(2, "List company fleet (US072 family)", new ListFleetUI()::show);
        fleetMenu.addItem(3, "Decommission aircraft", new DecommissionFleetUI()::show);
        fleetMenu.addItem(0, "Return", Actions.SUCCESS);
        menu.addSubMenu(FLEET_MENU_OPTION, fleetMenu);

        final Menu areaMenu = new Menu("Air Control Areas >");
        areaMenu.addItem(1, "Register air control area", new RegisterAirControlAreaUI()::show);
        areaMenu.addItem(0, "Return", Actions.SUCCESS);
        menu.addSubMenu(AIR_CONTROL_AREAS_MENU_OPTION, areaMenu);

        final Menu collaboratorsMenu = new Menu("Customer Collaborators >");
        collaboratorsMenu.addItem(1, "List customer collaborators", new ListCustomerCollaboratorsUI()::show);
        collaboratorsMenu.addItem(0, "Return", Actions.SUCCESS);
        menu.addSubMenu(COLLABORATORS_MENU_OPTION, collaboratorsMenu);

        menu.addItem(EXIT_OPTION, "Exit", new ExitWithMessageAction("Bye"));

        final MenuRenderer renderer = new VerticalMenuRenderer(menu, MenuItemRenderer.DEFAULT);
        return renderer.render();
    }

    @Override
    public String headline() {
        return "AIControl Backoffice";
    }
}
