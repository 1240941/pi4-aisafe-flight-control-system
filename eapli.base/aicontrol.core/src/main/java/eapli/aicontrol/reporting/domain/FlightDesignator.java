package eapli.aicontrol.reporting.domain;

import java.util.Objects;

public final class FlightDesignator {

    private final String designator;

    public FlightDesignator(final String designator) {
        if (designator == null || designator.isBlank()) {
            throw new IllegalArgumentException("flight designator is required");
        }
        this.designator = designator.trim();
    }

    public String designator() {
        return designator;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof FlightDesignator that)) {
            return false;
        }
        return Objects.equals(designator, that.designator);
    }

    @Override
    public int hashCode() {
        return Objects.hash(designator);
    }
}
