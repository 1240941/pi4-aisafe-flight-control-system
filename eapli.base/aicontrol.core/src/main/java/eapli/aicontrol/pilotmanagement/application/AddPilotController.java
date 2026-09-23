package eapli.aicontrol.pilotmanagement.application;

import eapli.aicontrol.aircraftmodelmanagement.application.AircraftModelRepositoryProvider;
import eapli.aicontrol.aircraftmodelmanagement.repositories.AircraftModelRepository;
import eapli.aicontrol.pilotmanagement.domain.CertifiedAircraftModelNames;
import eapli.aicontrol.pilotmanagement.domain.Pilot;
import eapli.aicontrol.usermanagement.domain.*;
import eapli.aicontrol.usermanagement.repositories.DomainUserRepositoryProvider;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.application.AuthorizationService;

@UseCaseController
public class AddPilotController {

    private final AuthorizationService authz;
    private final AddPilotService service;
    private final String companyName;

    public AddPilotController() {
        this(
                AuthzRegistry.authorizationService(),
                new AddPilotService(
                        PilotRepositoryProvider.get(),
                        AircraftModelRepositoryProvider.get()),
                null
        );
    }

    AddPilotController(
            final AuthorizationService authz,
            final AddPilotService service,
            final String companyName
    ) {
        this.authz = authz;
        this.service = service;
        this.companyName = companyName;
    }

    AddPilotController(
            final AuthorizationService authz,
            final eapli.aicontrol.pilotmanagement.repositories.PilotRepository repository,
            final AircraftModelRepository aircraftModelRepository,
            final String companyName
    ) {
        this(authz, new AddPilotService(repository, aircraftModelRepository), companyName);
    }

    public Pilot addPilot(
            final UserEmail email,
            final String name,
            final PhoneNumber phone,
            final SecurityClearance security,
            final SkillsAssessment skills,
            final String position,
            final CertifiedAircraftModelNames certifiedAircraftModels
    ) {

        authz.ensureAuthenticatedUserHasAnyOf(
                AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR
        );

        final String company =
                (companyName != null)
                        ? companyName
                        : currentUserCompanyName();

        return service.addPilot(
                email,
                name,
                phone,
                security,
                skills,
                company,
                position,
                certifiedAircraftModels
        );
    }

    private String currentUserCompanyName() {
        final String email = authz.session()
                .orElseThrow(() -> new IllegalStateException("No active session"))
                .authenticatedUser()
                .email()
                .toString();

        return DomainUserRepositoryProvider.get()
                .airTransportCompanyNameForUserEmail(email)
                .orElseThrow(() ->
                        new IllegalStateException(
                                "No air transport company scope for user"
                        ));
    }
}