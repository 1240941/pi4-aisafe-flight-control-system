package eapli.aicontrol.airportmanagement.domain;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Embedded;

@Embeddable
public class RectangularExtent {
    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "latitude", column = @Column(name = "corner_one_latitude")),
            @AttributeOverride(name = "longitude", column = @Column(name = "corner_one_longitude"))
    })
    private GeoCoordinates cornerOne;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "latitude", column = @Column(name = "corner_two_latitude")),
            @AttributeOverride(name = "longitude", column = @Column(name = "corner_two_longitude"))
    })
    private GeoCoordinates cornerTwo;

    protected RectangularExtent() {
        // for ORM
    }

    public RectangularExtent(final GeoCoordinates cornerOne, final GeoCoordinates cornerTwo) {
        if (cornerOne == null || cornerTwo == null) {
            throw new IllegalArgumentException("corners must not be null");
        }
        this.cornerOne = cornerOne;
        this.cornerTwo = cornerTwo;
        validate();
    }

    private void validate() {
        if (minLatitude() == maxLatitude()) {
            throw new IllegalArgumentException("latitude range must not be zero");
        }
        if (minLongitude() == maxLongitude()) {
            throw new IllegalArgumentException("longitude range must not be zero");
        }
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
}
