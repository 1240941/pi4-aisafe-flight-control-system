package eapli.aicontrol.app.backoffice.console.infrastructure.remotetcp;

import eapli.aicontrol.flightplanmanagement.domain.FlightPlan;
import eapli.aicontrol.flightroutemanagement.domain.FlightRoute;
import eapli.aicontrol.pilotmanagement.domain.Pilot;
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
 * Server-side adapter for unified remote TCP. US044 weather use cases only; US078/US086 TODO.
 */
public class RemoteTcpUseCases implements RemoteTcpGateway {

    private final RegisterWeatherDataController registerWeather = new RegisterWeatherDataController();
    private final ConsultWeatherDataController consultWeather = new ConsultWeatherDataController();
    private final BulkImportWeatherDataController bulkImportWeather = new BulkImportWeatherDataController();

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
        throw new UnsupportedOperationException("TODO US078");
    }

    @Override
    public FlightPlan addWeatherToFlightPlan(final String flightDesignator, final long weatherDataId) {
        throw new UnsupportedOperationException("TODO US086");
    }

    @Override
    public List<Pilot> listPilotRoster() {
        throw new UnsupportedOperationException("TODO US078");
    }

    @Override
    public FlightPlanImportResult importFlightPlan(final Path path) throws IOException {
        throw new UnsupportedOperationException("TODO US086");
    }
}
