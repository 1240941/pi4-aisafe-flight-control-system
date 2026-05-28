package eapli.aicontrol.weatherdatamanagement.application;

import eapli.aicontrol.weatherdatamanagement.imports.ParsedWeatherRow;
import eapli.aicontrol.weatherdatamanagement.imports.WeatherParseOutcome;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BulkImportWeatherDataValueTypesTest {

    @Test
    void importIssueValidatesArguments() {
        assertThrows(IllegalArgumentException.class, () -> new ImportIssue(0, 1, "x"));
        assertThrows(IllegalArgumentException.class, () -> new ImportIssue(1, 0, "x"));
        assertThrows(IllegalArgumentException.class, () -> new ImportIssue(1, 1, " "));
        assertThrows(NullPointerException.class, () -> new ImportIssue(1, 1, null));

        final ImportIssue issue = new ImportIssue(2, 3, " invalid ");
        assertEquals(2, issue.row());
        assertEquals(3, issue.column());
        assertEquals("invalid", issue.message());
    }

    @Test
    void bulkResultCoversSuccessAndFailureFactories() {
        assertThrows(IllegalArgumentException.class, () -> BulkWeatherImportResult.success(-1));
        assertThrows(IllegalArgumentException.class, () -> BulkWeatherImportResult.failure(List.of()));

        final BulkWeatherImportResult success = BulkWeatherImportResult.success(2);
        assertTrue(success.ok());
        assertEquals(2, success.importedCount());
        assertTrue(success.issues().isEmpty());

        final BulkWeatherImportResult failure = BulkWeatherImportResult.failure(List.of(new ImportIssue(2, 1, "bad")));
        assertFalse(failure.ok());
        assertEquals(0, failure.importedCount());
        assertEquals(1, failure.issues().size());
    }

    @Test
    void parseOutcomeCoversFactoriesAndHasIssues() {
        assertThrows(IllegalArgumentException.class, () -> WeatherParseOutcome.failure(List.of()));

        final WeatherParseOutcome success = WeatherParseOutcome.success(List.of(
                new ParsedWeatherRow("121", LocalDateTime.of(2026, 6, 22, 5, 0), 90, 10)
        ));
        assertFalse(success.hasIssues());
        assertEquals(1, success.rows().size());

        final WeatherParseOutcome failure = WeatherParseOutcome.failure(List.of(new ImportIssue(2, 1, "bad")));
        assertTrue(failure.hasIssues());
        assertEquals(1, failure.issues().size());
        assertTrue(failure.rows().isEmpty());
    }

    @Test
    void parsedWeatherRowValidatesMandatoryFields() {
        assertThrows(NullPointerException.class, () ->
                new ParsedWeatherRow(null, LocalDateTime.now(), 90, 10));
        assertThrows(IllegalArgumentException.class, () ->
                new ParsedWeatherRow(" ", LocalDateTime.now(), 90, 10));
        assertThrows(NullPointerException.class, () ->
                new ParsedWeatherRow("121", null, 90, 10));
    }
}
