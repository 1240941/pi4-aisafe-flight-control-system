package eapli.aicontrol.reporting.domain;

public final class FlightExecutionStatus {

    private final int flightNumber;
    private final String route;
    private final String status;

    public FlightExecutionStatus(
            final int flightNumber,
            final String route,
            final String status) {

        this.flightNumber = flightNumber;
        this.route = route;
        this.status = status;
    }

    public int flightNumber() {
        return flightNumber;
    }

    public String route() {
        return route;
    }

    public String status() {
        return status;
    }
}