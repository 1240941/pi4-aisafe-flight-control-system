package eapli.aicontrol.persistence.impl.jpa;

import eapli.aicontrol.enginemodelmanagement.domain.EngineModel;
import eapli.aicontrol.enginemodelmanagement.domain.EngineType;
import eapli.aicontrol.persistence.impl.jpa.mapper.EngineModelMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EngineModelMapperTest {

    @Test
    void mapsDomainToDtoAndBack() {
        final EngineModel domain = new EngineModel("CFM56-7B", "CFM International", EngineType.TURBOFAN,
                121.4, "Jet A-1", 0.86);

        final var roundTrip = EngineModelMapper.toDomain(EngineModelMapper.toDto(domain));

        assertEquals(domain.name(), roundTrip.name());
        assertEquals(domain.manufacturerName(), roundTrip.manufacturerName());
        assertEquals(domain.type(), roundTrip.type());
        assertEquals(domain.power(), roundTrip.power());
        assertEquals(domain.fuel(), roundTrip.fuel());
        assertEquals(domain.efficiency(), roundTrip.efficiency());
    }
}
