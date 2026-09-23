package eapli.aicontrol.flightroutemanagement.domain;

import eapli.aicontrol.airtransportcompanymanagement.domain.AirTransportCompanyName;
import eapli.aicontrol.usermanagement.domain.DomainClock;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

public class FlightRoute {

    private static final Pattern ROUTE_NAME_PATTERN = Pattern.compile("^[A-Z]{2}\\d{1,4}$");

    private RouteName routeName;
    private AirTransportCompanyName companyName;
    private RouteAirportCodes departureAirport;
    private RouteAirportCodes arrivalAirport;
    private RouteStatus status;
    private LocalDate deactivationEffectiveDate;

    protected FlightRoute() {
    }

    public FlightRoute(final String routeName, final String companyName,
                       final String departureIata, final String departureIcao,
                       final String arrivalIata, final String arrivalIcao) {
        this(routeName, companyName, departureIata, departureIcao, arrivalIata, arrivalIcao, RouteStatus.ACTIVE, null);
    }

    public FlightRoute(final String routeName, final String companyName,
                       final String departureIata, final String departureIcao,
                       final String arrivalIata, final String arrivalIcao,
                       final RouteStatus status) {
        this(routeName, companyName, departureIata, departureIcao, arrivalIata, arrivalIcao, status, null);
    }

    public FlightRoute(final String routeName, final String companyName,
                       final String departureIata, final String departureIcao,
                       final String arrivalIata, final String arrivalIcao,
                       final RouteStatus status, final LocalDate deactivationEffectiveDate) {
        this.routeName = new RouteName(routeName);
        this.companyName = new AirTransportCompanyName(companyName);
        this.departureAirport = new RouteAirportCodes(departureIata, departureIcao);
        this.arrivalAirport = new RouteAirportCodes(arrivalIata, arrivalIcao);
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.deactivationEffectiveDate = deactivationEffectiveDate;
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
        if (status == RouteStatus.DEACTIVATION_SCHEDULED && deactivationEffectiveDate == null) {
            throw new IllegalStateException("deactivation effective date is required when status is DEACTIVATION_SCHEDULED");
        }
    }

    public void scheduleDeactivation(final LocalDate effectiveFrom) {
        if (effectiveFrom == null) {
            throw new IllegalArgumentException("deactivation date is required");
        }
        if (!effectiveFrom.isAfter(DomainClock.today())) {
            throw new IllegalArgumentException("deactivation date must be in the future");
        }
        if (status != RouteStatus.ACTIVE) {
            throw new IllegalArgumentException("only active routes can be scheduled for deactivation");
        }
        this.deactivationEffectiveDate = effectiveFrom;
        this.status = RouteStatus.DEACTIVATION_SCHEDULED;
    }

    public boolean isAvailableForDepartureOn(final LocalDate departureDate) {
        if (departureDate == null) {
            throw new IllegalArgumentException("departure date is required");
        }
        if (status == RouteStatus.SUSPENDED) {
            return false;
        }
        if (status == RouteStatus.DEACTIVATION_SCHEDULED) {
            return departureDate.isBefore(deactivationEffectiveDate);
        }
        return status == RouteStatus.ACTIVE;
    }

    public String routeName() { return routeName.name(); }
    public String companyName() { return companyName.name(); }
    public String departureIata() { return departureAirport.iataCode(); }
    public String departureIcao() { return departureAirport.icaoCode(); }
    public String arrivalIata() { return arrivalAirport.iataCode(); }
    public String arrivalIcao() { return arrivalAirport.icaoCode(); }
    public RouteStatus status() { return status; }
    public Optional<LocalDate> deactivationEffectiveDate() { return Optional.ofNullable(deactivationEffectiveDate); }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;
        if (!(o instanceof FlightRoute that)) return false;
        return Objects.equals(routeName, that.routeName);
    }

    @Override
    public int hashCode() { return Objects.hash(routeName); }
}
