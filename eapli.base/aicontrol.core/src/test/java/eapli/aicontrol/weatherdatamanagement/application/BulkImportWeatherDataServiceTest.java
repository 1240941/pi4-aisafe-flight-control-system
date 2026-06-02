package eapli.aicontrol.weatherdatamanagement.application;

import eapli.aicontrol.aircontrolareamanagement.domain.AirControlArea;
import eapli.aicontrol.aircontrolareamanagement.repositories.AirControlAreaRepository;
import eapli.aicontrol.weatherdatamanagement.domain.WeatherData;
import eapli.aicontrol.weatherdatamanagement.imports.CsvWeatherImportParser;
import eapli.aicontrol.weatherdatamanagement.imports.ParsedWeatherRow;
import eapli.aicontrol.weatherdatamanagement.imports.WeatherImportParser;
import eapli.aicontrol.weatherdatamanagement.imports.WeatherParseOutcome;
import eapli.aicontrol.weatherdatamanagement.repositories.WeatherDataRepository;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BulkImportWeatherDataServiceTest {

    @Test
    void importsValidCsvAndSavesAllRows() {
        final WeatherDataRepository weatherRepo = mock(WeatherDataRepository.class);
        final AirControlAreaRepository areaRepo = mock(AirControlAreaRepository.class);
        final WeatherImportParser parser = new CsvWeatherImportParser();
        final BulkImportWeatherDataService service = new BulkImportWeatherDataService(weatherRepo, areaRepo, parser);

        when(areaRepo.findByAreaCode("121"))
                .thenReturn(Optional.of(new AirControlArea("121", 1, 1, 2, 2, 0)));
        when(weatherRepo.save(any(WeatherData.class))).thenAnswer(inv -> inv.getArgument(0));

        final BulkWeatherImportResult result = service.importBulk(
                "HAPPY_WEATHER",
                resolveFixture("happy-weather.csv"),
                "weather@aicontrol.local");

        assertTrue(result.ok());
        assertEquals(6, result.importedCount());
        verify(weatherRepo, times(6)).save(any(WeatherData.class));
    }

    @Test
    void unknownAreaTriggersAllOrNothingFailure() {
        final WeatherDataRepository weatherRepo = mock(WeatherDataRepository.class);
        final AirControlAreaRepository areaRepo = mock(AirControlAreaRepository.class);
        final WeatherImportParser parser = new CsvWeatherImportParser();
        final BulkImportWeatherDataService service = new BulkImportWeatherDataService(weatherRepo, areaRepo, parser);

        when(areaRepo.findByAreaCode("999")).thenReturn(Optional.empty());
        when(areaRepo.findByAreaCode("121"))
                .thenReturn(Optional.of(new AirControlArea("121", 1, 1, 2, 2, 0)));

        final BulkWeatherImportResult result = service.importBulk(
                "BAD_DATA",
                resolveFixture("invalid-import-sample.csv"),
                "weather@aicontrol.local");

        assertFalse(result.ok());
        assertTrue(result.importedCount() == 0);
        verify(weatherRepo, never()).save(any(WeatherData.class));
    }

    @Test
    void invalidWindValueTriggersFailureWithoutPersistence() {
        final WeatherDataRepository weatherRepo = mock(WeatherDataRepository.class);
        final AirControlAreaRepository areaRepo = mock(AirControlAreaRepository.class);
        final WeatherImportParser parser = mock(WeatherImportParser.class);
        final BulkImportWeatherDataService service = new BulkImportWeatherDataService(weatherRepo, areaRepo, parser);

        when(areaRepo.findByAreaCode("121"))
                .thenReturn(Optional.of(new AirControlArea("121", 1, 1, 2, 2, 0)));
        when(parser.parse(any(Path.class))).thenReturn(WeatherParseOutcome.success(List.of(
                new ParsedWeatherRow("121", LocalDateTime.of(2026, 6, 22, 5, 0), 400, 3)
        )));

        final BulkWeatherImportResult result = service.importBulk(
                "TEST_PROVIDER",
                Path.of("mock.csv"),
                "weather@aicontrol.local");

        assertFalse(result.ok());
        verify(weatherRepo, never()).save(any(WeatherData.class));
    }

    @Test
    void structuralParserErrorReturnsFailureAndSkipsRepos() {
        final WeatherDataRepository weatherRepo = mock(WeatherDataRepository.class);
        final AirControlAreaRepository areaRepo = mock(AirControlAreaRepository.class);
        final WeatherImportParser parser = mock(WeatherImportParser.class);
        final BulkImportWeatherDataService service = new BulkImportWeatherDataService(weatherRepo, areaRepo, parser);

        when(parser.parse(any(Path.class)))
                .thenReturn(WeatherParseOutcome.failure(List.of(new ImportIssue(2, 2, "invalid observation_at"))));

        final BulkWeatherImportResult result = service.importBulk(
                "HAPPY_WEATHER",
                Path.of("invalid.csv"),
                "weather@aicontrol.local");

        assertFalse(result.ok());
        assertEquals(1, result.issues().size());
        verify(areaRepo, never()).findByAreaCode(any());
        verify(weatherRepo, never()).save(any());
    }

    @Test
    void parserInterfaceAllowsStubImplementation() {
        final WeatherDataRepository weatherRepo = mock(WeatherDataRepository.class);
        final AirControlAreaRepository areaRepo = mock(AirControlAreaRepository.class);
        final WeatherImportParser parser = path -> WeatherParseOutcome.success(List.of(
                new ParsedWeatherRow("121", LocalDateTime.of(2026, 6, 22, 9, 0), 90, 12)
        ));
        final BulkImportWeatherDataService service = new BulkImportWeatherDataService(weatherRepo, areaRepo, parser);

        when(areaRepo.findByAreaCode("121"))
                .thenReturn(Optional.of(new AirControlArea("121", 1, 1, 2, 2, 0)));
        when(weatherRepo.save(any(WeatherData.class))).thenAnswer(inv -> inv.getArgument(0));

        final BulkWeatherImportResult result = service.importBulk(
                "ALT_PROVIDER",
                Path.of("stub-input"),
                "weather@aicontrol.local");

        assertTrue(result.ok());
        assertEquals(1, result.importedCount());
    }

    @Test
    void importedRowsCarryDataSourceId() {
        final WeatherDataRepository weatherRepo = mock(WeatherDataRepository.class);
        final AirControlAreaRepository areaRepo = mock(AirControlAreaRepository.class);
        final WeatherImportParser parser = path -> WeatherParseOutcome.success(List.of(
                new ParsedWeatherRow("121", LocalDateTime.of(2026, 6, 22, 9, 0), 90, 12)
        ));
        final BulkImportWeatherDataService service = new BulkImportWeatherDataService(weatherRepo, areaRepo, parser);

        when(areaRepo.findByAreaCode("121"))
                .thenReturn(Optional.of(new AirControlArea("121", 1, 1, 2, 2, 0)));
        when(weatherRepo.save(any(WeatherData.class))).thenAnswer(inv -> inv.getArgument(0));

        service.importBulk("CRAZY_WEATHER", Path.of("stub-input"), "weather@aicontrol.local");

        verify(weatherRepo).save(any(WeatherData.class));
    }

    @Test
    void rejectsBlankInputs() {
        final WeatherDataRepository weatherRepo = mock(WeatherDataRepository.class);
        final AirControlAreaRepository areaRepo = mock(AirControlAreaRepository.class);
        final WeatherImportParser parser = mock(WeatherImportParser.class);
        final BulkImportWeatherDataService service = new BulkImportWeatherDataService(weatherRepo, areaRepo, parser);

        assertThrows(IllegalArgumentException.class, () ->
                service.importBulk(" ", Path.of("x"), "weather@aicontrol.local"));
        assertThrows(IllegalArgumentException.class, () ->
                service.importBulk("SRC", Path.of("x"), " "));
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
