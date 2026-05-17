package pt.isep.sem4pi.coreflightdsl.domain;

import java.util.Optional;

/**
 * Segment: JSON {@code Segments} entry (mode + waypoints) or US083 block segment (optional width/wind).
 */
public record SegmentModel(
        String mode,
        Waypoint from,
        Waypoint to,
        Optional<DimensionalValue> corridorWidth,
        Optional<Double> windDirectionDegrees,
        Optional<DimensionalValue> windSpeed) {

    /** US081 / JSON-shaped plans. */
    public SegmentModel(final String mode, final Waypoint from, final Waypoint to) {
        this(mode, from, to, Optional.empty(), Optional.empty(), Optional.empty());
    }
}
