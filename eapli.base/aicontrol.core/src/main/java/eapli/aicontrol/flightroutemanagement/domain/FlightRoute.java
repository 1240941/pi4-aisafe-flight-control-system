package eapli.aicontrol.flightroutemanagement.domain;

import eapli.aicontrol.airtransportcompanymanagement.domain.AirTransportCompanyName;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Flight route aggregate (US073): named connection between two airports for one air transport company.
 */
@Entity
@Table(name = "FLIGHT_ROUTE")
public class FlightRoute {

    private static final Pattern ROUTE_NAME_PATTERN = Pattern.compile("^[A-Z]{2}\\d{1,4}$");

    @EmbeddedId
    private RouteName routeName;

    @Embedded
    @AttributeOverride(name = "name", column = @Column(name = "company_name", nullable = false, length = 120))
    private AirTransportCompanyName companyName;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "iataCode", column = @Column(name = "departure_iata", nullable = false, length = 3)),
            @AttributeOverride(name = "icaoCode", column = @Column(name = "departure_icao", nullable = false, length = 4))
    })
    private RouteAirportCodes departureAirport;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "iataCode", column = @Column(name = "arrival_iata", nullable = false, length = 3)),
            @AttributeOverride(name = "icaoCode", column = @Column(name = "arrival_icao", nullable = false, length = 4))
    })
    private RouteAirportCodes arrivalAirport;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private RouteStatus status;

    protected FlightRoute() {
        // for ORM
    }

    public FlightRoute(final String routeName, final String companyName,
                       final String departureIata, final String departureIcao,
                       final String arrivalIata, final String arrivalIcao) {
        this(routeName, companyName, departureIata, departureIcao, arrivalIata, arrivalIcao, RouteStatus.ACTIVE);
    }

    /**
     * Reconstitutes a persisted route (US080 / persistence). New routes from US073 use the 6-arg constructor.
     */
    public FlightRoute(final String routeName, final String companyName,
                       final String departureIata, final String departureIcao,
                       final String arrivalIata, final String arrivalIcao,
                       final RouteStatus status) {
        this.routeName = new RouteName(routeName);
        this.companyName = new AirTransportCompanyName(companyName);
        this.departureAirport = new RouteAirportCodes(departureIata, departureIcao);
        this.arrivalAirport = new RouteAirportCodes(arrivalIata, arrivalIcao);
        this.status = Objects.requireNonNull(status, "status must not be null");
        validate();
    }

    public void validate() {
        if (routeName == null || routeName.name() == null) {
            throw new IllegalStateException("route name is required");
        }
        if (!ROUTE_NAME_PATTERN.matcher(routeName.name()).matches()) {
            throw new IllegalArgumentException(
                    "route name must be 2 letters followed by 1 to 4 digits (e.g. TP123)");
        }
        if (companyName == null) {
            throw new IllegalArgumentException("companyName must not be null");
        }
        final String expectedPrefix = CompanyInitials.fromCompanyName(companyName.name());
        if (!routeName.name().startsWith(expectedPrefix)) {
            throw new IllegalArgumentException(
                    "route name must start with company initials " + expectedPrefix);
        }
        if (departureAirport != null && arrivalAirport != null
                && departureAirport.iataCode().equals(arrivalAirport.iataCode())
                && departureAirport.icaoCode().equals(arrivalAirport.icaoCode())) {
            throw new IllegalArgumentException("departure and arrival airports must be different");
        }
        if (status == null) {
            throw new IllegalStateException("route status is required");
        }
    }

    public String routeName() {
        return routeName.name();
    }

    public String companyName() {
        return companyName.name();
    }

    public String departureIata() {
        return departureAirport.iataCode();
    }

    public String departureIcao() {
        return departureAirport.icaoCode();
    }

    public String arrivalIata() {
        return arrivalAirport.iataCode();
    }

    public String arrivalIcao() {
        return arrivalAirport.icaoCode();
    }

    public RouteStatus status() {
        return status;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof FlightRoute that)) {
            return false;
        }
        return Objects.equals(routeName, that.routeName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(routeName);
    }
}
