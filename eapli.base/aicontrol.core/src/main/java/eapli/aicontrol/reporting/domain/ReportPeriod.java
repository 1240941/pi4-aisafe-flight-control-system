package eapli.aicontrol.reporting.domain;

import java.util.Objects;

public final class ReportPeriod {

    private final int year;
    private final int month;

    public ReportPeriod(final int year, final int month) {
        if (year < 2000 || year > 2100) {
            throw new IllegalArgumentException("year out of supported range");
        }
        if (month < 1 || month > 12) {
            throw new IllegalArgumentException("month must be between 1 and 12");
        }
        this.year = year;
        this.month = month;
    }

    public int year() {
        return year;
    }

    public int month() {
        return month;
    }

    public String label() {
        return String.format("%04d-%02d", year, month);
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ReportPeriod that)) {
            return false;
        }
        return year == that.year && month == that.month;
    }

    @Override
    public int hashCode() {
        return Objects.hash(year, month);
    }
}
