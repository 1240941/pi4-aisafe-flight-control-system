package pt.isep.sem4pi.coreflightdsl;

import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import gen.CoreFlightDSLLexer;
import gen.CoreFlightDSLParser;
import pt.isep.sem4pi.coreflightdsl.domain.FlightPlanModel;
import pt.isep.sem4pi.coreflightdsl.domain.ImportPhase;
import pt.isep.sem4pi.coreflightdsl.domain.LegModel;
import pt.isep.sem4pi.coreflightdsl.domain.SemanticValidator;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * US081 — import a flight plan file after full validation.
 * US083 — grammar, listener, visitor and {@link SemanticValidator} live in this module;
 * this class orchestrates the pipeline only (no separate grammar for US081).
 */
public final class FlightPlanImportService {

    private FlightPlanImportService() {
    }

    /** US081: validate file at {@code path} and build domain model when {@link FlightPlanImportResult#ok()}. */
    public static FlightPlanImportResult importFromPath(final Path path) throws IOException {
        return importFromCharStream(CharStreams.fromPath(path, StandardCharsets.UTF_8), null);
    }

    /** US081 with optional check against flight ids already stored in the application. */
    public static FlightPlanImportResult importFromPath(final Path path, final Set<String> knownFlightIds)
            throws IOException {
        return importFromCharStream(CharStreams.fromPath(path, StandardCharsets.UTF_8), knownFlightIds);
    }

    public static FlightPlanImportResult importFromString(final String text, final String sourceName) {
        return importFromCharStream(CharStreams.fromString(text, sourceName), null);
    }

    public static FlightPlanImportResult importFromString(final String text, final String sourceName,
                                                          final Set<String> knownFlightIds) {
        return importFromCharStream(CharStreams.fromString(text, sourceName), knownFlightIds);
    }

    private static FlightPlanImportResult importFromCharStream(final CharStream input,
                                                               final Set<String> knownFlightIds) {
        final DslErrorCollector lexErrors = new DslErrorCollector(ImportPhase.LEXICAL);
        final CoreFlightDSLLexer lexer = new CoreFlightDSLLexer(input);
        lexer.removeErrorListeners();
        lexer.addErrorListener(lexErrors);

        final CommonTokenStream tokens = new CommonTokenStream(lexer);
        final CoreFlightDSLParser parser = new CoreFlightDSLParser(tokens);
        final DslErrorCollector parseErrors = new DslErrorCollector(ImportPhase.SYNTACTIC);
        parser.removeErrorListeners();
        parser.addErrorListener(parseErrors);

        final CoreFlightDSLParser.FlightPlanContext tree = parser.flightPlan();

        final List<ImportIssue> issues = new ArrayList<>();
        issues.addAll(lexErrors.issues());
        issues.addAll(parseErrors.issues());
        if (!issues.isEmpty()) {
            return FlightPlanImportResult.failure(issues);
        }

        final List<Integer> listenerSegmentCounts = SegmentStructureListener.countSegmentsPerLeg(tree);
        final FlightPlanModel plan = (FlightPlanModel) new FlightPlanBuilderVisitor().visit(tree);

        segmentCountConsistency(listenerSegmentCounts, plan, issues);
        issues.addAll(SemanticValidator.validate(plan, knownFlightIds));

        if (!issues.isEmpty()) {
            return FlightPlanImportResult.failure(issues);
        }
        return FlightPlanImportResult.success(plan);
    }

    private static void segmentCountConsistency(final List<Integer> listenerSegmentCounts,
                                                final FlightPlanModel plan,
                                                final List<ImportIssue> issues) {
        final List<LegModel> legs = plan.legs();
        if (listenerSegmentCounts.size() != legs.size()) {
            issues.add(new ImportIssue(ImportPhase.SEMANTIC, 0, 0,
                    "Internal consistency: listener saw " + listenerSegmentCounts.size()
                            + " leg(s) but the visitor built " + legs.size() + "."));
            return;
        }
        for (int i = 0; i < legs.size(); i++) {
            final int fromListener = listenerSegmentCounts.get(i);
            final int fromVisitor = legs.get(i).segments().size();
            if (fromListener != fromVisitor) {
                issues.add(new ImportIssue(ImportPhase.SEMANTIC, 0, 0,
                        "Leg " + (i + 1) + ": segment count from parse-tree listener (" + fromListener
                                + ") does not match visitor-built model (" + fromVisitor + ")."));
            }
        }
    }
}
