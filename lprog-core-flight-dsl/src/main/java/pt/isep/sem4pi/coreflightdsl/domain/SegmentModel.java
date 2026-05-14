package pt.isep.sem4pi.coreflightdsl.domain;

/** One JSON {@code Segments} entry: mode + start/end waypoints. */
public record SegmentModel(String mode, Waypoint from, Waypoint to) {
}
