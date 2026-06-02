package eapli.aicontrol.persistence.impl.jpa;

import eapli.aicontrol.aircraftmodelmanagement.domain.AircraftModel;
import eapli.aicontrol.aircraftmodelmanagement.domain.AircraftType;
import eapli.aicontrol.aircraftmodelmanagement.domain.CertifiedEngineReference;
import eapli.aicontrol.persistence.impl.jpa.mapper.AircraftModelMapper;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AircraftModelMapperTest {

    @Test
    void mapsDomainToDtoAndBack() {
        final AircraftModel domain = new AircraftModel("737-800", "Boeing", AircraftType.PASSENGER,
                189, 26_020, 5_765, 41_413, 79_015, 66_361,
                0.78, 0.03, 124.6, 12_500, 850,
                List.of(new CertifiedEngineReference("CFM56-7B", "CFM International")));

        final AircraftModel roundTrip = AircraftModelMapper.toDomain(AircraftModelMapper.toDto(domain));

        assertEquals(domain.modelName(), roundTrip.modelName());
        assertEquals(domain.manufacturerName(), roundTrip.manufacturerName());
        assertEquals(domain.type(), roundTrip.type());
        assertEquals(domain.maxPassengerSeats(), roundTrip.maxPassengerSeats());
        assertEquals(1, roundTrip.certifiedEngines().size());
        assertEquals("CFM56-7B", roundTrip.certifiedEngines().iterator().next().engineModelName());
    }
}
