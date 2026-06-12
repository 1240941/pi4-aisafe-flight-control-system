package eapli.aicontrol.reporting.infrastructure;

import eapli.aicontrol.reporting.domain.SimulationReport;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class SimulationSummaryParserTest {

    @Test
    void parsesCompleteSimulationReport(@TempDir Path dir) throws Exception {

        final Path file = dir.resolve("simulation.txt");

        Files.writeString(file, """
                FINAL VALIDATION RESULT: PASS
                Total flights: 2

                Flight 1 (plan id 123, route LIS-PORTO): OK - records
                Flight 2 (plan id 456, route MAD-LIS): FAILED - records

                Event 1: Loss of separation
                Simulated time: 120.5 s
                lat=41.1 lon=-8.6
                lat=41.2 lon=-8.7
                """);

        final SimulationReport report =
                SimulationSummaryParser.parse(file);

        assertTrue(report.passed());
        assertEquals(2, report.totalFlights());

        assertEquals(2, report.flightStatuses().size());
        assertEquals(1, report.violations().size());

        assertEquals(1,
                report.flightStatuses().get(0).flightNumber());

        assertEquals("LIS-PORTO",
                report.flightStatuses().get(0).route());

        assertEquals("OK",
                report.flightStatuses().get(0).status());

        final var violation = report.violations().get(0);

        assertEquals("Loss of separation", violation.type());
        assertEquals(120.5, violation.simulatedTimeSeconds());
        assertEquals(41.1, violation.latitudeA());
        assertEquals(-8.6, violation.longitudeA());
    }

    @Test
    void parsesFailResultCorrectly(@TempDir Path dir) throws Exception {

        final Path file = dir.resolve("simulation.txt");

        Files.writeString(file, """
                FINAL VALIDATION RESULT: FAIL
                Total flights: 0
                """);

        final SimulationReport report =
                SimulationSummaryParser.parse(file);

        assertFalse(report.passed());
        assertEquals(0, report.totalFlights());
        assertTrue(report.flightStatuses().isEmpty());
    }

    @Test
    void handlesMissingSectionsGracefully(@TempDir Path dir) throws Exception {

        final Path file = dir.resolve("simulation.txt");

        Files.writeString(file, """
                Some random unrelated text
                """);

        final SimulationReport report =
                SimulationSummaryParser.parse(file);

        assertFalse(report.passed());
        assertEquals(0, report.totalFlights());
        assertTrue(report.flightStatuses().isEmpty());
        assertTrue(report.violations().isEmpty());
    }

    @Test
    void throwsIOExceptionWhenFileMissing() {

        final Path fake = Path.of("nonexistent-file.txt");

        assertThrows(java.io.IOException.class,
                () -> SimulationSummaryParser.parse(fake));
    }
}