package eapli.aicontrol.flightroutemanagement.domain;

import java.io.Serializable;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Flight route aggregate (US073): named connection between two airports for one air transport company.
 */
public class FlightRoute implements Serializable {

    private static final Pattern ROUTE_NAME_PATTERN = Pattern.compile("^[A-Z]{2}\\d{1,4}$");

    private final String routeName;
    private final String companyName;
    private final String departureIata;
    private final String departureIcao;
    private final String arrivalIata;
    private final String arrivalIcao;
    private final RouteStatus status;

    public FlightRoute(final String routeName, final String companyName,
                       final String departureIata, final String departureIcao,
                       final String arrivalIata, final String arrivalIcao) {
        this.routeName = normalizeRouteName(routeName);
        this.companyName = normalizeRequired(companyName, "companyName");
        this.departureIata = normalizeAirportCode(departureIata, 3, "departureIata");
        this.departureIcao = normalizeAirportCode(departureIcao, 4, "departureIcao");
        this.arrivalIata = normalizeAirportCode(arrivalIata, 3, "arrivalIata");
        this.arrivalIcao = normalizeAirportCode(arrivalIcao, 4, "arrivalIcao");
        this.status = RouteStatus.ACTIVE;
        validate();
    }

    private static String normalizeRouteName(final String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("route name is required");
        }
        return value.trim().toUpperCase(Locale.ROOT);
    }

    private static String normalizeRequired(final String value, final String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value.trim();
    }

    private static String normalizeAirportCode(final String value, final int size, final String field) {
        final String normalized = normalizeRequired(value, field).toUpperCase(Locale.ROOT);
        if (normalized.length() != size) {
            throw new IllegalArgumentException(field + " must have " + size + " characters");
        }
        return normalized;
    }

    public void validate() {
        if (!ROUTE_NAME_PATTERN.matcher(routeName).matches()) {
            throw new IllegalArgumentException(
                    "route name must be 2 letters followed by 1 to 4 digits (e.g. TP123)");
        }
        final String expectedPrefix = CompanyInitials.fromCompanyName(companyName);
        if (!routeName.startsWith(expectedPrefix)) {
            throw new IllegalArgumentException(
                    "route name must start with company initials " + expectedPrefix);
        }
        if (departureIata.equals(arrivalIata) && departureIcao.equals(arrivalIcao)) {
            throw new IllegalArgumentException("departure and arrival airports must be different");
        }
        if (status == null) {
            throw new IllegalStateException("route status is required");
        }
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

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof FlightRoute that)) {
            return false;
        }
        return routeName.equals(that.routeName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(routeName);
    }
}
