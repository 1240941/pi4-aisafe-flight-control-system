package eapli.aicontrol.app.backoffice.console.infrastructure.weathertcp;

import eapli.aicontrol.weatherdatamanagement.application.BulkWeatherImportResult;
import eapli.aicontrol.weatherdatamanagement.domain.WeatherData;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;

public interface WeatherTcpGateway {

    WeatherData register(String areaCode, LocalDateTime observationAt, double windDirection, double windSpeed);

    Iterable<WeatherData> consult(String areaCode, LocalDate day);

    BulkWeatherImportResult bulkImport(String dataSourceId, Path csvFile);
}
