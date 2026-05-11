package eapli.aicontrol.aircontrolareamanagement.domain;

import java.util.Objects;

public class GeoCoordinates {
    private final double latitude;
    private final double longitude;

    public GeoCoordinates(double latitude, double longitude) {
        if (latitude < -90 || latitude > 90) throw new IllegalArgumentException("Latitude out of bounds");
        if (longitude < -180 || longitude > 180) throw new IllegalArgumentException("Longitude out of bounds");

        this.latitude = (latitude == -0.0) ? 0.0 : latitude;
        this.longitude = (longitude == -0.0) ? 0.0 : longitude;
    }

    public double latitude() { return latitude; }
    public double longitude() { return longitude; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof GeoCoordinates)) return false;
        GeoCoordinates that = (GeoCoordinates) o;
        return Double.compare(that.latitude, latitude) == 0 &&
                Double.compare(that.longitude, longitude) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(latitude, longitude);
    }

    @Override
    public String toString() {
        return "(" + latitude + ", " + longitude + ")";
    }
}