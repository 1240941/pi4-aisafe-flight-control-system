package eapli.aicontrol.pilotmanagement.application;

import eapli.aicontrol.flightplanmanagement.application.FlightPlanRepositoryProvider;
import eapli.aicontrol.pilotmanagement.domain.Pilot;
import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.aicontrol.usermanagement.repositories.DomainUserRepositoryProvider;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.util.Objects;

@UseCaseController
public class DeactivatePilotController {

    private final AuthorizationService authz;
    private final DeactivatePilotService service;

    public DeactivatePilotController() {
        this(AuthzRegistry.authorizationService(),
                new DeactivatePilotService(
                        PilotRepositoryProvider.get(),
                        FlightPlanRepositoryProvider.get(),
                        DomainUserRepositoryProvider.get()));
    }

    DeactivatePilotController(final AuthorizationService authz, final DeactivatePilotService service) {
        this.authz = Objects.requireNonNull(authz, "authz must not be null");
        this.service = Objects.requireNonNull(service, "service must not be null");
    }

    public Pilot deactivatePilot(final String pilotEmail) {
        authz.ensureAuthenticatedUserHasAnyOf(AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
        return service.deactivatePilot(pilotEmail, currentUserEmail());
    }

    private String currentUserEmail() {
        return authz.session()
                .orElseThrow(() -> new IllegalStateException("No active session"))
                .authenticatedUser()
                .email()
                .toString();
    }
}
