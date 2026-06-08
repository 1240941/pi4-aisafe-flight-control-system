package eapli.aicontrol.persistence.impl.jpa.dto;

import eapli.aicontrol.flightplanmanagement.domain.PlanStatus;
import eapli.aicontrol.flightplanmanagement.domain.PlanTestStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "REGISTERED_FLIGHT_PLAN")
public class RegisteredFlightPlanDTO {

    @Id
    @Column(name = "flight_designator", nullable = false, length = 32)
    private String flightDesignator;

    @Column(name = "route_name", nullable = false, length = 64)
    private String routeName;

    @Column(name = "aircraft_registration", nullable = false, length = 32)
    private String aircraftRegistration;

    @Column(name = "departure_date_time", nullable = false)
    private LocalDateTime departureDateTime;

    @Column(name = "fuel_load", nullable = false)
    private double fuelLoad;

    @Column(name = "pilot_email", nullable = false, length = 255)
    private String pilotEmail;

    @Column(name = "dsl_content", columnDefinition = "TEXT")
    private String dslContent;

    @Enumerated(EnumType.STRING)
    @Column(name = "plan_status", nullable = false, length = 32)
    private PlanStatus planStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "plan_test_status", nullable = false, length = 32)
    private PlanTestStatus planTestStatus;

    protected RegisteredFlightPlanDTO() {
        // JPA
    }

    public RegisteredFlightPlanDTO(
            final String flightDesignator,
            final String routeName,
            final String aircraftRegistration,
            final LocalDateTime departureDateTime,
            final double fuelLoad,
            final String pilotEmail,
            final String dslContent,
            final PlanStatus planStatus,
            final PlanTestStatus planTestStatus) {
        this.flightDesignator = flightDesignator;
        this.routeName = routeName;
        this.aircraftRegistration = aircraftRegistration;
        this.departureDateTime = departureDateTime;
        this.fuelLoad = fuelLoad;
        this.pilotEmail = pilotEmail;
        this.dslContent = dslContent;
        this.planStatus = planStatus;
        this.planTestStatus = planTestStatus;
    }

    public String flightDesignator() {
        return flightDesignator;
    }

    public String routeName() {
        return routeName;
    }

    public String aircraftRegistration() {
        return aircraftRegistration;
    }

    public LocalDateTime departureDateTime() {
        return departureDateTime;
    }

    public double fuelLoad() {
        return fuelLoad;
    }

    public String pilotEmail() {
        return pilotEmail;
    }

    public String dslContent() {
        return dslContent;
    }

    public PlanStatus planStatus() {
        return planStatus;
    }

    public PlanTestStatus planTestStatus() {
        return planTestStatus;
    }
}
