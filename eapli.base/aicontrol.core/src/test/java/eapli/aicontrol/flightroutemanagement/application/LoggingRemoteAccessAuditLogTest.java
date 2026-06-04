package eapli.aicontrol.flightroutemanagement.application;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class LoggingRemoteAccessAuditLogTest {

    @Test
    void logsWithoutThrowing() {
        assertDoesNotThrow(() -> new LoggingRemoteAccessAuditLog()
                .logRemoteRequest("u@x.com", "deactivateFlightRoute", "route=AL101"));
    }
}
