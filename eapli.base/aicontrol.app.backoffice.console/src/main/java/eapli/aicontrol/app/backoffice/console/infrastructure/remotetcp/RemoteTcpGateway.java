package eapli.aicontrol.app.backoffice.console.infrastructure.remotetcp;

import eapli.aicontrol.flightplanmanagement.domain.FlightPlan;
import eapli.aicontrol.flightplanmanagement.domain.ImportedFlightPlan;
import eapli.aicontrol.flightplanvalidation.domain.FlightPlanValidationReport;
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
