package eapli.aicontrol.persistence.impl.jpa;

import eapli.aicontrol.aircontrolareamanagement.domain.AirControlArea;
import eapli.aicontrol.persistence.impl.jpa.dto.AirControlAreaDTO;
import eapli.aicontrol.persistence.impl.jpa.mapper.AirControlAreaMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AirControlAreaMapperTest {

    @Test
    void mapsDomainToDtoAndBack() {
        final AirControlArea area = new AirControlArea(
                "ACA1",
                41.0,
                -9.0,
                43.0,
                -7.0,
                12.5);

        final AirControlAreaDTO dto = AirControlAreaMapper.toDto(area);
        final AirControlArea roundTrip = AirControlAreaMapper.toDomain(dto);

        assertEquals(area.areaCode(), roundTrip.areaCode());
        assertEquals(area.minLatitude(), roundTrip.minLatitude());
        assertEquals(area.minLongitude(), roundTrip.minLongitude());
        assertEquals(area.maxLatitude(), roundTrip.maxLatitude());
        assertEquals(area.maxLongitude(), roundTrip.maxLongitude());
        assertEquals(area.minFuelAtArrival(), roundTrip.minFuelAtArrival());
    }
}
