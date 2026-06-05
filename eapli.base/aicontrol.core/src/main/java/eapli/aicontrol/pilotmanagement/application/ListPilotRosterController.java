package eapli.aicontrol.pilotmanagement.application;

import eapli.aicontrol.pilotmanagement.domain.Pilot;
import eapli.aicontrol.pilotmanagement.repositories.PilotRepository;
import eapli.aicontrol.usermanagement.repositories.DomainUserRepository;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.domain.model.Role;

import java.util.List;
import java.util.Objects;

public class ListPilotRosterController {

    private final AuthorizationService authz;
    private final ListPilotRosterService service;

    public ListPilotRosterController(
            final AuthorizationService authz,
            final PilotRepository pilotRepository,
            final DomainUserRepository domainUserRepository
    ) {
        this.authz = authz;
        this.service = new ListPilotRosterService(
                pilotRepository,
                domainUserRepository
        );
    }

    public List<Pilot> listRoster() {

        authz.ensureAuthenticatedUserHasAnyOf(
                Role.valueOf("AIR_TRANSPORT_COMPANY_COLLABORATOR")
        );

        final String email = authz.session()
                .orElseThrow(() -> new IllegalStateException("No active session"))
                .authenticatedUser()
                .email()
                .toString();

        Objects.requireNonNull(email, "Authenticated email required");

        return service.listRoster(email);
    }
}