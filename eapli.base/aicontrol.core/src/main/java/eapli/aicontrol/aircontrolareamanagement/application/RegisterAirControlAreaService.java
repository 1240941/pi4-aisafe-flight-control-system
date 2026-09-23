package eapli.aicontrol.aircontrolareamanagement.application;

import eapli.aicontrol.aircontrolareamanagement.domain.AirControlArea;
import eapli.aicontrol.aircontrolareamanagement.repositories.AirControlAreaRepository;

public class RegisterAirControlAreaService {

    private final AirControlAreaRepository repository;

    public RegisterAirControlAreaService(final AirControlAreaRepository repository) {
        this.repository = repository;
    }

    /**
     * Registers a new air control area defined by its south-west and north-east corners.
     *
     * <p>The two corners carry explicit semantic meaning: the north-east corner must be
     * strictly north and east of the south-west corner. This is validated in
     * {@link eapli.aicontrol.aircontrolareamanagement.domain.RectangularExtent}.
     */
    public AirControlArea registerAirControlArea(
            final String areaCode,
            final double minFuel,
            final double southWestLatitude, final double southWestLongitude,
            final double northEastLatitude, final double northEastLongitude) {

        if (areaCode == null || areaCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Area code cannot be blank");
        }

        if (repository.existsByAreaCode(areaCode)) {
            throw new IllegalArgumentException("AirControlArea already exists: " + areaCode);
        }

        final AirControlArea area = new AirControlArea(
                areaCode,
                southWestLatitude, southWestLongitude,
                northEastLatitude, northEastLongitude,
                minFuel);
        return repository.save(area);
    }
}
