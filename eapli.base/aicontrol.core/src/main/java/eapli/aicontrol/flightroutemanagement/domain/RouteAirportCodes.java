package eapli.aicontrol.flightroutemanagement.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Locale;
import java.util.Objects;

@Embeddable
public class RouteAirportCodes {

    @Column(length = 3, nullable = false)
    private String iataCode;

    @Column(length = 4, nullable = false)
    private String icaoCode;

    protected RouteAirportCodes() {
        // for ORM
    }

    public RouteAirportCodes(final String iataCode, final String icaoCode) {
        this.iataCode = normalizeAirportCode(iataCode, 3, "iataCode");
        this.icaoCode = normalizeAirportCode(icaoCode, 4, "icaoCode");
    }

    private static String normalizeAirportCode(final String value, final int size, final String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        final String normalized = value.trim().toUpperCase(Locale.ROOT);
        if (normalized.length() != size) {
            throw new IllegalArgumentException(field + " must have " + size + " characters");
        }
        return normalized;
    }

    public String iataCode() {
        return iataCode;
    }

    public String icaoCode() {
        return icaoCode;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof RouteAirportCodes that)) {
            return false;
        }
        return Objects.equals(iataCode, that.iataCode) && Objects.equals(icaoCode, that.icaoCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(iataCode, icaoCode);
    }
}
