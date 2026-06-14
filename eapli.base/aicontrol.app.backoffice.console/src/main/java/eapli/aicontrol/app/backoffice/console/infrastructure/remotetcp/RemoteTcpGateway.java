package eapli.aicontrol.app.backoffice.console.infrastructure.remotetcp;

import eapli.aicontrol.flightplanmanagement.domain.FlightPlan;
import eapli.aicontrol.flightplanmanagement.domain.ImportedFlightPlan;
import eapli.aicontrol.flightplanvalidation.domain.FlightPlanValidationReport;
import eapli.aicontrol.fleetmanagement.domain.FleetAircraft;
import eapli.aicontrol.flightroutemanagement.domain.FlightRoute;
import eapli.aicontrol.pilotmanagement.domain.Pilot;
import eapli.aicontrol.weatherdatamanagement.application.BulkWeatherImportResult;
import eapli.aicontrol.weatherdatamanagement.domain.WeatherData;
import pt.isep.sem4pi.coreflightdsl.FlightPlanImportResult;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface RemoteTcpGateway {

    WeatherData registerWeather(String areaCode, LocalDateTime observationAt, double windDirection, double windSpeed);

    Iterable<WeatherData> consultWeather(String areaCode, LocalDate day);

    BulkWeatherImportResult bulkImportWeather(String dataSourceId, Path csvFile);

    FlightRoute deactivateRoute(String routeName, LocalDate effectiveFrom);

    FleetAircraft addAircraft(
            String registration,
            String modelName,
            String manufacturerName,
            LocalDate manufactureDate,
            String operationalStatus,
            String countryIsoCode,
            String engineModelName,
            String engineManufacturerName,
            int economySeats,
            int businessSeats,
            int firstSeats);

    void decommissionAircraft(String registration);

    List<FleetAircraft> listFleet();

    List<FleetAircraft> listFleetByModel(String modelName);

    List<FleetAircraft> listFleetByMaker(String manufacturerName);

    List<FleetAircraft> listFleetByCapacity(int capacity);

    List<FleetAircraft> listFleetByAgeYears(int ageYears);

    FlightRoute createRoute(
            String routeName,
            String departureIata,
            String departureIcao,
            String arrivalIata,
            String arrivalIcao);

    Pilot addPilot(
            String email,
            String name,
            String phone,
            LocalDate securityClearanceExpiry,
            LocalDate skillsAssessmentDate,
            String position,
            String certifiedModelsCsv);

    Pilot deactivatePilot(String pilotEmail);

    FlightPlan addWeatherToFlightPlan(String flightDesignator, long weatherDataId);

    List<Pilot> listPilotRoster();

    FlightPlanImportResult importFlightPlan(Path path) throws IOException;

    FlightPlanValidationReport validateFlightPlan(String flightDesignator);

    FlightPlan registerFlightPlan(
            String routeName,
            String flightDesignator,
            String aircraftRegistration,
            LocalDateTime departureDateTime,
            double fuelLoad,
            String assignedPilotEmail);

    List<FlightPlan> listRegisteredFlightPlans();

    List<ImportedFlightPlan> listImportedFlightPlans();
}
