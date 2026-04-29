package eapli.aicontrol.airportmanagement.repositories;

import eapli.aicontrol.airportmanagement.domain.AirControlArea;

import java.util.Optional;

public interface AirControlAreaRepository {
    Optional<AirControlArea> findByAreaCode(String areaCode);

    AirControlArea save(AirControlArea area);

    Iterable<AirControlArea> findAll();
}
