package eapli.aicontrol.flightplanmanagement.application;

import eapli.aicontrol.flightplanmanagement.domain.FlightPlan;
import eapli.aicontrol.flightplanmanagement.domain.PlanStatus;
import eapli.aicontrol.flightplanmanagement.domain.PlanTestStatus;
import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RegisterFlightPlanControllerTest {

    @Test
    void registerRequiresPilotRole() {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final RegisterFlightPlanService service = mock(RegisterFlightPlanService.class);
        final RegisterFlightPlanController controller = new RegisterFlightPlanController(authz, service);

        doThrow(new IllegalStateException("forbidden"))
                .when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.PILOT);

        assertThrows(IllegalStateException.class, () -> controller.registerFlightPlan(
                "AI101", "AI0801", "CS-ALS01", LocalDateTime.now(), 1000, "pilot@alsafe.com"));
        verify(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.PILOT);
    }

    @Test
    void registerDelegatesWhenAuthorized() {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final RegisterFlightPlanService service = mock(RegisterFlightPlanService.class);
        final RegisterFlightPlanController controller = new RegisterFlightPlanController(authz, service);

        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.PILOT);
        final LocalDateTime departure = LocalDateTime.of(2026, 6, 1, 12, 0);
        final FlightPlan expected = new FlightPlan(
                "AI0801", "AI101", "CS-ALS01", departure, 2000,
                "pilot@alsafe.com", PlanStatus.DRAFT, PlanTestStatus.NOT_TESTED);
        when(service.registerFlightPlan("AI101", "AI0801", "CS-ALS01", departure, 2000, "pilot@alsafe.com", null))
                .thenReturn(expected);

        final FlightPlan result = controller.registerFlightPlan(
                "AI101", "AI0801", "CS-ALS01", departure, 2000, "pilot@alsafe.com");

        assertEquals(expected, result);
        verify(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.PILOT);
    }
}
