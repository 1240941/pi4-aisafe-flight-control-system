package eapli.aicontrol.app.backoffice.console.presentation;

import eapli.aicontrol.app.backoffice.console.presentation.aircontrolarea.RegisterAirControlAreaUI;
import eapli.aicontrol.app.backoffice.console.presentation.authz.DisableEnableUserUI;
import eapli.aicontrol.app.backoffice.console.presentation.authz.ListUsersUI;
import eapli.aicontrol.app.backoffice.console.presentation.authz.LogoutAction;
import eapli.aicontrol.app.backoffice.console.presentation.costumerscollaborator.ListCustomerCollaboratorsUI;
import eapli.aicontrol.app.backoffice.console.presentation.reporting.GenerateMonthlyStatisticsReportUI;
import eapli.aicontrol.app.backoffice.console.presentation.pilot.AddPilotUI;
import eapli.aicontrol.app.backoffice.console.presentation.pilot.DeactivatePilotUI;
import eapli.aicontrol.app.backoffice.console.presentation.pilot.ListPilotRosterUI;
import eapli.aicontrol.app.backoffice.console.presentation.reporting.GenerateSimulationReportUI;
import eapli.aicontrol.app.backoffice.console.presentation.usermanagement.RegisterUserUI;
import eapli.aicontrol.app.backoffice.console.presentation.airtransportcompany.RegisterAirTransportCompanyUI;
import eapli.aicontrol.app.backoffice.console.presentation.airport.RegisterAirportUI;
import eapli.aicontrol.app.backoffice.console.presentation.aircraftmodelmanagement.AddCertifiedEngineUI;
import eapli.aicontrol.app.backoffice.console.presentation.aircraftmodelmanagement.RegisterAircraftModelUI;
import eapli.aicontrol.app.backoffice.console.presentation.enginemodel.RegisterEngineModelUI;
import eapli.aicontrol.app.backoffice.console.presentation.flightplan.AddWeatherDataToFlightPlanUI;
import eapli.aicontrol.app.backoffice.console.presentation.flightplan.RegisterFlightPlanUI;
import eapli.aicontrol.app.backoffice.console.presentation.flightplan.ValidateFlightPlanUI;
import eapli.aicontrol.app.backoffice.console.presentation.flightplan.ImportFlightPlanUI;
import eapli.aicontrol.app.backoffice.console.presentation.flightplan.ListRegisteredFlightPlansUI;
import eapli.aicontrol.app.backoffice.console.presentation.flightroutemanagement.CreateFlightRouteUI;
import eapli.aicontrol.app.backoffice.console.presentation.flightroutemanagement.DeactivateFlightRouteUI;
import eapli.aicontrol.app.backoffice.console.presentation.fleet.AddFleetAircraftUI;
import eapli.aicontrol.app.backoffice.console.presentation.fleet.DecommissionFleetUI;
import eapli.aicontrol.app.backoffice.console.presentation.fleet.ListFleetUI;
import eapli.aicontrol.app.backoffice.console.presentation.weatherdata.ConsultWeatherDataUI;
import eapli.aicontrol.app.backoffice.console.presentation.weatherdata.RegisterWeatherDataUI;
import eapli.aicontrol.app.backoffice.console.presentation.weatherdata.BulkImportWeatherDataUI;
import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.framework.actions.Actions;
import eapli.framework.actions.menu.Menu;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.domain.model.Role;
import eapli.framework.presentation.console.AbstractUI;
import eapli.framework.presentation.console.ExitWithMessageAction;
import eapli.framework.presentation.console.menu.MenuItemRenderer;
import eapli.framework.presentation.console.menu.MenuRenderer;
import eapli.framework.presentation.console.menu.VerticalMenuRenderer;

public class MainMenu extends AbstractUI {

    private static final int EXIT_OPTION = 0;

    private final AuthorizationService authz = AuthzRegistry.authorizationService();

    @Override
    protected boolean doShow() {
        final Menu menu = new Menu();
        int option = 1;

        if (sessionHasRole(AiControlRoles.ADMIN)) {
            menu.addSubMenu(option++, buildUsersMenu());
        }
        if (sessionHasBackofficeCatalogAccess()) {
            menu.addSubMenu(option++, buildEngineModelsMenu());
            menu.addSubMenu(option++, buildAircraftModelsMenu());
            menu.addSubMenu(option++, buildAirportsMenu());
            menu.addSubMenu(option++, buildCompaniesMenu());
            menu.addSubMenu(option++, buildAirControlAreasMenu());
            menu.addSubMenu(option++, buildCollaboratorsMenu());
        }
        if (sessionHasRole(AiControlRoles.WEATHER_PERSON)) {
            menu.addSubMenu(option++, buildWeatherMenu());
        }
        if (sessionHasRole(AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR)) {
            menu.addSubMenu(option++, buildFleetMenu());
            menu.addSubMenu(option++, buildPilotMenu());
            menu.addSubMenu(option++, buildFlightRoutesMenu());
        }
        if (sessionHasRole(AiControlRoles.PILOT)) {
            menu.addSubMenu(option++, buildFlightPlansMenu());
        }
        if (sessionHasRole(AiControlRoles.FLIGHT_CONTROL_OPERATOR)) {
            menu.addSubMenu(option++, buildReportsMenu());
            menu.addItem(option++, "Consult weather data", new ConsultWeatherDataUI()::show);
            menu.addItem(option++, "Generate simulation report", new GenerateSimulationReportUI()::show);
        }

        menu.addItem(option++, "Logout", new LogoutAction());
        menu.addItem(EXIT_OPTION, "Exit", new ExitWithMessageAction("Bye"));

        final MenuRenderer renderer = new VerticalMenuRenderer(menu, MenuItemRenderer.DEFAULT);
        return renderer.render();
    }

