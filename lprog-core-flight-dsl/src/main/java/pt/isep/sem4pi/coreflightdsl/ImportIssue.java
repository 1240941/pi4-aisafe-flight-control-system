package pt.isep.sem4pi.coreflightdsl;

import pt.isep.sem4pi.coreflightdsl.domain.ImportPhase;

import java.util.Objects;

/**
 * Single diagnostic: phase, optional source position (lexical/syntactic), message.
 */
public final class ImportIssue {

    private final ImportPhase phase;
    private final int line;
    private final int column;
    private final String message;

    private ImportIssue(final ImportPhase phase, final int line, final int column, final String message) {
        this.phase = Objects.requireNonNull(phase);
        this.line = line;
        this.column = column;
        this.message = Objects.requireNonNull(message);
    }

    /** Issue with line and column (lexical / syntactic). */
    public static ImportIssue at(final ImportPhase phase, final int line, final int column, final String message) {
        return new ImportIssue(phase, line, column, message);
    }

    /** Issue without source position (semantic and similar). */
    public static ImportIssue withoutPosition(final ImportPhase phase, final String message) {
        return new ImportIssue(phase, 0, 0, message);
    }

    /** Semantic issue without line/column. */
    public static ImportIssue semantic(final String message) {
        return withoutPosition(ImportPhase.SEMANTIC, message);
    }

    public ImportPhase phase() {
        return phase;
    }

    /** 1-based line when {@link #hasPosition()}; otherwise 0. */
    public int line() {
        return line;
    }

    /** 1-based column when {@link #hasPosition()}; otherwise 0. */
    public int column() {
        return column;
    }

    public boolean hasPosition() {
        return line > 0 && column > 0;
    }

    public String message() {
        return message;
    }

    @Override
    public String toString() {
        if (hasPosition()) {
            return String.format("[%s] line %d:%d — %s", phase, line, column, message);
        }
        if (line > 0) {
            return String.format("[%s] line %d — %s", phase, line, message);
        }
        return String.format("[%s] %s", phase, message);
    }
}
