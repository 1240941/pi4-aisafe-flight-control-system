package eapli.aicontrol.weatherdatamanagement.imports;

import eapli.aicontrol.weatherdatamanagement.application.ImportIssue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class CsvWeatherImportParser implements WeatherImportParser {

    private static final String EXPECTED_HEADER = "area_code,observation_at,wind_direction_deg,wind_speed_mps";

    @Override
    public WeatherParseOutcome parse(final Path filePath) {
        Objects.requireNonNull(filePath, "filePath must not be null");
        if (!Files.isRegularFile(filePath)) {
            return WeatherParseOutcome.failure(List.of(new ImportIssue(1, 1, "file not found")));
        }

        final List<ParsedWeatherRow> rows = new ArrayList<>();
        final List<ImportIssue> issues = new ArrayList<>();
        final List<String> lines;
        try {
            lines = Files.readAllLines(filePath);
        } catch (final IOException ex) {
            return WeatherParseOutcome.failure(List.of(new ImportIssue(1, 1, "unable to read file")));
        }

        if (lines.isEmpty()) {
            return WeatherParseOutcome.failure(List.of(new ImportIssue(1, 1, "empty csv")));
        }
        final String header = lines.getFirst().replace("\uFEFF", "").trim();
        if (!EXPECTED_HEADER.equals(header)) {
            return WeatherParseOutcome.failure(List.of(new ImportIssue(1, 1, "invalid csv header")));
        }

        for (int i = 1; i < lines.size(); i++) {
            final String line = lines.get(i).trim();
            if (line.isEmpty()) {
                continue;
            }
            final int csvRow = i + 1;
            final String[] tokens = line.split(",", -1);
            if (tokens.length != 4) {
                issues.add(new ImportIssue(csvRow, 1, "expected 4 columns"));
                continue;
            }

            final String areaCode = tokens[0].trim();
            final String observationAt = tokens[1].trim();
            final String windDirection = tokens[2].trim();
            final String windSpeed = tokens[3].trim();

            if (areaCode.isEmpty()) {
                issues.add(new ImportIssue(csvRow, 1, "area_code is mandatory"));
                continue;
            }

            final LocalDateTime date;
            try {
                date = LocalDateTime.parse(observationAt);
            } catch (final Exception ex) {
                issues.add(new ImportIssue(csvRow, 2, "invalid observation_at"));
                continue;
            }

            final double windDirectionValue;
            try {
                windDirectionValue = Double.parseDouble(windDirection);
            } catch (final NumberFormatException ex) {
                issues.add(new ImportIssue(csvRow, 3, "invalid wind_direction_deg"));
                continue;
            }

            final double windSpeedValue;
            try {
                windSpeedValue = Double.parseDouble(windSpeed);
            } catch (final NumberFormatException ex) {
                issues.add(new ImportIssue(csvRow, 4, "invalid wind_speed_mps"));
                continue;
            }

            rows.add(new ParsedWeatherRow(areaCode, date, windDirectionValue, windSpeedValue));
        }

        if (!issues.isEmpty()) {
            return WeatherParseOutcome.failure(issues);
        }
        return WeatherParseOutcome.success(rows);
    }
}
