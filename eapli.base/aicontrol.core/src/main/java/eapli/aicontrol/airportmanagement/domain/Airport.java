package eapli.aicontrol.airportmanagement.domain;

import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "AIRPORT", uniqueConstraints = {
        @UniqueConstraint(columnNames = "iataCode"),
        @UniqueConstraint(columnNames = "icaoCode")
})
public class Airport {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    private String name;
    private String town;
    private String iataCode;
    private String icaoCode;
    @Embedded
    private AirportCoordinates coordinates;
    private double altitude;
    private String airControlAreaId;
    private String countryId;

    protected Airport() {
        // for ORM
    }

    public Airport(final String name, final String town, final String iataCode, final String icaoCode,
                   final AirportCoordinates coordinates, final double altitude,
                   final String airControlAreaId, final String countryId) {
        this.name = normalizeRequired(name, "name");
        this.town = normalizeRequired(town, "town");
        this.iataCode = normalizeCode(iataCode, 3, "iataCode");
        this.icaoCode = normalizeCode(icaoCode, 4, "icaoCode");
        if (coordinates == null) {
            throw new IllegalArgumentException("coordinates must not be null");
        }
        this.coordinates = coordinates;
        this.altitude = altitude;
        this.airControlAreaId = normalizeRequired(airControlAreaId, "airControlAreaId");
        this.countryId = normalizeRequired(countryId, "countryId");
        validate();
    }

    public Airport(final String name, final String town, final String iataCode, final String icaoCode,
                   final AirportCoordinates coordinates, final double altitude,
                   final String airControlAreaId) {
        this(name, town, iataCode, icaoCode, coordinates, altitude, airControlAreaId, "N/A");
    }

    private static String normalizeRequired(final String value, final String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value.trim();
    }

    private static String normalizeCode(final String value, final int size, final String field) {
        final String normalized = normalizeRequired(value, field).toUpperCase();
        if (normalized.length() != size) {
            throw new IllegalArgumentException(field + " must have " + size + " characters");
        }
        return normalized;
    }

    private void validate() {
        if (altitude < 0) {
            throw new IllegalArgumentException("altitude must be zero or positive");
        }
    }

    public String iataCode() {
        return iataCode;
    }

    public String name() {
        return name;
    }

    public String town() {
        return town;
    }

    public String icaoCode() {
        return icaoCode;
    }

    public AirportCoordinates coordinates() {
        return coordinates;
    }

    public double elevationInMeters() {
        return altitude;
    }

    public double altitude() {
        return altitude;
    }

    public String airControlAreaId() {
        return airControlAreaId;
    }

    public String countryId() {
        return countryId;
    }
}
