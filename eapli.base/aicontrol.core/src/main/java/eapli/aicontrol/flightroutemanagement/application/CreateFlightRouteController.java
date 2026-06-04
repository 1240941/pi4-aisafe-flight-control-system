package eapli.aicontrol.flightroutemanagement.application;

import eapli.aicontrol.airportmanagement.application.AirportRepositoryProvider;
import eapli.aicontrol.flightroutemanagement.domain.FlightRoute;
import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.aicontrol.usermanagement.repositories.DomainUserRepositoryProvider;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.util.Objects;

@UseCaseController
public class CreateFlightRouteController {

    private final AuthorizationService authz;
    private final CreateFlightRouteService service;

    public CreateFlightRouteController() {
        this(AuthzRegistry.authorizationService(),
                new CreateFlightRouteService(
                        FlightRouteRepositoryProvider.get(),
                        AirportRepositoryProvider.get(),
                        DomainUserRepositoryProvider.get()));
    }

    CreateFlightRouteController(final AuthorizationService authz, final CreateFlightRouteService service) {
        this.authz = Objects.requireNonNull(authz, "authz must not be null");
        this.service = Objects.requireNonNull(service, "service must not be null");
    }

    public FlightRoute createFlightRoute(final String routeName,
                                         final String departureIata, final String departureIcao,
                                         final String arrivalIata, final String arrivalIcao) {
        authz.ensureAuthenticatedUserHasAnyOf(AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
        return service.createFlightRoute(routeName, departureIata, departureIcao, arrivalIata, arrivalIcao,
                currentUserEmail());
    }

    private String currentUserEmail() {
        return authz.session()
                .orElseThrow(() -> new IllegalStateException("No active session"))
                .authenticatedUser()
                .email()
                .toString();
    }
}
