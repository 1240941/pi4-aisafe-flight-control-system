package eapli.aicontrol.fleetmanagement.application;

import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.aicontrol.usermanagement.repositories.DomainUserRepositoryProvider;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

@UseCaseController
public class DecommissionFleetAircraftController {

    private AuthorizationService authz;
    private final DecommissionFleetAircraftService service;

    public DecommissionFleetAircraftController() {
        this(AuthzRegistry.authorizationService(),
                new DecommissionFleetAircraftService(FleetAircraftRepositoryProvider.get(), DomainUserRepositoryProvider.get()));
    }

    DecommissionFleetAircraftController(final AuthorizationService authz, final DecommissionFleetAircraftService service) {
        this.authz = authz;
        this.service = service;
    }

    public void decommissionAircraft(final String registration) {
        authz.ensureAuthenticatedUserHasAnyOf(AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
        service.decommissionMyCompanyAircraft(currentUserEmail(), registration);
    }

    private String currentUserEmail() {
        return authz.session()
                .orElseThrow(() -> new IllegalStateException("No active session"))
                .authenticatedUser()
                .email()
                .toString();
    }
}
