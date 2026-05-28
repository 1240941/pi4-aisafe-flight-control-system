package eapli.aicontrol.weatherdatamanagement.imports;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CsvWeatherImportParserTest {

    private final CsvWeatherImportParser parser = new CsvWeatherImportParser();

    @Test
    void parsesHappyWeatherCsv() {
        final Path fixture = resolveFixture("happy-weather.csv");

        final WeatherParseOutcome outcome = parser.parse(fixture);

        assertFalse(outcome.hasIssues());
        assertEquals(6, outcome.rows().size());
        assertEquals("121", outcome.rows().getFirst().areaCode());
    }

    @Test
    void parsesCrazyWeatherCsv() {
        final Path fixture = resolveFixture("crazy-weather.csv");

        final WeatherParseOutcome outcome = parser.parse(fixture);

        assertFalse(outcome.hasIssues());
        assertEquals(4, outcome.rows().size());
    }

    @Test
    void rejectsMalformedCsvRows() {
        final Path fixture = resolveFixture("invalid-import-sample.csv");

        final WeatherParseOutcome outcome = parser.parse(fixture);

        assertTrue(outcome.hasIssues());
        assertEquals(1, outcome.issues().size());
        assertTrue(outcome.issues().getFirst().message().contains("invalid observation_at"));
    }

    @Test
    void returnsIssueWhenFileDoesNotExist() {
        final WeatherParseOutcome outcome = parser.parse(Path.of("missing-file.csv"));

        assertTrue(outcome.hasIssues());
        assertTrue(outcome.issues().getFirst().message().contains("file not found"));
    }

    @Test
    void rejectsEmptyCsvAndInvalidHeaderAndInvalidColumns() throws IOException {
        final Path tempEmpty = Files.createTempFile("us042-empty", ".csv");
        Files.writeString(tempEmpty, "");
        final WeatherParseOutcome emptyOutcome = parser.parse(tempEmpty);
        assertTrue(emptyOutcome.hasIssues());
        assertTrue(emptyOutcome.issues().getFirst().message().contains("empty csv"));

        final Path tempHeader = Files.createTempFile("us042-header", ".csv");
        Files.writeString(tempHeader, "wrong,header\n121,2026-06-22T05:00:00,90,10");
        final WeatherParseOutcome headerOutcome = parser.parse(tempHeader);
        assertTrue(headerOutcome.hasIssues());
        assertTrue(headerOutcome.issues().getFirst().message().contains("invalid csv header"));

        final Path tempColumns = Files.createTempFile("us042-columns", ".csv");
        Files.writeString(tempColumns,
                "area_code,observation_at,wind_direction_deg,wind_speed_mps\n121,2026-06-22T05:00:00,90");
        final WeatherParseOutcome columnsOutcome = parser.parse(tempColumns);
        assertTrue(columnsOutcome.hasIssues());
        assertTrue(columnsOutcome.issues().getFirst().message().contains("expected 4 columns"));
    }

    @Test
    void coversInvalidNumericFieldsAndBlankAreaCode() throws IOException {
        final Path temp = Files.createTempFile("us042-bad-values", ".csv");
        Files.writeString(temp,
                "area_code,observation_at,wind_direction_deg,wind_speed_mps\n" +
                ",2026-06-22T05:00:00,90,10\n" +
                "121,2026-06-22T05:00:00,abc,10\n" +
                "121,2026-06-22T05:00:00,90,def\n");

        final WeatherParseOutcome outcome = parser.parse(temp);

        assertTrue(outcome.hasIssues());
        assertEquals(3, outcome.issues().size());
    }

    @Test
    void ignoresBlankLinesAndParsesValidData() throws IOException {
        final Path temp = Files.createTempFile("us042-valid-lines", ".csv");
        Files.writeString(temp,
                "area_code,observation_at,wind_direction_deg,wind_speed_mps\n" +
                "\n" +
                "121,2026-06-22T05:00:00,90,10\n");

        final WeatherParseOutcome outcome = parser.parse(temp);

        assertFalse(outcome.hasIssues());
        assertEquals(1, outcome.rows().size());
        assertEquals(LocalDateTime.of(2026, 6, 22, 5, 0), outcome.rows().getFirst().observationDate());
    }

    private static Path resolveFixture(final String fileName) {
        final List<Path> candidates = List.of(
                Path.of("docs", "US", "us_042", "fixtures", fileName),
                Path.of("..", "docs", "US", "us_042", "fixtures", fileName),
                Path.of("..", "..", "docs", "US", "us_042", "fixtures", fileName)
        );
        for (final Path candidate : candidates) {
            final Path normalized = candidate.normalize().toAbsolutePath();
            if (Files.isRegularFile(normalized)) {
                return normalized;
            }
        }
        return candidates.getFirst();
    }
}
