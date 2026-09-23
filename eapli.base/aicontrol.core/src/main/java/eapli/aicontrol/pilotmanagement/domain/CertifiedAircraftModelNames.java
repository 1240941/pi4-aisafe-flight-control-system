package eapli.aicontrol.pilotmanagement.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class CertifiedAircraftModelNames {

    private List<String> modelNames = new ArrayList<>();

    protected CertifiedAircraftModelNames() {
    }

    public CertifiedAircraftModelNames(final List<String> modelNames) {

        if (modelNames == null || modelNames.isEmpty()) {
            throw new IllegalArgumentException("At least one certified aircraft model is required");
        }

        final List<String> cleaned = new ArrayList<>();

        for (final String model : modelNames) {

            if (model == null) {
                throw new IllegalArgumentException("Aircraft model name cannot be null");
            }

            final String normalized = model.trim();

            if (normalized.isBlank()) {
                throw new IllegalArgumentException("Aircraft model name cannot be blank");
            }

            if (cleaned.contains(normalized)) {
                throw new IllegalArgumentException("Duplicate aircraft model is not allowed: " + normalized);
            }

            cleaned.add(normalized);
        }

        this.modelNames = List.copyOf(cleaned);
    }

    public List<String> modelNames() {
        return Collections.unmodifiableList(modelNames);
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CertifiedAircraftModelNames that)) {
            return false;
        }
        return Objects.equals(modelNames, that.modelNames);
    }

    @Override
    public int hashCode() {
        return Objects.hash(modelNames);
    }

    @Override
    public String toString() {
        return String.join(",", modelNames);
    }
}
