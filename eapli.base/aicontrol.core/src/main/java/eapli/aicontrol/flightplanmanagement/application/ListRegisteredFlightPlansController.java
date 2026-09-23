package eapli.aicontrol.flightplanmanagement.application;

import eapli.aicontrol.flightplanmanagement.domain.FlightPlan;
import eapli.aicontrol.flightplanmanagement.domain.ImportedFlightPlan;
import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.util.List;

@UseCaseController
public class ListRegisteredFlightPlansController {

    private final AuthorizationService authz;
    private final ListRegisteredFlightPlansService service;

    public ListRegisteredFlightPlansController() {
        this(
                AuthzRegistry.authorizationService(),
                new ListRegisteredFlightPlansService(FlightPlanRepositoryProvider.get()));
    }

    ListRegisteredFlightPlansController(
            final AuthorizationService authz,
            final ListRegisteredFlightPlansService service) {
        this.authz = authz;
        this.service = service;
    }

    public List<FlightPlan> listRegistered() {
        authz.ensureAuthenticatedUserHasAnyOf(AiControlRoles.PILOT);
        return service.listRegistered();
    }

    public List<ImportedFlightPlan> listImported() {
        authz.ensureAuthenticatedUserHasAnyOf(AiControlRoles.PILOT);
        return service.listImported();
    }
}
