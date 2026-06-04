package eapli.aicontrol.flightroutemanagement.application;

import eapli.aicontrol.flightplanmanagement.application.FlightPlanRepositoryProvider;
import eapli.aicontrol.flightroutemanagement.domain.FlightRoute;
import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.aicontrol.usermanagement.repositories.DomainUserRepositoryProvider;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.time.LocalDate;
import java.util.Objects;

@UseCaseController
public class DeactivateFlightRouteController {

    private static final String OPERATION = "deactivateFlightRoute";

    private final AuthorizationService authz;
    private final DeactivateFlightRouteService service;
    private final RemoteAccessAuditLog auditLog;

    public DeactivateFlightRouteController() {
        this(AuthzRegistry.authorizationService(),
                new DeactivateFlightRouteService(
                        FlightRouteRepositoryProvider.get(),
                        FlightPlanRepositoryProvider.get(),
                        DomainUserRepositoryProvider.get()),
                new LoggingRemoteAccessAuditLog());
    }

    DeactivateFlightRouteController(final AuthorizationService authz,
                                    final DeactivateFlightRouteService service,
                                    final RemoteAccessAuditLog auditLog) {
        this.authz = Objects.requireNonNull(authz, "authz must not be null");
        this.service = Objects.requireNonNull(service, "service must not be null");
        this.auditLog = Objects.requireNonNull(auditLog, "auditLog must not be null");
    }

    public FlightRoute deactivateRoute(final String routeName, final LocalDate effectiveFrom) {
        authz.ensureAuthenticatedUserHasAnyOf(AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
        final String email = currentUserEmail();
        auditLog.logRemoteRequest(email, OPERATION, "route=" + routeName + ", effectiveFrom=" + effectiveFrom);
        return service.deactivateRouteForMyCompany(routeName, effectiveFrom, email);
    }

    private String currentUserEmail() {
        return authz.session()
                .orElseThrow(() -> new IllegalStateException("No active session"))
                .authenticatedUser()
                .email()
                .toString();
    }
}
