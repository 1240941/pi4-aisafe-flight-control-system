package pt.isep.sem4pi.coreflightdsl;

import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import gen.CoreFlightDSLLexer;
import gen.CoreFlightDSLParser;
import gen.FlightDSLLexer;
import gen.FlightDSLParser;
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
 * US081 pipeline: lexical and syntactic (ANTLR / V2a §3.4.4), listener and visitor on the parse tree
 * (§3.4.4.3-4), then {@link SemanticValidator} for domain rules (§3.4.5).
 * Only {@link FlightPlanImportResult#ok()} when every phase is clean.
 */
public final class FlightPlanImportService {

    private FlightPlanImportService() {
    }

    public static FlightPlanImportResult importFromPath(final Path path) throws IOException {
        final CharStream input = CharStreams.fromPath(path, StandardCharsets.UTF_8);
        return importFromCharStream(input);
    }

    public static FlightPlanImportResult importFromString(final String text, final String sourceName) {
        final CharStream input = CharStreams.fromString(text, sourceName);
        return importFromCharStream(input);
    }

    private static FlightPlanImportResult importFromCharStream(final CharStream input) {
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
        issues.addAll(SemanticValidator.validate(plan));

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

    // --- US083: block-oriented Flight DSL (FlightDSL.g4) ---

    public static FlightPlanImportResult importBlockFromPath(final Path path) throws IOException {
        return importBlockFromCharStream(CharStreams.fromPath(path, StandardCharsets.UTF_8), null);
    }

    public static FlightPlanImportResult importBlockFromPath(final Path path, final Set<String> knownFlightIds)
            throws IOException {
        return importBlockFromCharStream(CharStreams.fromPath(path, StandardCharsets.UTF_8), knownFlightIds);
    }

    public static FlightPlanImportResult importBlockFromString(final String text, final String sourceName) {
        return importBlockFromCharStream(CharStreams.fromString(text, sourceName), null);
    }

    public static FlightPlanImportResult importBlockFromString(final String text, final String sourceName,
                                                               final Set<String> knownFlightIds) {
        return importBlockFromCharStream(CharStreams.fromString(text, sourceName), knownFlightIds);
    }

    private static FlightPlanImportResult importBlockFromCharStream(final CharStream input,
                                                                    final Set<String> knownFlightIds) {
        final DslErrorCollector lexErrors = new DslErrorCollector(ImportPhase.LEXICAL);
        final FlightDSLLexer lexer = new FlightDSLLexer(input);
        lexer.removeErrorListeners();
        lexer.addErrorListener(lexErrors);

        final CommonTokenStream tokens = new CommonTokenStream(lexer);
        final FlightDSLParser parser = new FlightDSLParser(tokens);
        final DslErrorCollector parseErrors = new DslErrorCollector(ImportPhase.SYNTACTIC);
        parser.removeErrorListeners();
        parser.addErrorListener(parseErrors);

        final FlightDSLParser.FlightPlanContext tree = parser.flightPlan();

        final List<ImportIssue> issues = new ArrayList<>();
        issues.addAll(lexErrors.issues());
        issues.addAll(parseErrors.issues());
        if (!issues.isEmpty()) {
            return FlightPlanImportResult.failure(issues);
        }

        final List<Integer> listenerSegmentCounts = FlightDSLSegmentStructureListener.countSegmentsPerLeg(tree);
        final FlightPlanModel plan = (FlightPlanModel) new FlightDSLBuilderVisitor().visit(tree);

        segmentCountConsistency(listenerSegmentCounts, plan, issues);
        issues.addAll(FlightDSLSemanticValidator.validate(plan, knownFlightIds));

        if (!issues.isEmpty()) {
            return FlightPlanImportResult.failure(issues);
        }
        return FlightPlanImportResult.success(plan);
    }
}

