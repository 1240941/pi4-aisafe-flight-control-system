package eapli.aicontrol.persistence.impl.jpa;

import eapli.aicontrol.flightplanmanagement.domain.FlightPlan;
import eapli.aicontrol.flightplanmanagement.domain.PlanStatus;
import eapli.aicontrol.flightplanmanagement.domain.PlanTestStatus;
import eapli.aicontrol.persistence.impl.jpa.mapper.RegisteredFlightPlanMapper;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RegisteredFlightPlanMapperTest {

    @Test
    void roundTripPreservesFields() {
        final FlightPlan domain = new FlightPlan(
                "AI0801",
                "AI101",
                "CS-ALS01",
                LocalDateTime.of(2026, 6, 1, 14, 0),
                3500,
                "pilot@alsafe.com",
                PlanStatus.DRAFT,
                PlanTestStatus.NOT_TESTED);

        final FlightPlan roundTrip = RegisteredFlightPlanMapper.toDomain(RegisteredFlightPlanMapper.toDto(domain));

        assertEquals(domain.flightDesignator(), roundTrip.flightDesignator());
        assertEquals(domain.status(), roundTrip.status());
        assertEquals(domain.testStatus(), roundTrip.testStatus());
    }
}
