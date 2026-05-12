package pt.isep.sem4pi.coreflightdsl.domain;

public record SegmentModel(
        Waypoint from,
        Waypoint to,
        DimensionalValue corridorWidth,
        double windDirectionDegrees,
        DimensionalValue windSpeed) {
}
