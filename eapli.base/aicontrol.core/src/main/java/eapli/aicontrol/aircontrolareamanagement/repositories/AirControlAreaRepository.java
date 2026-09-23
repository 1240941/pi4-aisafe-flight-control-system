package eapli.aicontrol.aircontrolareamanagement.repositories;

import eapli.aicontrol.aircontrolareamanagement.domain.AirControlArea;

import java.util.Optional;

public interface AirControlAreaRepository {

    boolean existsByAreaCode(String areaCode);

    AirControlArea save(AirControlArea airControlArea);

    Iterable<AirControlArea> findAll();

    Optional<AirControlArea> findByAreaCode(String areaCode);
}