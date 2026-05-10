package eapli.aicontrol.fleetmanagement.application;

import eapli.aicontrol.fleetmanagement.domain.FleetAircraft;
import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.aicontrol.usermanagement.repositories.DomainUserRepositoryProvider;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.util.List;

@UseCaseController
public class ListFleetController {

    private AuthorizationService authz = AuthzRegistry.authorizationService();
    private final ListFleetService service;

    public ListFleetController() {
        this(new ListFleetService(FleetAircraftRepositoryProvider.get(), DomainUserRepositoryProvider.get()));
    }

    ListFleetController(final AuthorizationService authz, final ListFleetService service) {
        this.authz = authz;
        this.service = service;
    }

    ListFleetController(final ListFleetService service) {
        this.service = service;
    }

    public List<FleetAircraft> listFleet() {
        authz.ensureAuthenticatedUserHasAnyOf(AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
        return service.listMyFleet(currentUserEmail());
    }

    public List<FleetAircraft> listFleetByModel(final String modelName) {
        authz.ensureAuthenticatedUserHasAnyOf(AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
        return service.listMyFleetByModel(currentUserEmail(), modelName);
    }

    public List<FleetAircraft> listFleetByMaker(final String manufacturerName) {
        authz.ensureAuthenticatedUserHasAnyOf(AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
        return service.listMyFleetByMaker(currentUserEmail(), manufacturerName);
    }

    public List<FleetAircraft> listFleetByCapacity(final int capacity) {
        authz.ensureAuthenticatedUserHasAnyOf(AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
        return service.listMyFleetByCapacity(currentUserEmail(), capacity);
    }

    public List<FleetAircraft> listFleetByAgeYears(final int ageYears) {
        authz.ensureAuthenticatedUserHasAnyOf(AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
        return service.listMyFleetByAgeYears(currentUserEmail(), ageYears);
    }

    private String currentUserEmail() {
        return authz.session()
                .orElseThrow(() -> new IllegalStateException("No active session"))
                .authenticatedUser()
                .email()
                .toString();
    }
}
