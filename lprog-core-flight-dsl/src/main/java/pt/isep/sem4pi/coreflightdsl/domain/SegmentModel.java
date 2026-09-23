package pt.isep.sem4pi.coreflightdsl.domain;

import java.util.Optional;

/**
 * Segment in the Core Flight DSL (waypoints; optional corridor width and wind).
 */
public record SegmentModel(
        String mode,
        Waypoint from,
        Waypoint to,
        Optional<DimensionalValue> corridorWidth,
        Optional<Double> windDirectionDegrees,
        Optional<DimensionalValue> windSpeed) {

    public SegmentModel(final String mode, final Waypoint from, final Waypoint to) {
        this(mode, from, to, Optional.empty(), Optional.empty(), Optional.empty());
    }
}
