package pt.isep.sem4pi.coreflightdsl;

import org.junit.jupiter.api.Test;
import pt.isep.sem4pi.coreflightdsl.domain.ImportPhase;

import java.nio.file.Path;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FlightPlanImportServiceTest {

    private static final Path RESOURCES = Path.of("src/test/resources");

    @Test
    void validFileImportsSuccessfully() throws Exception {
        final FlightPlanImportResult result =
                FlightPlanImportService.importFromPath(RESOURCES.resolve("valid.flight"));
        assertTrue(result.ok(), () -> result.issues().toString());
        assertEquals("DEMO01", result.plan().orElseThrow().flightId());
    }

    @Test
    void invalidSyntaxReportsSyntacticIssuesWithPosition() throws Exception {
        final FlightPlanImportResult result =
                FlightPlanImportService.importFromPath(RESOURCES.resolve("invalid-syntax.flight"));
        assertFalse(result.ok());
        assertTrue(result.plan().isEmpty());
        assertTrue(result.issues().stream().anyMatch(i -> i.phase() == ImportPhase.SYNTACTIC
                || i.phase() == ImportPhase.LEXICAL));
        assertTrue(result.issues().stream().anyMatch(FlightPlanImportServiceTest::hasSourcePosition));
    }

    @Test
    void invalidLexicalReportsLexicalIssuesWithPosition() throws Exception {
        final FlightPlanImportResult result =
                FlightPlanImportService.importFromPath(RESOURCES.resolve("invalid-lexical.flight"));
        assertFalse(result.ok());
        assertTrue(result.issues().stream().anyMatch(i -> i.phase() == ImportPhase.LEXICAL),
                () -> result.issues().toString());
        assertTrue(result.issues().stream().anyMatch(FlightPlanImportServiceTest::hasSourcePosition));
    }

    @Test
    void invalidSemanticsReportsSemanticIssues() throws Exception {
        final FlightPlanImportResult result =
                FlightPlanImportService.importFromPath(RESOURCES.resolve("invalid-semantic-airports.flight"));
        assertFalse(result.ok());
        assertTrue(result.issues().stream().anyMatch(i -> i.phase() == ImportPhase.SEMANTIC));
        assertTrue(result.issues().stream().anyMatch(i -> i.message().contains("route origin")));
    }

    @Test
    void duplicateFlightIdRejectedWhenKnownIdsProvided() throws Exception {
        final FlightPlanImportResult result = FlightPlanImportService.importFromPath(
                RESOURCES.resolve("valid.flight"), Set.of("DEMO01"));
        assertFalse(result.ok());
        assertTrue(result.issues().stream().anyMatch(i -> i.message().contains("not unique")));
    }

    private static boolean hasSourcePosition(final ImportIssue issue) {
        return issue.hasPosition();
    }
}
