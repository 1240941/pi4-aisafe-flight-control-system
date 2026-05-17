package pt.isep.sem4pi.coreflightdsl;

import pt.isep.sem4pi.coreflightdsl.domain.ImportPhase;

import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Captures ANTLR lexer/parser diagnostics with line/column (§3.4.4.6).
 */
public final class DslErrorCollector extends BaseErrorListener {

    private final ImportPhase phase;
    private final List<ImportIssue> issues = new ArrayList<>();

    public DslErrorCollector(final ImportPhase phase) {
        this.phase = phase;
    }

    @Override
    public void syntaxError(final Recognizer<?, ?> recognizer, final Object offendingSymbol,
                            final int line, final int charPositionInLine, final String msg,
                            final RecognitionException e) {
        // ANTLR charPositionInLine is 0-based; expose 1-based column for users
        issues.add(new ImportIssue(phase, line, charPositionInLine + 1, msg));
    }

    public List<ImportIssue> issues() {
        return Collections.unmodifiableList(issues);
    }

    public boolean hasErrors() {
        return !issues.isEmpty();
    }
}
