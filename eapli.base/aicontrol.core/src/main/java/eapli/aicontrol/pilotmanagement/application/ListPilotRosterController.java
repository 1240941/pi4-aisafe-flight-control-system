package eapli.aicontrol.pilotmanagement.application;

import eapli.aicontrol.flightroutemanagement.application.LoggingRemoteAccessAuditLog;
import eapli.aicontrol.flightroutemanagement.application.RemoteAccessAuditLog;
import eapli.aicontrol.pilotmanagement.domain.Pilot;
import eapli.aicontrol.pilotmanagement.repositories.PilotRepository;
import eapli.aicontrol.usermanagement.repositories.DomainUserRepository;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.domain.model.Role;

import java.util.List;
import java.util.Objects;

public class ListPilotRosterController {

    private static final String OPERATION = "listPilotRoster";

    private final AuthorizationService authz;
    private final ListPilotRosterService service;
    private final RemoteAccessAuditLog auditLog;

    public ListPilotRosterController(
            final AuthorizationService authz,
            final PilotRepository pilotRepository,
            final DomainUserRepository domainUserRepository
    ) {
        this(authz, pilotRepository, domainUserRepository, new LoggingRemoteAccessAuditLog());
    }

    ListPilotRosterController(
            final AuthorizationService authz,
            final PilotRepository pilotRepository,
            final DomainUserRepository domainUserRepository,
            final RemoteAccessAuditLog auditLog
    ) {
        this.authz = authz;
        this.service = new ListPilotRosterService(
                pilotRepository,
                domainUserRepository
        );
        this.auditLog = Objects.requireNonNull(auditLog, "auditLog must not be null");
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

        auditLog.logRemoteRequest(email, OPERATION, "company roster");
        return service.listRoster(email);
    }
}
