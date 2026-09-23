package pt.isep.sem4pi.coreflightdsl.domain;

/**
 * One row of the JSON {@code Climb} / {@code Descend} arrays: altitude, speed, rate (climb or descent).
 */
public record ProfileRow(DimensionalValue altitude, DimensionalValue speed, DimensionalValue rate) {
}
