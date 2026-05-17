package pt.isep.sem4pi.coreflightdsl;

import pt.isep.sem4pi.coreflightdsl.domain.ImportPhase;

import java.util.Objects;

/**
 * Single diagnostic: type, optional line/column (1-based column for human readers), message.
 */
public final class ImportIssue {

    private final ImportPhase phase;
    private final int line;
    private final int column;
    private final String message;

    public ImportIssue(final ImportPhase phase, final int line, final int column, final String message) {
        this.phase = Objects.requireNonNull(phase);
        this.line = line;
        this.column = column;
        this.message = Objects.requireNonNull(message);
    }

    public ImportPhase phase() {
        return phase;
    }

    /** 1-based line, or 0 if unknown. */
    public int line() {
        return line;
    }

    /** 1-based column, or 0 if unknown. */
    public int column() {
        return column;
    }

    public String message() {
        return message;
    }

    @Override
    public String toString() {
        if (line > 0 && column > 0) {
            return String.format("[%s] line %d:%d — %s", phase, line, column, message);
        }
        if (line > 0) {
            return String.format("[%s] line %d — %s", phase, line, message);
        }
        return String.format("[%s] %s", phase, message);
    }
}
