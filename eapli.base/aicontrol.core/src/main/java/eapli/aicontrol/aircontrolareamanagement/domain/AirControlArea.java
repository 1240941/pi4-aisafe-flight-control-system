package eapli.aicontrol.aircontrolareamanagement.domain;

import eapli.aicontrol.airportmanagement.domain.AirportCoordinates;
import jakarta.persistence.Entity;
import jakarta.persistence.Embedded;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "AIR_CONTROL_AREA")
public class AirControlArea {
    @Id
    private String areaCode;
    @Embedded
    private RectangularExtent geographicExtent;
    private double minFuelAtArrival;

    protected AirControlArea() {
        // for ORM
    }

    public AirControlArea(final String areaCode, final RectangularExtent geographicExtent, final double minFuelAtArrival) {
        this.areaCode = normalizeRequired(areaCode, "areaCode");
        if (geographicExtent == null) {
            throw new IllegalArgumentException("geographicExtent must not be null");
        }
        this.geographicExtent = geographicExtent;
        this.minFuelAtArrival = minFuelAtArrival;
        validate();
    }

    public AirControlArea(final String areaCode,
                          final double southWestLatitude, final double southWestLongitude,
                          final double northEastLatitude, final double northEastLongitude,
                          final double minFuelAtArrival) {
        this(areaCode, new RectangularExtent(
                new GeoCoordinates(southWestLatitude, southWestLongitude),
                new GeoCoordinates(northEastLatitude, northEastLongitude)), minFuelAtArrival);
    }

    public AirControlArea(final String areaCode,
                          final double southWestLatitude, final double southWestLongitude,
                          final double northEastLatitude, final double northEastLongitude) {
        this(areaCode, southWestLatitude, southWestLongitude, northEastLatitude, northEastLongitude, 0);
    }

    private static String normalizeRequired(final String value, final String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value.trim();
    }

    private void validate() {
        if (minFuelAtArrival < 0) {
            throw new IllegalArgumentException("minFuelAtArrival must be zero or positive");
        }
    }

    public String areaCode() {
        return areaCode;
    }

    public double minLatitude() {
        return geographicExtent.minLatitude();
    }

    public double maxLatitude() {
        return geographicExtent.maxLatitude();
    }

    public double minLongitude() {
        return geographicExtent.minLongitude();
    }

    public double maxLongitude() {
        return geographicExtent.maxLongitude();
    }

    public double minFuelAtArrival() {
        return minFuelAtArrival;
    }


    public boolean containsStrictly(final AirportCoordinates coordinates) {
        if (coordinates == null) {
            throw new IllegalArgumentException("coordinates must not be null");
        }
        return coordinates.latitude() > geographicExtent.minLatitude()
                && coordinates.latitude() < geographicExtent.maxLatitude()
                && coordinates.longitude() > geographicExtent.minLongitude()
                && coordinates.longitude() < geographicExtent.maxLongitude();
    }
}
