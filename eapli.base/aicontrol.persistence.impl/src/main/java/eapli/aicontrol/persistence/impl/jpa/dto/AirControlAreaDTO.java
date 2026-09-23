package eapli.aicontrol.persistence.impl.jpa.dto;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "AIR_CONTROL_AREA")
public class AirControlAreaDTO {

    @Id
    @Column(name = "area_code", nullable = false, length = 32)
    private String areaCode;

    @Column(name = "min_fuel", nullable = false)
    private double minFuelAtArrival;

    @Column(name = "south_west_latitude", nullable = false)
    private double southWestLatitude;

    @Column(name = "south_west_longitude", nullable = false)
    private double southWestLongitude;

    @Column(name = "north_east_latitude", nullable = false)
    private double northEastLatitude;

    @Column(name = "north_east_longitude", nullable = false)
    private double northEastLongitude;

    protected AirControlAreaDTO() {
        // JPA
    }

    public AirControlAreaDTO(
            final String areaCode,
            final double minFuelAtArrival,
            final double southWestLatitude,
            final double southWestLongitude,
            final double northEastLatitude,
            final double northEastLongitude) {
        this.areaCode = areaCode;
        this.minFuelAtArrival = minFuelAtArrival;
        this.southWestLatitude = southWestLatitude;
        this.southWestLongitude = southWestLongitude;
        this.northEastLatitude = northEastLatitude;
        this.northEastLongitude = northEastLongitude;
    }

    public String areaCode() {
        return areaCode;
    }

    public double minFuelAtArrival() {
        return minFuelAtArrival;
    }

    public double southWestLatitude() {
        return southWestLatitude;
    }

    public double southWestLongitude() {
        return southWestLongitude;
    }

    public double northEastLatitude() {
        return northEastLatitude;
    }

    public double northEastLongitude() {
        return northEastLongitude;
    }
}
