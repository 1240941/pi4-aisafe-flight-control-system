package eapli.aicontrol.flightplanmanagement.application;

import eapli.aicontrol.fleetmanagement.application.FleetAircraftRepositoryProvider;
import eapli.aicontrol.flightplanmanagement.domain.FlightPlan;
import eapli.aicontrol.flightroutemanagement.application.FlightRouteRepositoryProvider;
import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.aicontrol.usermanagement.repositories.DomainUserRepositoryProvider;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.time.LocalDateTime;
import java.util.Objects;

@UseCaseController
public class RegisterFlightPlanController {

    private final AuthorizationService authz;
    private final RegisterFlightPlanService service;

    public RegisterFlightPlanController() {
        this(
                AuthzRegistry.authorizationService(),
                new RegisterFlightPlanService(
                        FlightPlanRepositoryProvider.get(),
                        FlightRouteRepositoryProvider.get(),
                        FleetAircraftRepositoryProvider.get(),
                        DomainUserRepositoryProvider.get()));
    }

    RegisterFlightPlanController(final AuthorizationService authz, final RegisterFlightPlanService service) {
        this.authz = Objects.requireNonNull(authz, "authz must not be null");
        this.service = Objects.requireNonNull(service, "service must not be null");
    }

    public FlightPlan registerFlightPlan(
            final String routeName,
            final String flightDesignator,
            final String aircraftRegistration,
            final LocalDateTime departureDateTime,
            final double fuelLoad,
            final String assignedPilotEmail) {
        return registerFlightPlan(
                routeName, flightDesignator, aircraftRegistration, departureDateTime, fuelLoad,
                assignedPilotEmail, null);
    }

    public FlightPlan registerFlightPlan(
            final String routeName,
            final String flightDesignator,
            final String aircraftRegistration,
            final LocalDateTime departureDateTime,
            final double fuelLoad,
            final String assignedPilotEmail,
            final String dslContent) {
        authz.ensureAuthenticatedUserHasAnyOf(AiControlRoles.PILOT);
        return service.registerFlightPlan(
                routeName,
                flightDesignator,
                aircraftRegistration,
                departureDateTime,
                fuelLoad,
                assignedPilotEmail,
                dslContent);
    }
}
