package eapli.aicontrol.flightroutemanagement.application;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class LoggingRemoteAccessAuditLog implements RemoteAccessAuditLog {

    private static final Logger LOGGER = LoggerFactory.getLogger(LoggingRemoteAccessAuditLog.class);
    private static final RemoteAccessAuditLog UDP = new UdpRemoteAccessAuditLog();

    @Override
    public void logRemoteRequest(final String userEmail, final String operation, final String details) {
        LOGGER.info("Remote access: user={}, operation={}, {}", userEmail, operation, details);
        UDP.logRemoteRequest(userEmail, operation, details);
    }
}
