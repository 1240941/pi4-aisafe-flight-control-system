package eapli.aicontrol.weatherdatamanagement.imports;

import eapli.aicontrol.weatherdatamanagement.application.ImportIssue;

import java.util.List;
import java.util.Objects;

public final class WeatherParseOutcome {
    private final List<ParsedWeatherRow> rows;
    private final List<ImportIssue> issues;

    private WeatherParseOutcome(final List<ParsedWeatherRow> rows, final List<ImportIssue> issues) {
        this.rows = List.copyOf(Objects.requireNonNull(rows, "rows must not be null"));
        this.issues = List.copyOf(Objects.requireNonNull(issues, "issues must not be null"));
    }

    public static WeatherParseOutcome success(final List<ParsedWeatherRow> rows) {
        return new WeatherParseOutcome(rows, List.of());
    }

    public static WeatherParseOutcome failure(final List<ImportIssue> issues) {
        if (issues == null || issues.isEmpty()) {
            throw new IllegalArgumentException("issues must not be empty");
        }
        return new WeatherParseOutcome(List.of(), issues);
    }

    public List<ParsedWeatherRow> rows() {
        return rows;
    }

    public List<ImportIssue> issues() {
        return issues;
    }

    public boolean hasIssues() {
        return !issues.isEmpty();
    }
}
