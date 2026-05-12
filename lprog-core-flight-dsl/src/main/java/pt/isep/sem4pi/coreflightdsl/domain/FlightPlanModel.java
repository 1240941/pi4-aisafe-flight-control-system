package pt.isep.sem4pi.coreflightdsl.domain;

import java.util.List;

/**
 * In-memory representation built after successful ANTLR parse (§3.4.4.5).
 */
public record FlightPlanModel(String flightId, FlightKind kind, List<LegModel> legs) {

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
