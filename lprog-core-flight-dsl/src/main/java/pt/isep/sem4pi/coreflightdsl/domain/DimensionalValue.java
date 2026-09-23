package pt.isep.sem4pi.coreflightdsl.domain;

public record DimensionalValue(double value, String unit) {
    public DimensionalValue {
        if (unit == null || unit.isBlank()) {
            throw new IllegalArgumentException("unit must not be blank");
        }
    }
}
