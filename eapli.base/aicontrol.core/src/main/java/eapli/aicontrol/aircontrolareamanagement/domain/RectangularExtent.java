package eapli.aicontrol.aircontrolareamanagement.domain;

import java.util.Objects;

/**
 * Geographic bounding box defined by the south-west and north-east corners.
 *
 * <p>The two corners carry explicit semantic meaning:
 * the north-east corner must be strictly north (higher latitude) and east
 * (higher longitude) of the south-west corner. Inverted or coincident
 * corners are rejected at construction time so that operator mistakes
 * (e.g. typing latitude in the longitude field, or swapping corner order)
 * are surfaced immediately instead of producing a silently re-normalised
 * but semantically wrong area.
 */
public class RectangularExtent {

    private final GeoCoordinates southWest;
    private final GeoCoordinates northEast;

    public RectangularExtent(final GeoCoordinates southWest, final GeoCoordinates northEast) {
        if (southWest == null || northEast == null) {
            throw new IllegalArgumentException("Corners must not be null");
        }
        if (northEast.latitude() <= southWest.latitude()) {
            throw new IllegalArgumentException(
                    "north-east corner must be strictly north of south-west corner "
                            + "(northEast.latitude > southWest.latitude); got SW="
                            + southWest + ", NE=" + northEast);
        }
        if (northEast.longitude() <= southWest.longitude()) {
            throw new IllegalArgumentException(
                    "north-east corner must be strictly east of south-west corner "
                            + "(northEast.longitude > southWest.longitude); got SW="
                            + southWest + ", NE=" + northEast);
        }

        this.southWest = southWest;
        this.northEast = northEast;
    }

    public GeoCoordinates southWest() {
        return southWest;
    }

    public GeoCoordinates northEast() {
        return northEast;
    }

    public double minLatitude() {
        return southWest.latitude();
    }

    public double maxLatitude() {
        return northEast.latitude();
    }

    public double minLongitude() {
        return southWest.longitude();
    }

    public double maxLongitude() {
        return northEast.longitude();
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;
        if (!(o instanceof RectangularExtent that)) return false;
        return southWest.equals(that.southWest) && northEast.equals(that.northEast);
    }

    @Override
    public int hashCode() {
        return Objects.hash(southWest, northEast);
    }

    @Override
    public String toString() {
        return "RectangularExtent{SW=" + southWest + ", NE=" + northEast + "}";
    }
}
