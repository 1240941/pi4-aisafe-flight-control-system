package eapli.aicontrol.flightplanmanagement.application;

import eapli.aicontrol.flightplanmanagement.domain.FlightPlan;
import eapli.aicontrol.flightplanmanagement.domain.ImportedFlightPlan;
import eapli.aicontrol.flightplanmanagement.domain.PlanStatus;
import eapli.aicontrol.flightplanmanagement.domain.PlanTestStatus;
import eapli.aicontrol.flightplanmanagement.repositories.FlightPlanRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ListRegisteredFlightPlansServiceTest {

    private FlightPlanRepository repository;
    private ListRegisteredFlightPlansService service;

    @BeforeEach
    void setUp() {
        repository = mock(FlightPlanRepository.class);
        service = new ListRegisteredFlightPlansService(repository);
    }

    @Test
    void listsRegisteredAndImportedPlans() {
        final FlightPlan registered = new FlightPlan(
                "DEMO01", "AI101", "CS-AIS01",
                LocalDateTime.of(2026, 6, 15, 14, 0),
                4200.0, "pilot.testeus@aisafe.com",
                PlanStatus.DRAFT, PlanTestStatus.NOT_TESTED);
        final ImportedFlightPlan imported = new ImportedFlightPlan(
                "DEMO01", "regular", 1, "OPO", "MAD", Optional.of("plan.flight"));

        when(repository.findAllRegistered()).thenReturn(List.of(registered));
        when(repository.findAllImported()).thenReturn(List.of(imported));

        assertEquals(1, service.listRegistered().size());
        assertEquals("DEMO01", service.listRegistered().getFirst().flightDesignator());
        assertEquals(1, service.listImported().size());
        assertEquals("DEMO01", service.listImported().getFirst().flightId());
    }
}
