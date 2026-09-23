package eapli.aicontrol.weatherdatamanagement.application;

import eapli.aicontrol.aircontrolareamanagement.repositories.AirControlAreaRepository;
import eapli.aicontrol.weatherdatamanagement.domain.WeatherData;
import eapli.aicontrol.weatherdatamanagement.imports.ParsedWeatherRow;
import eapli.aicontrol.weatherdatamanagement.imports.WeatherImportParser;
import eapli.aicontrol.weatherdatamanagement.imports.WeatherParseOutcome;
import eapli.aicontrol.weatherdatamanagement.repositories.WeatherDataRepository;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class BulkImportWeatherDataService {
    private final WeatherDataRepository weatherRepository;
    private final AirControlAreaRepository areaRepository;
    private final WeatherImportParser parser;

    public BulkImportWeatherDataService(final WeatherDataRepository weatherRepository,
                                        final AirControlAreaRepository areaRepository,
                                        final WeatherImportParser parser) {
        this.weatherRepository = Objects.requireNonNull(weatherRepository, "weatherRepository must not be null");
        this.areaRepository = Objects.requireNonNull(areaRepository, "areaRepository must not be null");
        this.parser = Objects.requireNonNull(parser, "parser must not be null");
    }

    public BulkWeatherImportResult importBulk(final String dataSourceId, final Path filePath,
                                              final String weatherPersonEmail) {
        if (dataSourceId == null || dataSourceId.trim().isEmpty()) {
            throw new IllegalArgumentException("dataSourceId must not be blank");
        }
        if (weatherPersonEmail == null || weatherPersonEmail.trim().isEmpty()) {
            throw new IllegalArgumentException("weatherPersonEmail must not be blank");
        }

        final WeatherParseOutcome parseOutcome = parser.parse(filePath);
        if (parseOutcome.hasIssues()) {
            return BulkWeatherImportResult.failure(parseOutcome.issues());
        }

        final List<ImportIssue> issues = new ArrayList<>();
        final List<WeatherData> toPersist = new ArrayList<>();

        for (int i = 0; i < parseOutcome.rows().size(); i++) {
            final ParsedWeatherRow row = parseOutcome.rows().get(i);
            final int rowNumber = i + 2;
            if (areaRepository.findByAreaCode(row.areaCode()).isEmpty()) {
                issues.add(new ImportIssue(rowNumber, 1, "air control area not found"));
                continue;
            }
            try {
                toPersist.add(new WeatherData(
                        row.observationDate(),
                        row.windDirection(),
                        row.windSpeed(),
                        row.areaCode(),
                        weatherPersonEmail,
                        dataSourceId
                ));
            } catch (final IllegalArgumentException ex) {
                issues.add(new ImportIssue(rowNumber, 1, ex.getMessage()));
            }
        }

        if (!issues.isEmpty()) {
            return BulkWeatherImportResult.failure(issues);
        }

        for (final WeatherData weatherData : toPersist) {
            weatherRepository.save(weatherData);
        }
        return BulkWeatherImportResult.success(toPersist.size());
    }
}
