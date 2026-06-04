package eapli.aicontrol.flightroutemanagement.application;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class LoggingRemoteAccessAuditLog implements RemoteAccessAuditLog {

    private static final Logger LOGGER = LoggerFactory.getLogger(LoggingRemoteAccessAuditLog.class);

    @Override
    public void logRemoteRequest(final String userEmail, final String operation, final String details) {
        LOGGER.info("Remote access: user={}, operation={}, {}", userEmail, operation, details);
    }
}
