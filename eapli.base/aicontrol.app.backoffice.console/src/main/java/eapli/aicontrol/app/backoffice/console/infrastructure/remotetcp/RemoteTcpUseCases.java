package eapli.aicontrol.app.backoffice.console.infrastructure.remotetcp;

import eapli.aicontrol.flightplanmanagement.application.AddWeatherDataToFlightPlanController;
import eapli.aicontrol.flightplanmanagement.application.ImportFlightPlanController;
import eapli.aicontrol.flightplanmanagement.application.ListRegisteredFlightPlansController;
import eapli.aicontrol.flightplanmanagement.application.RegisterFlightPlanController;
import eapli.aicontrol.flightplanmanagement.domain.FlightPlan;
import eapli.aicontrol.flightplanmanagement.domain.ImportedFlightPlan;
import eapli.aicontrol.flightplanvalidation.application.ValidateFlightPlanController;
import eapli.aicontrol.flightplanvalidation.domain.FlightPlanValidationReport;
import eapli.aicontrol.fleetmanagement.application.AddAircraftToFleetController;
import eapli.aicontrol.fleetmanagement.application.DecommissionFleetAircraftController;
import eapli.aicontrol.fleetmanagement.application.ListFleetController;
import eapli.aicontrol.fleetmanagement.domain.FleetAircraft;
import eapli.aicontrol.fleetmanagement.domain.OperationalStatus;
import eapli.aicontrol.flightroutemanagement.application.CreateFlightRouteController;
import eapli.aicontrol.flightroutemanagement.application.DeactivateFlightRouteController;
import eapli.aicontrol.flightroutemanagement.domain.FlightRoute;
import eapli.aicontrol.pilotmanagement.application.AddPilotController;
import eapli.aicontrol.pilotmanagement.application.DeactivatePilotController;
import eapli.aicontrol.pilotmanagement.application.ListPilotRosterController;
import eapli.aicontrol.pilotmanagement.application.PilotRepositoryProvider;
import eapli.aicontrol.pilotmanagement.domain.CertifiedAircraftModelNames;
import eapli.aicontrol.pilotmanagement.domain.Pilot;
import eapli.aicontrol.usermanagement.domain.PhoneNumber;
import eapli.aicontrol.usermanagement.domain.SecurityClearance;
import eapli.aicontrol.usermanagement.domain.SkillsAssessment;
import eapli.aicontrol.usermanagement.domain.UserEmail;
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
import java.util.ArrayList;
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
    private final CreateFlightRouteController createRouteController = new CreateFlightRouteController();
    private final AddAircraftToFleetController addAircraftController = new AddAircraftToFleetController();
    private final DecommissionFleetAircraftController decommissionAircraftController =
            new DecommissionFleetAircraftController();
    private final ListFleetController listFleetController = new ListFleetController();
    private final AddPilotController addPilotController = new AddPilotController();
    private final DeactivatePilotController deactivatePilotController = new DeactivatePilotController();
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
    public FleetAircraft addAircraft(
            final String registration,
            final String modelName,
            final String manufacturerName,
            final LocalDate manufactureDate,
            final String operationalStatus,
            final String countryIsoCode,
            final String engineModelName,
            final String engineManufacturerName,
            final int economySeats,
            final int businessSeats,
            final int firstSeats) {
        return addAircraftController.addAircraft(
                registration,
                modelName,
                manufacturerName,
                manufactureDate,
                OperationalStatus.valueOf(operationalStatus.trim().toUpperCase()),
                countryIsoCode,
                engineModelName,
                engineManufacturerName,
                economySeats,
                businessSeats,
                firstSeats);
    }

    @Override
    public void decommissionAircraft(final String registration) {
        decommissionAircraftController.decommissionAircraft(registration);
    }

    @Override
    public List<FleetAircraft> listFleet() {
        return listFleetController.listFleet();
    }

    @Override
    public List<FleetAircraft> listFleetByModel(final String modelName) {
        return listFleetController.listFleetByModel(modelName);
    }

    @Override
    public List<FleetAircraft> listFleetByMaker(final String manufacturerName) {
        return listFleetController.listFleetByMaker(manufacturerName);
    }

    @Override
    public List<FleetAircraft> listFleetByCapacity(final int capacity) {
        return listFleetController.listFleetByCapacity(capacity);
    }

    @Override
    public List<FleetAircraft> listFleetByAgeYears(final int ageYears) {
        return listFleetController.listFleetByAgeYears(ageYears);
    }

    @Override
    public FlightRoute createRoute(
            final String routeName,
            final String departureIata,
            final String departureIcao,
            final String arrivalIata,
            final String arrivalIcao) {
        return createRouteController.createFlightRoute(
                routeName, departureIata, departureIcao, arrivalIata, arrivalIcao);
    }

    @Override
    public Pilot addPilot(
            final String email,
            final String name,
            final String phone,
            final LocalDate securityClearanceExpiry,
            final LocalDate skillsAssessmentDate,
            final String position,
            final String certifiedModelsCsv) {
        final List<String> models = new ArrayList<>();
        for (final String part : certifiedModelsCsv.split(",")) {
            final String trimmed = part.trim();
            if (!trimmed.isEmpty()) {
                models.add(trimmed);
            }
        }
        return addPilotController.addPilot(
                new UserEmail(email),
                name,
                new PhoneNumber(phone),
                new SecurityClearance(securityClearanceExpiry),
                new SkillsAssessment(skillsAssessmentDate),
                position,
                new CertifiedAircraftModelNames(models));
    }

    @Override
    public Pilot deactivatePilot(final String pilotEmail) {
        return deactivatePilotController.deactivatePilot(pilotEmail);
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
