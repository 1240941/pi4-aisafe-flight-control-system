package eapli.aicontrol.persistence.impl.jpa.dto;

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
public class AirportDTO {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    private String name;
    private String town;
    private String iataCode;
    private String icaoCode;

    @Embedded
    private AirportCoordinatesDTO coordinates;

    private double altitude;
    private String airControlAreaId;
    private String countryId;

    protected AirportDTO() {
        // JPA
    }

    public AirportDTO(
            final String name,
            final String town,
            final String iataCode,
            final String icaoCode,
            final AirportCoordinatesDTO coordinates,
            final double altitude,
            final String airControlAreaId,
            final String countryId) {
        this.name = name;
        this.town = town;
        this.iataCode = iataCode;
        this.icaoCode = icaoCode;
        this.coordinates = coordinates;
        this.altitude = altitude;
        this.airControlAreaId = airControlAreaId;
        this.countryId = countryId;
    }

    public Long id() {
        return id;
    }

    public String name() {
        return name;
    }

    public String town() {
        return town;
    }

    public String iataCode() {
        return iataCode;
    }

    public String icaoCode() {
        return icaoCode;
    }

    public AirportCoordinatesDTO coordinates() {
        return coordinates;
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
