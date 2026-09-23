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
    private static final String VALID_BASE = """
            flight UX1144 regular {
              leg {
                departure OPO
                arrival MAD
                route { from OPO to MAD }
                segment {
                  from 41.2 -8.6 100 FT
                  to 40.5 -3.5 1000 FT
                  width 5 NM wind 270 15 KT
                }
                fuel { 4200 kg }
                departure_time 2026-05-17T14:00:00
              }
            }
            """;

    @Test
    void validFileImportsSuccessfully() throws Exception {
        final FlightPlanImportResult result =
                FlightPlanImportService.importFromPath(RESOURCES.resolve("valid.flight"));
        assertTrue(result.ok(), () -> result.issues().toString());
        assertEquals("UX1144", result.plan().orElseThrow().flightId());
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
                RESOURCES.resolve("valid.flight"), Set.of("UX1144"));
        assertFalse(result.ok());
        assertTrue(result.issues().stream().anyMatch(i -> i.message().contains("not unique")));
    }

    @Test
    void strictFlightIdentifierFormatIsLexicallyValidated() {
        final String badId = VALID_BASE.replace("UX1144", "DEMO01");
        final FlightPlanImportResult result =
                FlightPlanImportService.importFromString(badId, "bad-id.flight");

        assertFalse(result.ok());
        assertTrue(result.issues().stream().anyMatch(i -> i.phase() == ImportPhase.LEXICAL
                || i.phase() == ImportPhase.SYNTACTIC));
    }

    @Test
    void semanticWindDirectionOutOfRangeIsRejected() {
        final String badWindDirection = VALID_BASE.replace("wind 270 15 KT", "wind 361 15 KT");
        final FlightPlanImportResult result =
                FlightPlanImportService.importFromString(badWindDirection, "bad-wind-direction.flight");

        assertFalse(result.ok());
        assertTrue(result.issues().stream().anyMatch(i -> i.phase() == ImportPhase.SEMANTIC
                && i.message().contains("wind direction")));
    }

    @Test
    void semanticDepartureTimeMustBeValidIsoDateTime() {
        final String badDepartureTime = VALID_BASE.replace(
                "departure_time 2026-05-17T14:00:00",
                "departure_time 2026-02-30T14:00:00");
        final FlightPlanImportResult result =
                FlightPlanImportService.importFromString(badDepartureTime, "bad-datetime.flight");

        assertFalse(result.ok());
        assertTrue(result.issues().stream().anyMatch(i -> i.phase() == ImportPhase.SEMANTIC
                && i.message().contains("DEPARTURE_TIME")));
    }

    @Test
    void semanticLegChainingMustBeConsistentInMultiLegPlans() {
        final String inconsistentChain = """
                flight TP1234 regular {
                  leg {
                    departure OPO
                    arrival MAD
                    route { from OPO to MAD }
                    segment {
                      from 41.2 -8.6 100 FT
                      to 40.5 -3.5 1000 FT
                      width 5 NM wind 270 15 KT
                    }
                    fuel { 4200 kg }
                  }
                  leg {
                    departure LIS
                    arrival BCN
                    route { from LIS to BCN }
                    segment {
                      from 38.7 -9.1 100 FT
                      to 41.3 2.1 1000 FT
                      width 5 NM wind 250 12 KT
                    }
                    fuel { 4100 kg }
                  }
                }
                """;
        final FlightPlanImportResult result =
                FlightPlanImportService.importFromString(inconsistentChain, "bad-chain.flight");

        assertFalse(result.ok());
        assertTrue(result.issues().stream().anyMatch(i -> i.phase() == ImportPhase.SEMANTIC
                && i.message().contains("arrival airport must match")));
    }

    @Test
    void semanticAirportCannotBeVisitedTwice() {
        final String repeatedAirport = """
                flight FR9441 charter {
                  leg {
                    departure OPO
                    arrival MAD
                    route { from OPO to MAD }
                    segment {
                      from 41.2 -8.6 100 FT
                      to 40.5 -3.5 1000 FT
                      width 5 NM wind 270 15 KT
                    }
                    fuel { 4200 kg }
                  }
                  leg {
                    departure MAD
                    arrival OPO
                    route { from MAD to OPO }
                    segment {
                      from 40.5 -3.5 1000 FT
                      to 41.2 -8.6 100 FT
                      width 5 NM wind 090 20 KT
                    }
                    fuel { 4000 kg }
                  }
                }
                """;
        final FlightPlanImportResult result =
                FlightPlanImportService.importFromString(repeatedAirport, "repeat-airport.flight");

        assertFalse(result.ok());
        assertTrue(result.issues().stream().anyMatch(i -> i.phase() == ImportPhase.SEMANTIC
                && i.message().contains("cannot be visited twice")));
    }

    private static boolean hasSourcePosition(final ImportIssue issue) {
        return issue.hasPosition();
    }
}
