package eapli.aicontrol.app.backoffice.console.infrastructure.remotetcp;

import eapli.aicontrol.flightplanmanagement.application.AddWeatherDataToFlightPlanController;
import eapli.aicontrol.flightplanmanagement.application.ImportFlightPlanController;
import eapli.aicontrol.flightplanmanagement.application.ListRegisteredFlightPlansController;
import eapli.aicontrol.flightplanmanagement.application.RegisterFlightPlanController;
import eapli.aicontrol.flightplanmanagement.domain.FlightPlan;
import eapli.aicontrol.flightplanmanagement.domain.ImportedFlightPlan;
import eapli.aicontrol.flightplanvalidation.application.ValidateFlightPlanController;
import eapli.aicontrol.flightplanvalidation.domain.FlightPlanValidationReport;
import eapli.aicontrol.flightroutemanagement.application.DeactivateFlightRouteController;
import eapli.aicontrol.flightroutemanagement.domain.FlightRoute;
import eapli.aicontrol.pilotmanagement.application.ListPilotRosterController;
import eapli.aicontrol.pilotmanagement.application.PilotRepositoryProvider;
import eapli.aicontrol.pilotmanagement.domain.Pilot;
import eapli.aicontrol.usermanagement.repositories.DomainUserRepositoryProvider;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.aicontrol.weatherdatamanagement.application.BulkImportWeatherDataController;
import eapli.aicontrol.weatherdatamanagement.application.BulkWeatherImportResult;
import eapli.aicontrol.weatherdatamanagement.application.ConsultWeatherDataController;
import eapli.aicontrol.weatherdatamanagement.application.RegisterWeatherDataController;
import eapli.aicontrol.weatherdatamanagement.domain.WeatherData;
import pt.isep.sem4pi.coreflightdsl.FlightPlanImportResult;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Server-side adapter for unified remote TCP (US044 weather, US078 ATCC, US086 pilot).
 */
public class RemoteTcpUseCases implements RemoteTcpGateway {

    private final RegisterWeatherDataController registerWeather = new RegisterWeatherDataController();
    private final ConsultWeatherDataController consultWeather = new ConsultWeatherDataController();
    private final BulkImportWeatherDataController bulkImportWeather = new BulkImportWeatherDataController();
    private final AddWeatherDataToFlightPlanController addWeatherToFlightPlan = new AddWeatherDataToFlightPlanController();
    private final ImportFlightPlanController importFlightPlanController = new ImportFlightPlanController();
    private final ValidateFlightPlanController validateFlightPlanController = new ValidateFlightPlanController();
    private final RegisterFlightPlanController registerFlightPlanController = new RegisterFlightPlanController();
    private final ListRegisteredFlightPlansController listFlightPlansController = new ListRegisteredFlightPlansController();
    private final DeactivateFlightRouteController deactivateRouteController = new DeactivateFlightRouteController();
    private final ListPilotRosterController listPilotRosterController = new ListPilotRosterController(
            AuthzRegistry.authorizationService(),
            PilotRepositoryProvider.get(),
            DomainUserRepositoryProvider.get());

    @Override
    public WeatherData registerWeather(final String areaCode, final LocalDateTime observationAt,
                                       final double windDirection, final double windSpeed) {
        return registerWeather.registerWeatherData(areaCode, observationAt, windDirection, windSpeed);
    }

    @Override
    public Iterable<WeatherData> consultWeather(final String areaCode, final LocalDate day) {
        return consultWeather.consultWeatherData(areaCode, day);
    }

    @Override
    public BulkWeatherImportResult bulkImportWeather(final String dataSourceId, final Path csvFile) {
        return bulkImportWeather.importBulkWeatherData(dataSourceId, csvFile);
    }

    @Override
    public FlightRoute deactivateRoute(final String routeName, final LocalDate effectiveFrom) {
        return deactivateRouteController.deactivateRoute(routeName, effectiveFrom);
    }

    @Override
    public FlightPlan addWeatherToFlightPlan(final String flightDesignator, final long weatherDataId) {
        return addWeatherToFlightPlan.addWeatherByReference(flightDesignator, weatherDataId);
    }

    @Override
    public List<Pilot> listPilotRoster() {
        return listPilotRosterController.listRoster();
    }

    @Override
    public FlightPlanImportResult importFlightPlan(final Path path) throws IOException {
        return importFlightPlanController.importFromPath(path);
    }

    @Override
    public FlightPlanValidationReport validateFlightPlan(final String flightDesignator) {
        return validateFlightPlanController.validateFlightPlan(flightDesignator);
    }

    @Override
    public FlightPlan registerFlightPlan(
            final String routeName,
            final String flightDesignator,
            final String aircraftRegistration,
            final LocalDateTime departureDateTime,
            final double fuelLoad,
            final String assignedPilotEmail) {
        return registerFlightPlanController.registerFlightPlan(
                routeName, flightDesignator, aircraftRegistration, departureDateTime, fuelLoad, assignedPilotEmail);
    }

    @Override
    public List<FlightPlan> listRegisteredFlightPlans() {
        return listFlightPlansController.listRegistered();
    }

    @Override
    public List<ImportedFlightPlan> listImportedFlightPlans() {
        return listFlightPlansController.listImported();
    }
}
