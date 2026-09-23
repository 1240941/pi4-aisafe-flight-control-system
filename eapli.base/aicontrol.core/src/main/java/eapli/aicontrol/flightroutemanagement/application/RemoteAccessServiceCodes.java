package eapli.aicontrol.flightroutemanagement.application;

import eapli.aicontrol.infrastructure.network.RemoteTcpProtocol;
import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.aicontrol.usermanagement.repositories.DomainUserRepositoryProvider;
import eapli.framework.infrastructure.authz.domain.model.Role;

import java.util.Set;

/**
 * Maps remote TCP roles to US090 service codes ({@code US44}, {@code US78}, {@code US86}).
 */
public final class RemoteAccessServiceCodes {

    private RemoteAccessServiceCodes() {
    }

    public static String forRoles(final Set<Role> roles) {
        if (roles == null || roles.isEmpty()) {
            return RemoteTcpProtocol.US_WEATHER;
        }
        if (roles.contains(AiControlRoles.WEATHER_PERSON)) {
            return RemoteTcpProtocol.US_WEATHER;
        }
        if (roles.contains(AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR)) {
            return RemoteTcpProtocol.US_ATCC;
        }
        if (roles.contains(AiControlRoles.PILOT)) {
            return RemoteTcpProtocol.US_PILOT;
        }
        return RemoteTcpProtocol.US_WEATHER;
    }

    /**
     * Best-effort service code for a failed login (wrong password / inactive user).
     * Uses domain profiles when available; unknown emails default to {@code US44}.
     */
    public static String inferFromEmail(final String email) {
        if (email == null || email.isBlank()) {
            return RemoteTcpProtocol.US_WEATHER;
        }
        final String normalized = email.trim();
        try {
            final var domainUsers = DomainUserRepositoryProvider.get();
            if (domainUsers.airTransportCompanyNameForUserEmail(normalized).isPresent()) {
                return RemoteTcpProtocol.US_ATCC;
            }
            if (domainUsers.findPilotByEmail(normalized).isPresent()) {
                return RemoteTcpProtocol.US_PILOT;
            }
        } catch (final RuntimeException ignored) {
            // persistence not configured (unit tests)
        }
        return RemoteTcpProtocol.US_WEATHER;
    }
}
