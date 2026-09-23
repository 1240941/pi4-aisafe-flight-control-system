package eapli.aicontrol.reporting.application;

import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class GenerateSimulationReportControllerTest {

    @Test
    void generateDelegatesWhenAuthorized() throws Exception {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final GenerateSimulationReportService service = mock(GenerateSimulationReportService.class);

        final Path input = Path.of("sim-report.xml");
        final Path output = Path.of("out-report.xml");
        final Path expected = Path.of("generated-report.xml");

        doNothing().when(authz)
                .ensureAuthenticatedUserHasAnyOf(AiControlRoles.FLIGHT_CONTROL_OPERATOR);

        when(service.generateReport(input, output)).thenReturn(expected);

        final GenerateSimulationReportController controller =
                new GenerateSimulationReportController(authz, service);

        final Path result = controller.generateReport(input, output);

        assertEquals(expected, result);

        verify(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.FLIGHT_CONTROL_OPERATOR);
        verify(service).generateReport(input, output);
    }

    @Test
    void generateFailsWhenNotAuthorized() throws Exception {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final GenerateSimulationReportService service = mock(GenerateSimulationReportService.class);

        doThrow(new IllegalStateException("forbidden"))
                .when(authz)
                .ensureAuthenticatedUserHasAnyOf(AiControlRoles.FLIGHT_CONTROL_OPERATOR);

        final GenerateSimulationReportController controller =
                new GenerateSimulationReportController(authz, service);

        assertThrows(IllegalStateException.class,
                () -> controller.generateReport(Path.of("in.xml"), Path.of("out.xml")));

        verify(service, never()).generateReport(any(), any());
    }

    @Test
    void generateFailsWhenServiceThrowsIOException() throws Exception {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final GenerateSimulationReportService service = mock(GenerateSimulationReportService.class);

        doNothing().when(authz)
                .ensureAuthenticatedUserHasAnyOf(AiControlRoles.FLIGHT_CONTROL_OPERATOR);

        when(service.generateReport(any(), any()))
                .thenThrow(new java.io.IOException("IO error"));

        final GenerateSimulationReportController controller =
                new GenerateSimulationReportController(authz, service);

        assertThrows(java.io.IOException.class,
                () -> controller.generateReport(Path.of("in.xml"), Path.of("out.xml")));
    }

    @Test
    void constructorRejectsNullDependencies() {
        assertThrows(NullPointerException.class,
                () -> new GenerateSimulationReportController(
                        null,
                        mock(GenerateSimulationReportService.class)));

        assertThrows(NullPointerException.class,
                () -> new GenerateSimulationReportController(
                        mock(AuthorizationService.class),
                        null));
    }
}