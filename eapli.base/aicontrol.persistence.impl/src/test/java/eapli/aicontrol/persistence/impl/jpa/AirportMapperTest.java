package eapli.aicontrol.persistence.impl.jpa;

import eapli.aicontrol.airportmanagement.domain.Airport;
import eapli.aicontrol.airportmanagement.domain.AirportCoordinates;
import eapli.aicontrol.persistence.impl.jpa.dto.AirportDTO;
import eapli.aicontrol.persistence.impl.jpa.mapper.AirportMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AirportMapperTest {

    @Test
    void mapsDomainToDtoAndBack() {
        final Airport domain = new Airport(
                "Porto Airport",
                "Porto",
                "OPO",
                "LPPR",
                new AirportCoordinates(41.2, -8.6),
                69,
                "ACA1",
                "PT");

        final AirportDTO dto = AirportMapper.toDto(domain);
        final Airport roundTrip = AirportMapper.toDomain(dto);

        assertEquals(domain.name(), roundTrip.name());
        assertEquals(domain.town(), roundTrip.town());
        assertEquals(domain.iataCode(), roundTrip.iataCode());
        assertEquals(domain.icaoCode(), roundTrip.icaoCode());
        assertEquals(domain.coordinates().latitude(), roundTrip.coordinates().latitude());
        assertEquals(domain.coordinates().longitude(), roundTrip.coordinates().longitude());
        assertEquals(domain.altitude(), roundTrip.altitude());
        assertEquals(domain.airControlAreaId(), roundTrip.airControlAreaId());
        assertEquals(domain.countryId(), roundTrip.countryId());
    }
}
