package eapli.aicontrol.persistence.impl.jpa.dto;

import jakarta.persistence.Embeddable;

@Embeddable
public class AirportCoordinatesDTO {

    private double latitude;
    private double longitude;

    protected AirportCoordinatesDTO() {
        // JPA
    }

    public AirportCoordinatesDTO(final double latitude, final double longitude) {
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public double latitude() {
        return latitude;
    }

    public double longitude() {
        return longitude;
    }
}
