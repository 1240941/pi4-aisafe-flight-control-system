package eapli.aicontrol.weatherdatamanagement.application;

import java.util.List;
import java.util.Objects;

public final class BulkWeatherImportResult {
    private final boolean ok;
    private final int importedCount;
    private final List<ImportIssue> issues;

    private BulkWeatherImportResult(final boolean ok, final int importedCount, final List<ImportIssue> issues) {
        this.ok = ok;
        this.importedCount = importedCount;
        this.issues = List.copyOf(Objects.requireNonNull(issues, "issues must not be null"));
    }

    public static BulkWeatherImportResult success(final int importedCount) {
        if (importedCount < 0) {
            throw new IllegalArgumentException("importedCount must be >= 0");
        }
        return new BulkWeatherImportResult(true, importedCount, List.of());
    }

    public static BulkWeatherImportResult failure(final List<ImportIssue> issues) {
        if (issues == null || issues.isEmpty()) {
            throw new IllegalArgumentException("issues must not be empty");
        }
        return new BulkWeatherImportResult(false, 0, issues);
    }

    public boolean ok() {
        return ok;
    }

    public int importedCount() {
        return importedCount;
    }

    public List<ImportIssue> issues() {
        return issues;
    }
}
