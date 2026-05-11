package eapli.aicontrol.aircontrolareamanagement.domain;

import java.util.Objects;

public class RectangularExtent {
    private final GeoCoordinates cornerOne;
    private final GeoCoordinates cornerTwo;

    public RectangularExtent(GeoCoordinates cornerOne, GeoCoordinates cornerTwo) {
        if (cornerOne == null || cornerTwo == null) {
            throw new IllegalArgumentException("Corners must not be null");
        }
        if (cornerOne.latitude() == cornerTwo.latitude()) {
            throw new IllegalArgumentException("Latitude range must not be zero");
        }
        if (cornerOne.longitude() == cornerTwo.longitude()) {
            throw new IllegalArgumentException("Longitude range must not be zero");
        }

        this.cornerOne = cornerOne;
        this.cornerTwo = cornerTwo;
    }

    public double minLatitude() {
        return Math.min(cornerOne.latitude(), cornerTwo.latitude());
    }

    public double maxLatitude() {
        return Math.max(cornerOne.latitude(), cornerTwo.latitude());
    }

    public double minLongitude() {
        return Math.min(cornerOne.longitude(), cornerTwo.longitude());
    }

    public double maxLongitude() {
        return Math.max(cornerOne.longitude(), cornerTwo.longitude());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RectangularExtent)) return false;
        RectangularExtent that = (RectangularExtent) o;
        return cornerOne.equals(that.cornerOne) && cornerTwo.equals(that.cornerTwo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(cornerOne, cornerTwo);
    }

    @Override
    public String toString() {
        return "RectangularExtent{" + cornerOne + " - " + cornerTwo + "}";
    }
}