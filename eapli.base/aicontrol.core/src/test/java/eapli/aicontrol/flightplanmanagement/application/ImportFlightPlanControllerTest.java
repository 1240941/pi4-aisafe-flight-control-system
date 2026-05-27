package eapli.aicontrol.flightplanmanagement.application;

import eapli.aicontrol.flightplanmanagement.repositories.FlightPlanRepository;
import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import org.junit.jupiter.api.Test;
import pt.isep.sem4pi.coreflightdsl.FlightPlanImportResult;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ImportFlightPlanControllerTest {

    @Test
    void importRequiresPilotRole() throws Exception {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final FlightPlanRepository repository = mock(FlightPlanRepository.class);
        final ImportFlightPlanController controller = new ImportFlightPlanController(authz, repository);

        doThrow(new IllegalStateException("forbidden"))
                .when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.PILOT);

        final Path file = Files.createTempFile("plan", ".flight");
        Files.writeString(file, minimalValidPlan());

        assertThrows(IllegalStateException.class, () -> controller.importFromPath(file));
        verify(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.PILOT);
    }

    @Test
    void importDelegatesWhenAuthorized() throws Exception {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final FlightPlanRepository repository = mock(FlightPlanRepository.class);
        final ImportFlightPlanController controller = new ImportFlightPlanController(authz, repository);

        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.PILOT);
        when(repository.knownFlightIds()).thenReturn(Set.of());

        final Path file = Files.createTempFile("plan", ".flight");
        Files.writeString(file, minimalValidPlan());

        final FlightPlanImportResult result = controller.importFromPath(file);
        assertTrue(result.ok(), () -> result.issues().toString());
        verify(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.PILOT);
    }

    private static String minimalValidPlan() {
        return """
                flight DEMO01 regular {
                  leg {
                    departure OPO
                    arrival MAD
                    route { from OPO to MAD }
                    segment {
                      from 41.2 -8.6 100 FT
                      to 40.5 -3.5 1000 FT
                      width 5 NM wind 270 15 KT
                    }
                    fuel { 4200 kg }
                  }
                }
                """;
    }
}
