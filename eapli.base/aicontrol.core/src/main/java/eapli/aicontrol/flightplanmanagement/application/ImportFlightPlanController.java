package eapli.aicontrol.flightplanmanagement.application;

import eapli.aicontrol.flightplanmanagement.repositories.FlightPlanRepository;
import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import pt.isep.sem4pi.coreflightdsl.FlightPlanImportResult;

import java.io.IOException;
import java.nio.file.Path;

@UseCaseController
public class ImportFlightPlanController {

    private final AuthorizationService authz;
    private final ImportFlightPlanService service;

    /**
     * Default constructor used in production.
     */
    public ImportFlightPlanController() {
        this(
                AuthzRegistry.authorizationService(),
                FlightPlanRepositoryProvider.get()
        );
    }

    /**
     * Testable / injectable constructor for unit tests.
     */
    ImportFlightPlanController(final AuthorizationService authz,
                               final FlightPlanRepository repository) {
        this.authz = authz;
        this.service = new ImportFlightPlanService(repository);
    }

    /**
     * Imports a {@code .flight} file after US120 validation. Only successful imports are stored.
     */
    public FlightPlanImportResult importFromPath(final Path path) throws IOException {
        authz.ensureAuthenticatedUserHasAnyOf(AiControlRoles.PILOT);
        return service.importFromPath(path);
    }
}
