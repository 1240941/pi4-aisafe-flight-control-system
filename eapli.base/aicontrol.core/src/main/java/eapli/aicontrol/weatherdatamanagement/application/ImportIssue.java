package eapli.aicontrol.weatherdatamanagement.application;

import java.util.Objects;

public final class ImportIssue {
    private final int row;
    private final int column;
    private final String message;

    public ImportIssue(final int row, final int column, final String message) {
        if (row < 1) {
            throw new IllegalArgumentException("row must be >= 1");
        }
        if (column < 1) {
            throw new IllegalArgumentException("column must be >= 1");
        }
        this.row = row;
        this.column = column;
        this.message = Objects.requireNonNull(message, "message must not be null").trim();
        if (this.message.isEmpty()) {
            throw new IllegalArgumentException("message must not be blank");
        }
    }

    public int row() {
        return row;
    }

    public int column() {
        return column;
    }

    public String message() {
        return message;
    }
}