    private boolean sessionHasBackofficeCatalogAccess() {
        return sessionHasRole(AiControlRoles.BACKOFFICE_OPERATOR)
                || sessionHasRole(AiControlRoles.ADMIN);
    }

    private boolean sessionHasRole(final Role role) {
        return authz.isAuthenticatedUserAuthorizedTo(role);
    }

    private static Menu buildUsersMenu() {
        final Menu usersMenu = new Menu("Users >");
        usersMenu.addItem(1, "List users", new ListUsersUI()::show);
        usersMenu.addItem(2, "Register user", new RegisterUserUI()::show);
        usersMenu.addItem(3, "Disable / Enable user", new DisableEnableUserUI()::show);
        usersMenu.addItem(0, "Return", Actions.SUCCESS);
        return usersMenu;
    }

    private static Menu buildEngineModelsMenu() {
        final Menu menu = new Menu("Engine Models >");
        menu.addItem(1, "Register engine model", new RegisterEngineModelUI()::show);
        menu.addItem(0, "Return", Actions.SUCCESS);
        return menu;
    }

    private static Menu buildAircraftModelsMenu() {
        final Menu menu = new Menu("Aircraft Models >");
        menu.addItem(1, "Register aircraft model", new RegisterAircraftModelUI()::show);
        menu.addItem(2, "Add certified engine to aircraft model", new AddCertifiedEngineUI()::show);
        menu.addItem(0, "Return", Actions.SUCCESS);
        return menu;
    }

    private static Menu buildAirportsMenu() {
        final Menu menu = new Menu("Airports >");
        menu.addItem(1, "Register airport", new RegisterAirportUI()::show);
        menu.addItem(0, "Return", Actions.SUCCESS);
        return menu;
    }

    private static Menu buildCompaniesMenu() {
        final Menu menu = new Menu("Air Transport Companies >");
        menu.addItem(1, "Register air transport company", new RegisterAirTransportCompanyUI()::show);
        menu.addItem(0, "Return", Actions.SUCCESS);
        return menu;
    }

    private static Menu buildAirControlAreasMenu() {
        final Menu menu = new Menu("Air Control Areas >");
        menu.addItem(1, "Register air control area", new RegisterAirControlAreaUI()::show);
        menu.addItem(0, "Return", Actions.SUCCESS);
        return menu;
    }

    private static Menu buildWeatherMenu() {
        final Menu menu = new Menu("Weather Data >");
        menu.addItem(1, "Register weather data", new RegisterWeatherDataUI()::show);
        menu.addItem(2, "Import bulk weather data", new BulkImportWeatherDataUI()::show);
        menu.addItem(0, "Return", Actions.SUCCESS);
        return menu;
    }

    private static Menu buildFleetMenu() {
        final Menu menu = new Menu("Fleet >");
        menu.addItem(1, "Add aircraft to fleet", new AddFleetAircraftUI()::show);
        menu.addItem(2, "List company fleet", new ListFleetUI()::show);
        menu.addItem(3, "Decommission aircraft", new DecommissionFleetUI()::show);
        menu.addItem(0, "Return", Actions.SUCCESS);
        return menu;
    }

    private static Menu buildPilotMenu() {
        final Menu menu = new Menu("Pilots >");
        menu.addItem(1, "Add pilot", new AddPilotUI()::show);
        menu.addItem(2, "List pilot roster", new ListPilotRosterUI()::show);
        menu.addItem(3, "Deactivate pilot", new DeactivatePilotUI()::show);
        menu.addItem(0, "Return", Actions.SUCCESS);
        return menu;
    }

    private static Menu buildFlightRoutesMenu() {
        final Menu menu = new Menu("Flight Routes >");
        menu.addItem(1, "Create flight route", new CreateFlightRouteUI()::show);
        menu.addItem(2, "Deactivate flight route", new DeactivateFlightRouteUI()::show);
        menu.addItem(0, "Return", Actions.SUCCESS);
        return menu;
    }

    private static Menu buildCollaboratorsMenu() {
        final Menu menu = new Menu("Customer Collaborators >");
        menu.addItem(1, "List customer collaborators", new ListCustomerCollaboratorsUI()::show);
        menu.addItem(0, "Return", Actions.SUCCESS);
        return menu;
    }

    private static Menu buildFlightPlansMenu() {
        final Menu menu = new Menu("Flight Plans >");
        menu.addItem(1, "Import flight plan from file", new ImportFlightPlanUI()::show);
        menu.addItem(2, "Register flight plan", new RegisterFlightPlanUI()::show);
        menu.addItem(3, "List flight plans", new ListRegisteredFlightPlansUI()::show);
        menu.addItem(4, "Validate flight plan", new ValidateFlightPlanUI()::show);
        menu.addItem(5, "Add weather to my flight plan", new AddWeatherDataToFlightPlanUI()::show);
        menu.addItem(6, "Consult weather data", new ConsultWeatherDataUI()::show);
        menu.addItem(0, "Return", Actions.SUCCESS);
        return menu;
    }

    private static Menu buildReportsMenu() {
        final Menu menu = new Menu("Reports >");
        menu.addItem(1, "Monthly statistics report", new GenerateMonthlyStatisticsReportUI()::show);
        menu.addItem(0, "Return", Actions.SUCCESS);
        return menu;
    }

    @Override
    public String headline() {
        return authz.session()
                .map(s -> "AIControl Backoffice [ " + s.authenticatedUser().identity() + " ]")
                .orElse("AIControl Backoffice");
    }
}
