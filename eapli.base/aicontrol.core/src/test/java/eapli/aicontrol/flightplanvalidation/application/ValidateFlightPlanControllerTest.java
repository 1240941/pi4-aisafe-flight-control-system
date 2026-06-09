package eapli.aicontrol.flightplanvalidation.application;

import eapli.aicontrol.flightplanvalidation.domain.FlightPlanValidationReport;
import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.aicontrol.usermanagement.domain.UserBuilderHelper;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.UserSession;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ValidateFlightPlanControllerTest {

    @Test
    void validateRequiresPilotRole() {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final ValidateFlightPlanService service = mock(ValidateFlightPlanService.class);
        final ValidateFlightPlanController controller = new ValidateFlightPlanController(authz, service);

        doThrow(new IllegalStateException("forbidden"))
                .when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.PILOT);

        assertThrows(IllegalStateException.class, () -> controller.validateFlightPlan("AI0801"));
        verify(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.PILOT);
    }

    @Test
    void validateDelegatesWhenAuthorized() {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final ValidateFlightPlanService service = mock(ValidateFlightPlanService.class);
        final ValidateFlightPlanController controller = new ValidateFlightPlanController(authz, service);
        final UserSession session = mock(UserSession.class);
        final SystemUser user = UserBuilderHelper.builder()
                .withUsername("pilot")
                .withPassword("Password1")
                .withName("Test", "Pilot")
                .withEmail("pilot@alsafe.com")
                .withRoles(AiControlRoles.PILOT)
                .build();

        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.PILOT);
        when(authz.session()).thenReturn(Optional.of(session));
        when(session.authenticatedUser()).thenReturn(user);

        final FlightPlanValidationReport expected = new FlightPlanValidationReport(
                false, "AI0801", Instant.now(), Optional.empty(), List.of(), Optional.empty());
        when(service.validate("AI0801", "pilot@alsafe.com")).thenReturn(expected);

        final FlightPlanValidationReport result = controller.validateFlightPlan("AI0801");
        assertEquals(expected, result);
    }
}
