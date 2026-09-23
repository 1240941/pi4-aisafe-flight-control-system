package eapli.aicontrol.persistence.impl.jpa.mapper;

import eapli.aicontrol.aircontrolareamanagement.domain.AirControlArea;
import eapli.aicontrol.persistence.impl.jpa.dto.AirControlAreaDTO;

public final class AirControlAreaMapper {

    private AirControlAreaMapper() {
    }

    public static AirControlArea toDomain(final AirControlAreaDTO dto) {
        if (dto == null) {
            return null;
        }
        return new AirControlArea(
                dto.areaCode(),
                dto.southWestLatitude(),
                dto.southWestLongitude(),
                dto.northEastLatitude(),
                dto.northEastLongitude(),
                dto.minFuelAtArrival());
    }

    public static AirControlAreaDTO toDto(final AirControlArea area) {
        if (area == null) {
            return null;
        }
        return new AirControlAreaDTO(
                area.areaCode(),
                area.minFuelAtArrival(),
                area.minLatitude(),
                area.minLongitude(),
                area.maxLatitude(),
                area.maxLongitude());
    }
}
