package eapli.aicontrol.aircontrolareamanagement.application;

import eapli.aicontrol.aircontrolareamanagement.domain.AirControlArea;
import eapli.aicontrol.aircontrolareamanagement.repositories.AirControlAreaRepository;

public class RegisterAirControlAreaService {

    private final AirControlAreaRepository repository;

    public RegisterAirControlAreaService(final AirControlAreaRepository repository) {
        this.repository = repository;
    }

    public AirControlArea registerAirControlArea(
            String areaCode,
            double minFuel,
            double minLat, double maxLat,
            double minLon, double maxLon) {

        if (areaCode == null || areaCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Area code cannot be blank");
        }

        if (repository.existsByAreaCode(areaCode)) {
            throw new IllegalArgumentException("AirControlArea already exists: " + areaCode);
        }

        AirControlArea area = new AirControlArea(areaCode, minLat, minLon, maxLat, maxLon, minFuel);
        return repository.save(area);
    }
}