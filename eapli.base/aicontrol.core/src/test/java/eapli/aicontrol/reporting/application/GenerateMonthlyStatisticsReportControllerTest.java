package eapli.aicontrol.reporting.application;

import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.aicontrol.usermanagement.domain.UserBuilderHelper;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.UserSession;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class GenerateMonthlyStatisticsReportControllerTest {

    @Test
    void generateDelegatesWhenAuthorizedWithSession() {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final GenerateMonthlyStatisticsReportService service = mock(GenerateMonthlyStatisticsReportService.class);
        final UserSession session = mock(UserSession.class);
        final var user = UserBuilderHelper.builder()
                .withUsername("fco")
                .withPassword("Password1")
                .withName("FCO", "LIS")
                .withEmail("fco.lis@aicontrol.local")
                .withRoles(AiControlRoles.FLIGHT_CONTROL_OPERATOR)
                .build();

        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.FLIGHT_CONTROL_OPERATOR);
        when(authz.session()).thenReturn(Optional.of(session));
        when(session.authenticatedUser()).thenReturn(user);
        when(service.generate("LIS-CTR", 2026, 6, "fco.lis@aicontrol.local"))
                .thenReturn("report-output");

        final GenerateMonthlyStatisticsReportController controller =
                new GenerateMonthlyStatisticsReportController(authz, service);

        assertEquals("report-output", controller.generate("LIS-CTR", 2026, 6));
        verify(service).generate("LIS-CTR", 2026, 6, "fco.lis@aicontrol.local");
    }

    @Test
    void generateFailsWhenNotAuthorized() {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final GenerateMonthlyStatisticsReportService service = mock(GenerateMonthlyStatisticsReportService.class);
        doThrow(new IllegalStateException("forbidden")).when(authz)
                .ensureAuthenticatedUserHasAnyOf(AiControlRoles.FLIGHT_CONTROL_OPERATOR);

        final GenerateMonthlyStatisticsReportController controller =
                new GenerateMonthlyStatisticsReportController(authz, service);

        assertThrows(IllegalStateException.class, () -> controller.generate("LIS-CTR", 2026, 6));
    }

    @Test
    void generateFailsWhenSessionMissing() {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final GenerateMonthlyStatisticsReportService service = mock(GenerateMonthlyStatisticsReportService.class);
        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.FLIGHT_CONTROL_OPERATOR);
        when(authz.session()).thenReturn(Optional.empty());

        final GenerateMonthlyStatisticsReportController controller =
                new GenerateMonthlyStatisticsReportController(authz, service);

        assertThrows(IllegalStateException.class, () -> controller.generate("LIS-CTR", 2026, 6));
    }

    @Test
    void constructorRejectsNullDependencies() {
        assertThrows(NullPointerException.class,
                () -> new GenerateMonthlyStatisticsReportController(null,
                        mock(GenerateMonthlyStatisticsReportService.class)));
        assertThrows(NullPointerException.class,
                () -> new GenerateMonthlyStatisticsReportController(mock(AuthorizationService.class), null));
    }
}
