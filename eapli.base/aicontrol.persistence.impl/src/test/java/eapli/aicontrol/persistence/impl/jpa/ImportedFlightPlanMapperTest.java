package eapli.aicontrol.persistence.impl.jpa;

import eapli.aicontrol.flightplanmanagement.domain.ImportedFlightPlan;
import eapli.aicontrol.persistence.impl.jpa.mapper.ImportedFlightPlanMapper;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ImportedFlightPlanMapperTest {

    @Test
    void roundTripPreservesFields() {
        final ImportedFlightPlan domain = new ImportedFlightPlan(
                "F001", "COMMERCIAL", 3, "LIS", "OPO", Optional.of("/tmp/plan.flight"));

        final ImportedFlightPlan roundTrip =
                ImportedFlightPlanMapper.toDomain(ImportedFlightPlanMapper.toDto(domain));

        assertEquals(domain.flightId(), roundTrip.flightId());
        assertEquals(domain.kind(), roundTrip.kind());
        assertEquals(domain.legCount(), roundTrip.legCount());
        assertEquals("/tmp/plan.flight", roundTrip.sourcePath().orElseThrow());
    }
}
