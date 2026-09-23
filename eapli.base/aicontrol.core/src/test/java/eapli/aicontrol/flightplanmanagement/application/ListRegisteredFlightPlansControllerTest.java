package eapli.aicontrol.flightplanmanagement.application;

import eapli.aicontrol.flightplanmanagement.domain.FlightPlan;
import eapli.aicontrol.flightplanmanagement.domain.ImportedFlightPlan;
import eapli.aicontrol.flightplanmanagement.domain.PlanStatus;
import eapli.aicontrol.flightplanmanagement.domain.PlanTestStatus;
import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ListRegisteredFlightPlansControllerTest {

    @Test
    void listRegisteredRequiresPilotRole() {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final ListRegisteredFlightPlansService service = mock(ListRegisteredFlightPlansService.class);
        final ListRegisteredFlightPlansController controller =
                new ListRegisteredFlightPlansController(authz, service);

        doThrow(new IllegalStateException("forbidden"))
                .when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.PILOT);

        assertThrows(IllegalStateException.class, controller::listRegistered);
        verify(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.PILOT);
    }

    @Test
    void listImportedRequiresPilotRole() {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final ListRegisteredFlightPlansService service = mock(ListRegisteredFlightPlansService.class);
        final ListRegisteredFlightPlansController controller =
                new ListRegisteredFlightPlansController(authz, service);

        doThrow(new IllegalStateException("forbidden"))
                .when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.PILOT);

        assertThrows(IllegalStateException.class, controller::listImported);
        verify(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.PILOT);
    }

    @Test
    void listRegisteredDelegatesWhenAuthorized() {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final ListRegisteredFlightPlansService service = mock(ListRegisteredFlightPlansService.class);
        final ListRegisteredFlightPlansController controller =
                new ListRegisteredFlightPlansController(authz, service);

        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.PILOT);
        final FlightPlan plan = new FlightPlan(
                "DEMO01", "AI101", "CS-AIS01",
                LocalDateTime.of(2026, 6, 15, 14, 0),
                4200.0, "pilot.testeus@aisafe.com",
                PlanStatus.DRAFT, PlanTestStatus.NOT_TESTED);
        when(service.listRegistered()).thenReturn(List.of(plan));

        final var result = controller.listRegistered();

        assertEquals(1, result.size());
        assertEquals("DEMO01", result.getFirst().flightDesignator());
        verify(service).listRegistered();
    }

    @Test
    void listImportedDelegatesWhenAuthorized() {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final ListRegisteredFlightPlansService service = mock(ListRegisteredFlightPlansService.class);
        final ListRegisteredFlightPlansController controller =
                new ListRegisteredFlightPlansController(authz, service);

        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.PILOT);
        final ImportedFlightPlan imported = new ImportedFlightPlan(
                "DEMO01", "regular", 1, "OPO", "MAD", Optional.of("plan.flight"));
        when(service.listImported()).thenReturn(List.of(imported));

        final var result = controller.listImported();

        assertEquals(1, result.size());
        assertEquals("DEMO01", result.getFirst().flightId());
        verify(service).listImported();
    }
}
