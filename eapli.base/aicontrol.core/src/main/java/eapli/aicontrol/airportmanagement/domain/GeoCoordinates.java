package eapli.aicontrol.airportmanagement.domain;

import jakarta.persistence.Embeddable;

@Embeddable
public class GeoCoordinates {
    private double latitude;
    private double longitude;

    protected GeoCoordinates() {
        // for ORM
    }

    public GeoCoordinates(final double latitude, final double longitude) {
        this.latitude = latitude;
        this.longitude = longitude;
        validate();
    }

    private void validate() {
        if (latitude < -90 || latitude > 90) {
            throw new IllegalArgumentException("latitude must be between -90 and 90");
        }
        if (longitude < -180 || longitude > 180) {
            throw new IllegalArgumentException("longitude must be between -180 and 180");
        }
    }

    public double latitude() {
        return latitude;
    }

    public double longitude() {
        return longitude;
    }
}
