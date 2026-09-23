package eapli.aicontrol.flightplanvalidation.application;

import eapli.aicontrol.aircontrolareamanagement.application.AirControlAreaRepositoryProvider;
import eapli.aicontrol.aircraftmodelmanagement.application.AircraftModelRepositoryProvider;
import eapli.aicontrol.airportmanagement.application.AirportRepositoryProvider;
import eapli.aicontrol.fleetmanagement.application.FleetAircraftRepositoryProvider;
import eapli.aicontrol.flightplanmanagement.application.FlightPlanRepositoryProvider;
import eapli.aicontrol.flightplanvalidation.domain.FlightPlanValidationReport;
import eapli.aicontrol.flightplanvalidation.infrastructure.ProcessFlightSimulatorAdapter;
import eapli.aicontrol.flightroutemanagement.application.FlightRouteRepositoryProvider;
import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.aicontrol.usermanagement.repositories.DomainUserRepositoryProvider;
import eapli.aicontrol.weatherdatamanagement.application.WeatherDataRepositoryProvider;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.util.Objects;

@UseCaseController
public class ValidateFlightPlanController {

    private final AuthorizationService authz;
    private final ValidateFlightPlanService service;

    public ValidateFlightPlanController() {
        this(
                AuthzRegistry.authorizationService(),
                new ValidateFlightPlanService(
                        FlightPlanRepositoryProvider.get(),
                        FlightRouteRepositoryProvider.get(),
                        FleetAircraftRepositoryProvider.get(),
                        AircraftModelRepositoryProvider.get(),
                        AirportRepositoryProvider.get(),
                        AirControlAreaRepositoryProvider.get(),
                        WeatherDataRepositoryProvider.get(),
                        DomainUserRepositoryProvider.get(),
                        new ProcessFlightSimulatorAdapter()));
    }

    ValidateFlightPlanController(final AuthorizationService authz, final ValidateFlightPlanService service) {
        this.authz = Objects.requireNonNull(authz, "authz must not be null");
        this.service = Objects.requireNonNull(service, "service must not be null");
    }

    public FlightPlanValidationReport validateFlightPlan(final String flightDesignator) {
        authz.ensureAuthenticatedUserHasAnyOf(AiControlRoles.PILOT);
        return service.validate(flightDesignator, currentUserEmail());
    }

    private String currentUserEmail() {
        return authz.session()
                .orElseThrow(() -> new IllegalStateException("No active session"))
                .authenticatedUser()
                .email()
                .toString();
    }
}
