package eapli.aicontrol.pilotmanagement.domain;

import jakarta.persistence.ElementCollection;
import jakarta.persistence.FetchType;

import java.util.*;

public class CertifiedAircraftModelNames {

    @ElementCollection(fetch = FetchType.LAZY)
    private List<String> modelNames = new ArrayList<>();

    protected CertifiedAircraftModelNames() {
    }

    public CertifiedAircraftModelNames(final List<String> modelNames) {

        if (modelNames == null || modelNames.isEmpty()) {
            throw new IllegalArgumentException(
                    "At least one certified aircraft model is required"
            );
        }

        final List<String> cleaned = new ArrayList<>();

        for (int i = 0; i < modelNames.size(); i++) {

            final String model = modelNames.get(i);

            if (model == null) {
                throw new IllegalArgumentException(
                        "Aircraft model name cannot be null"
                );
            }

            final String normalized = model.trim();

            if (normalized.isBlank()) {
                throw new IllegalArgumentException(
                        "Aircraft model name cannot be blank"
                );
            }

            if (cleaned.contains(normalized)) {
                throw new IllegalArgumentException(
                        "Duplicate aircraft model is not allowed: " + normalized
                );
            }

            cleaned.add(normalized);
        }

        this.modelNames = List.copyOf(cleaned);
    }

    public List<String> modelNames() {
        return Collections.unmodifiableList(modelNames);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CertifiedAircraftModelNames that)) return false;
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