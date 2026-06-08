package eapli.aicontrol.app.backoffice.console.infrastructure.weathertcp;

import eapli.aicontrol.weatherdatamanagement.application.BulkImportWeatherDataController;
import eapli.aicontrol.weatherdatamanagement.application.BulkWeatherImportResult;
import eapli.aicontrol.weatherdatamanagement.application.ConsultWeatherDataController;
import eapli.aicontrol.weatherdatamanagement.application.RegisterWeatherDataController;
import eapli.aicontrol.weatherdatamanagement.domain.WeatherData;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Server-side adapter: TCP handler delegates to existing weather application controllers (US041/042/043).
 */
public class WeatherTcpUseCases implements WeatherTcpGateway {

    private final RegisterWeatherDataController registerController = new RegisterWeatherDataController();
    private final ConsultWeatherDataController consultController = new ConsultWeatherDataController();
    private final BulkImportWeatherDataController bulkImportController = new BulkImportWeatherDataController();

    public WeatherData register(final String areaCode, final LocalDateTime observationAt,
                                final double windDirection, final double windSpeed) {
        return registerController.registerWeatherData(areaCode, observationAt, windDirection, windSpeed);
    }

    public Iterable<WeatherData> consult(final String areaCode, final LocalDate day) {
        return consultController.consultWeatherData(areaCode, day);
    }

    public BulkWeatherImportResult bulkImport(final String dataSourceId, final Path csvFile) {
        return bulkImportController.importBulkWeatherData(dataSourceId, csvFile);
    }
}
