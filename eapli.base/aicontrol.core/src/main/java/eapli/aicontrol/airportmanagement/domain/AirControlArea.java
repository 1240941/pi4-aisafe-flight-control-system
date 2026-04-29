package eapli.aicontrol.airportmanagement.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "AIR_CONTROL_AREA")
public class AirControlArea {
    @Id
    private String areaCode;
    private double minLatitude;
    private double maxLatitude;
    private double minLongitude;
    private double maxLongitude;

    protected AirControlArea() {
        // for ORM
    }

    public AirControlArea(final String areaCode, final double cornerOneLatitude, final double cornerOneLongitude,
                          final double cornerTwoLatitude, final double cornerTwoLongitude) {
        this.areaCode = normalizeRequired(areaCode, "areaCode");
        this.minLatitude = Math.min(cornerOneLatitude, cornerTwoLatitude);
        this.maxLatitude = Math.max(cornerOneLatitude, cornerTwoLatitude);
        this.minLongitude = Math.min(cornerOneLongitude, cornerTwoLongitude);
        this.maxLongitude = Math.max(cornerOneLongitude, cornerTwoLongitude);
        validate();
    }

    private static String normalizeRequired(final String value, final String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value.trim();
    }

    private void validate() {
        if (minLatitude == maxLatitude) {
            throw new IllegalArgumentException("latitude range must not be zero");
        }
        if (minLongitude == maxLongitude) {
            throw new IllegalArgumentException("longitude range must not be zero");
        }
        if (minLatitude < -90 || maxLatitude > 90) {
            throw new IllegalArgumentException("latitude range must be between -90 and 90");
        }
        if (minLongitude < -180 || maxLongitude > 180) {
            throw new IllegalArgumentException("longitude range must be between -180 and 180");
        }
    }

    public String areaCode() {
        return areaCode;
    }

    public double minLatitude() {
        return minLatitude;
    }

    public double maxLatitude() {
        return maxLatitude;
    }

    public double minLongitude() {
        return minLongitude;
    }

    public double maxLongitude() {
        return maxLongitude;
    }

    public boolean containsStrictly(final AirportCoordinates coordinates) {
        if (coordinates == null) {
            throw new IllegalArgumentException("coordinates must not be null");
        }
        return coordinates.latitude() > minLatitude
                && coordinates.latitude() < maxLatitude
                && coordinates.longitude() > minLongitude
                && coordinates.longitude() < maxLongitude;
    }
}
