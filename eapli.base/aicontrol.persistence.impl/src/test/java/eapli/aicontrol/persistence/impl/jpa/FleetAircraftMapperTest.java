package eapli.aicontrol.persistence.impl.jpa;

import eapli.aicontrol.fleetmanagement.domain.FleetAircraft;
import eapli.aicontrol.fleetmanagement.domain.OperationalStatus;
import eapli.aicontrol.persistence.impl.jpa.dto.FleetAircraftDTO;
import eapli.aicontrol.persistence.impl.jpa.mapper.FleetAircraftMapper;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FleetAircraftMapperTest {

    @Test
    void mapsDomainToDtoAndBack() {
        final FleetAircraft domain = new FleetAircraft("CS-TST", "Tap Air", "A320neo", "Airbus", 180,
                LocalDate.of(2020, 1, 1), OperationalStatus.ACTIVE,
                "PT", "LEAP-1A", "CFM International", 168, 12, 0);

        final FleetAircraftDTO dto = FleetAircraftMapper.toDto(domain);
        final FleetAircraft roundTrip = FleetAircraftMapper.toDomain(dto, 180);

        assertEquals(domain.registration(), roundTrip.registration());
        assertEquals(domain.companyName(), roundTrip.companyName());
        assertEquals(180, roundTrip.maxPassengerSeats());
    }
}
