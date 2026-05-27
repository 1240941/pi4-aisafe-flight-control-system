package eapli.aicontrol.flightplanmanagement.domain;

import pt.isep.sem4pi.coreflightdsl.domain.FlightPlanModel;
import pt.isep.sem4pi.coreflightdsl.domain.LegModel;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Application aggregate for a flight plan successfully imported from a Core Flight DSL file (US121).
 */
public final class ImportedFlightPlan {

    private final String flightId;
    private final String kind;
    private final int legCount;
    private final String firstDepartureAirport;
    private final String lastArrivalAirport;
    private final Optional<String> sourcePath;

    public ImportedFlightPlan(
            final String flightId,
            final String kind,
            final int legCount,
            final String firstDepartureAirport,
            final String lastArrivalAirport,
            final Optional<String> sourcePath) {

        this.flightId = normalizeRequired(flightId, "flightId");
        this.kind = normalizeRequired(kind, "kind");
        if (legCount <= 0) {
            throw new IllegalArgumentException("legCount must be positive");
        }
        this.legCount = legCount;
        this.firstDepartureAirport = normalizeRequired(firstDepartureAirport, "firstDepartureAirport");
        this.lastArrivalAirport = normalizeRequired(lastArrivalAirport, "lastArrivalAirport");
        this.sourcePath = sourcePath == null ? Optional.empty() : sourcePath;
    }

    public static ImportedFlightPlan fromModel(final FlightPlanModel model) {
        return fromModel(model, Optional.empty());
    }

    public static ImportedFlightPlan fromModel(final FlightPlanModel model, final Optional<String> sourcePath) {
        Objects.requireNonNull(model, "model must not be null");
        final List<LegModel> legs = model.legs();
        return new ImportedFlightPlan(
                model.flightId(),
                model.kind().name(),
                legs.size(),
                legs.getFirst().departureAirport(),
                legs.getLast().arrivalAirport(),
                sourcePath);
    }

    public String flightId() {
        return flightId;
    }

    public String kind() {
        return kind;
    }

    public int legCount() {
        return legCount;
    }

    public String firstDepartureAirport() {
        return firstDepartureAirport;
    }

    public String lastArrivalAirport() {
        return lastArrivalAirport;
    }

    public Optional<String> sourcePath() {
        return sourcePath;
    }

    private static String normalizeRequired(final String value, final String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value.trim();
    }
}
