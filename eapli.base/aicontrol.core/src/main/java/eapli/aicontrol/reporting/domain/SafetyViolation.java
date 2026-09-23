package eapli.aicontrol.reporting.domain;

public final class SafetyViolation {

    private final String type;
    private final double simulatedTimeSeconds;

    private final double latitudeA;
    private final double longitudeA;

    private final double latitudeB;
    private final double longitudeB;

    public SafetyViolation(
            final String type,
            final double simulatedTimeSeconds,
            final double latitudeA,
            final double longitudeA,
            final double latitudeB,
            final double longitudeB) {

        this.type = type;
        this.simulatedTimeSeconds = simulatedTimeSeconds;
        this.latitudeA = latitudeA;
        this.longitudeA = longitudeA;
        this.latitudeB = latitudeB;
        this.longitudeB = longitudeB;
    }

    public String type() {
        return type;
    }

    public double simulatedTimeSeconds() {
        return simulatedTimeSeconds;
    }

    public double latitudeA() {
        return latitudeA;
    }

    public double longitudeA() {
        return longitudeA;
    }

    public double latitudeB() {
        return latitudeB;
    }

    public double longitudeB() {
        return longitudeB;
    }
}