package eapli.aicontrol.persistence.impl.inmemory;

import eapli.aicontrol.aircontrolareamanagement.domain.AirControlArea;
import eapli.aicontrol.aircontrolareamanagement.repositories.AirControlAreaRepository;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public class InMemoryAirControlAreaRepository implements AirControlAreaRepository {

    private final Map<String, AirControlArea> areasByCode = new LinkedHashMap<>();

    @Override
    public boolean existsByAreaCode(final String areaCode) {
        return areasByCode.containsKey(normalizeAreaCode(areaCode));
    }

    @Override
    public AirControlArea save(final AirControlArea airControlArea) {
        areasByCode.put(normalizeAreaCode(airControlArea.areaCode()), airControlArea);
        return airControlArea;
    }

    @Override
    public Iterable<AirControlArea> findAll() {
        return areasByCode.values().stream().toList();
    }

    @Override
    public Optional<AirControlArea> findByAreaCode(final String areaCode) {
        if (areaCode == null || areaCode.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(areasByCode.get(normalizeAreaCode(areaCode)));
    }

    private static String normalizeAreaCode(final String areaCode) {
        return areaCode.trim().toUpperCase(Locale.ROOT);
    }
}
