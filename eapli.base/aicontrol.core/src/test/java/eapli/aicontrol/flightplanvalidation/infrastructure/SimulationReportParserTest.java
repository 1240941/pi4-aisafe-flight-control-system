package eapli.aicontrol.flightplanvalidation.infrastructure;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SimulationReportParserTest {

    @Test
    void parsesPassReport(@TempDir final Path tempDir) throws Exception {
        final Path report = tempDir.resolve("simulation_report.txt");
        copyResource("flightplanvalidation/simulation_report_pass.txt", report);

        assertTrue(SimulationReportParser.parse(report).ok());
    }

    @Test
    void parsesFailReport(@TempDir final Path tempDir) throws Exception {
        final Path report = tempDir.resolve("simulation_report.txt");
        copyResource("flightplanvalidation/simulation_report_fail.txt", report);

        final var result = SimulationReportParser.parse(report);
        assertFalse(result.ok());
        assertTrue(result.issues().stream().anyMatch(i -> "PHYSICS_FAIL".equals(i.code())));
        assertTrue(result.issues().stream().anyMatch(i -> "SAFETY_SEPARATION".equals(i.code())));
    }

    @Test
    void missingReportFails(@TempDir final Path tempDir) throws Exception {
        final var result = SimulationReportParser.parse(tempDir.resolve("missing.txt"));
        assertFalse(result.ok());
        assertTrue(result.issues().stream().anyMatch(i -> "PHYSICS_REPORT_MISSING".equals(i.code())));
    }

    private static void copyResource(final String resource, final Path target) throws Exception {
        try (InputStream in = SimulationReportParserTest.class.getClassLoader().getResourceAsStream(resource)) {
            assertNotNull(in, "missing test resource: " + resource);
            Files.copy(in, target);
        }
    }
}
