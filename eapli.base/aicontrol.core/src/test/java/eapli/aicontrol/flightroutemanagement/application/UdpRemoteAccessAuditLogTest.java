package eapli.aicontrol.flightroutemanagement.application;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class UdpRemoteAccessAuditLogTest {

    @AfterEach
    void tearDown() {
        RemoteAccessNetworkContextHolder.clear();
    }

    @Test
    void logWithoutNetworkContextDoesNotThrow() {
        assertDoesNotThrow(() -> new UdpRemoteAccessAuditLog()
                .logRemoteRequest("user@aisafe.com", "deactivateFlightRoute", "route=AI101"));
    }

    @Test
    void logWithNetworkContextDoesNotThrow() {
        RemoteAccessNetworkContextHolder.set(new RemoteAccessNetworkContext("192.168.1.10", 7777, "US86"));
        assertDoesNotThrow(() -> new UdpRemoteAccessAuditLog()
                .logRemoteRequest("pilot@aisafe.com", "addWeather", "plan=DEMO01"));
    }
}
