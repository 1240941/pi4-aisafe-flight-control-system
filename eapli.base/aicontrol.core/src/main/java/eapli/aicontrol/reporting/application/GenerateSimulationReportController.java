package eapli.aicontrol.reporting.application;

import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Objects;

@UseCaseController
public class GenerateSimulationReportController {

    private final AuthorizationService authz;
    private final GenerateSimulationReportService service;

    public GenerateSimulationReportController() {
        this(
                AuthzRegistry.authorizationService(),
                new GenerateSimulationReportService());
    }


    public GenerateSimulationReportController(
            final AuthorizationService authz,
            final GenerateSimulationReportService service) {

        this.authz = Objects.requireNonNull(authz);
        this.service = Objects.requireNonNull(service);
    }

    public Path generateReport(
            final Path simulatorReport,
            final Path outputReport) throws IOException {

        authz.ensureAuthenticatedUserHasAnyOf(
                AiControlRoles.FLIGHT_CONTROL_OPERATOR);

        return service.generateReport(
                simulatorReport,
                outputReport);
    }
}