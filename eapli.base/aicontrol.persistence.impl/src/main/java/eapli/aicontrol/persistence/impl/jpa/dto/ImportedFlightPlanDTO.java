package eapli.aicontrol.persistence.impl.jpa.dto;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "FLIGHT_PLAN")
public class ImportedFlightPlanDTO {

    @Id
    @Column(name = "flight_id", nullable = false, length = 32)
    private String flightId;

    @Column(name = "flight_kind", nullable = false, length = 20)
    private String flightKind;

    @Column(name = "leg_count", nullable = false)
    private int legCount;

    @Column(name = "first_departure", nullable = false, length = 4)
    private String firstDeparture;

    @Column(name = "last_arrival", nullable = false, length = 4)
    private String lastArrival;

    @Column(name = "source_path", length = 512)
    private String sourcePath;

    protected ImportedFlightPlanDTO() {
        // JPA
    }

    public ImportedFlightPlanDTO(
            final String flightId,
            final String flightKind,
            final int legCount,
            final String firstDeparture,
            final String lastArrival,
            final String sourcePath) {
        this.flightId = flightId;
        this.flightKind = flightKind;
        this.legCount = legCount;
        this.firstDeparture = firstDeparture;
        this.lastArrival = lastArrival;
        this.sourcePath = sourcePath;
    }

    public String flightId() {
        return flightId;
    }

    public String flightKind() {
        return flightKind;
    }

    public int legCount() {
        return legCount;
    }

    public String firstDeparture() {
        return firstDeparture;
    }

    public String lastArrival() {
        return lastArrival;
    }

    public String sourcePath() {
        return sourcePath;
    }
}
