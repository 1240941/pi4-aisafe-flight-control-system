package eapli.aicontrol.flightplanmanagement.application;

import eapli.aicontrol.flightplanmanagement.domain.FlightPlan;
import eapli.aicontrol.flightplanmanagement.domain.PlanStatus;
import eapli.aicontrol.flightplanmanagement.domain.PlanTestStatus;
import eapli.aicontrol.flightroutemanagement.application.RemoteAccessAuditLog;
import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.aicontrol.usermanagement.domain.UserBuilderHelper;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.UserSession;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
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

class AddWeatherDataToFlightPlanControllerTest {

    @Test
    void addWeatherByReferenceRequiresPilotRole() {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final AddWeatherDataToFlightPlanService service = mock(AddWeatherDataToFlightPlanService.class);
        final RemoteAccessAuditLog auditLog = mock(RemoteAccessAuditLog.class);
        final AddWeatherDataToFlightPlanController controller =
                new AddWeatherDataToFlightPlanController(authz, service, auditLog);

        doThrow(new IllegalStateException("forbidden"))
                .when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.PILOT);

        assertThrows(IllegalStateException.class,
                () -> controller.addWeatherByReference("AI9001", 1L));
    }

    @Test
    void addWeatherInlineDelegatesWhenAuthorized() {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final AddWeatherDataToFlightPlanService service = mock(AddWeatherDataToFlightPlanService.class);
        final RemoteAccessAuditLog auditLog = mock(RemoteAccessAuditLog.class);
        final UserSession session = mock(UserSession.class);
        final SystemUser user = UserBuilderHelper.builder()
                .withUsername("pilot")
                .withPassword("Password1")
                .withName("Pi", "Lot")
                .withEmail("pilot@alsafe.com")
                .withRoles(AiControlRoles.PILOT)
                .build();

        when(authz.session()).thenReturn(Optional.of(session));
        when(session.authenticatedUser()).thenReturn(user);
        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.PILOT);

        final LocalDateTime at = LocalDateTime.of(2026, 6, 1, 10, 0);
        final FlightPlan saved = new FlightPlan(
                "AI9001", "AI101", "CS-ALS01", at, 100, "pilot@alsafe.com",
                PlanStatus.DRAFT, PlanTestStatus.NOT_TESTED, List.of(3L));
        when(service.addWeatherInline("AI9001", "PT_NORTH", at, 270, 5.0, "pilot@alsafe.com"))
                .thenReturn(saved);

        final AddWeatherDataToFlightPlanController controller =
                new AddWeatherDataToFlightPlanController(authz, service, auditLog);
        final FlightPlan result = controller.addWeatherInline("AI9001", "PT_NORTH", at, 270, 5.0);

        assertEquals(saved, result);
        verify(auditLog).logRemoteRequest("pilot@alsafe.com", "addWeatherDataToFlightPlan",
                "designator=AI9001, area=PT_NORTH, at=2026-06-01T10:00");
    }
}
