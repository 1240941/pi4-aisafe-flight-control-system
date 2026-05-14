package pt.isep.sem4pi.coreflightdsl.domain;

import java.util.List;
import java.util.Optional;

/**
 * In-memory representation built after successful ANTLR parse (JSON-aligned plan header + legs).
 */
public record FlightPlanModel(
        String flightId,
        FlightKind kind,
        Optional<String> routeDesignator,
        Optional<String> departureTimeRaw,
        List<LegModel> legs) {

    public FlightPlanModel {
        if (flightId == null || flightId.isBlank()) {
            throw new IllegalArgumentException("flightId required");
        }
        legs = List.copyOf(legs);
        if (legs.isEmpty()) {
            throw new IllegalArgumentException("at least one leg required");
        }
    }
}
