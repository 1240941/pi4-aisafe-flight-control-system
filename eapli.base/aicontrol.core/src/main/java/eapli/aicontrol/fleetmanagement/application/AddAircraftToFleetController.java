package eapli.aicontrol.fleetmanagement.application;

import eapli.aicontrol.aircraftmodelmanagement.application.AircraftModelRepositoryProvider;
import eapli.aicontrol.fleetmanagement.domain.FleetAircraft;
import eapli.aicontrol.fleetmanagement.domain.OperationalStatus;
import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.aicontrol.usermanagement.repositories.DomainUserRepositoryProvider;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.time.LocalDate;

@UseCaseController
public class AddAircraftToFleetController {

    private AuthorizationService authz;
    private final AddAircraftToFleetService service;

    public AddAircraftToFleetController() {
        this(AuthzRegistry.authorizationService(),
                new AddAircraftToFleetService(
                        FleetAircraftRepositoryProvider.get(),
                        AircraftModelRepositoryProvider.get(),
                        DomainUserRepositoryProvider.get()));
    }

    AddAircraftToFleetController(final AuthorizationService authz, final AddAircraftToFleetService service) {
        this.authz = authz;
        this.service = service;
    }

    public FleetAircraft addAircraft(final String registration,
                                       final String modelName,
                                       final String manufacturerName,
                                       final LocalDate manufactureDate,
                                       final OperationalStatus operationalStatus,
                                       final String countryIsoCode,
                                       final String engineModelName,
                                       final String engineManufacturerName,
                                       final int economySeats,
                                       final int businessSeats,
                                       final int firstSeats) {
        authz.ensureAuthenticatedUserHasAnyOf(AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
        return service.addAircraftToMyCompanyFleet(
                currentUserEmail(),
                registration,
                modelName,
                manufacturerName,
                manufactureDate,
                operationalStatus,
                countryIsoCode,
                engineModelName,
                engineManufacturerName,
                economySeats,
                businessSeats,
                firstSeats);
    }

    private String currentUserEmail() {
        return authz.session()
                .orElseThrow(() -> new IllegalStateException("No active session"))
                .authenticatedUser()
                .email()
                .toString();
    }
}
