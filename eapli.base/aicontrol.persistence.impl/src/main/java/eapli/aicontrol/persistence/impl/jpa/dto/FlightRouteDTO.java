package eapli.aicontrol.persistence.impl.jpa.dto;

import eapli.aicontrol.flightroutemanagement.domain.RouteStatus;
import jakarta.persistence.Column;

import java.time.LocalDate;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "FLIGHT_ROUTE")
public class FlightRouteDTO {

    @Id
    @Column(name = "route_name", nullable = false, length = 8)
    private String routeName;

    @Column(name = "company_name", nullable = false, length = 120)
    private String companyName;

    @Column(name = "departure_iata", nullable = false, length = 3)
    private String departureIata;

    @Column(name = "departure_icao", nullable = false, length = 4)
    private String departureIcao;

    @Column(name = "arrival_iata", nullable = false, length = 3)
    private String arrivalIata;

    @Column(name = "arrival_icao", nullable = false, length = 4)
    private String arrivalIcao;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private RouteStatus status;

    @Column(name = "deactivation_effective_date")
    private LocalDate deactivationEffectiveDate;

    protected FlightRouteDTO() {
        // JPA
    }

    public FlightRouteDTO(
            final String routeName,
            final String companyName,
            final String departureIata,
            final String departureIcao,
            final String arrivalIata,
            final String arrivalIcao,
            final RouteStatus status) {
        this(routeName, companyName, departureIata, departureIcao, arrivalIata, arrivalIcao, status, null);
    }

    public FlightRouteDTO(
            final String routeName,
            final String companyName,
            final String departureIata,
            final String departureIcao,
            final String arrivalIata,
            final String arrivalIcao,
            final RouteStatus status,
            final LocalDate deactivationEffectiveDate) {
        this.routeName = routeName;
        this.companyName = companyName;
        this.departureIata = departureIata;
        this.departureIcao = departureIcao;
        this.arrivalIata = arrivalIata;
        this.arrivalIcao = arrivalIcao;
        this.status = status;
        this.deactivationEffectiveDate = deactivationEffectiveDate;
    }

    public String routeName() {
        return routeName;
    }

    public String companyName() {
        return companyName;
    }

    public String departureIata() {
        return departureIata;
    }

    public String departureIcao() {
        return departureIcao;
    }

    public String arrivalIata() {
        return arrivalIata;
    }

    public String arrivalIcao() {
        return arrivalIcao;
    }

    public RouteStatus status() {
        return status;
    }

    public LocalDate deactivationEffectiveDate() {
        return deactivationEffectiveDate;
    }
}
