package eapli.aicontrol.flightroutemanagement.application;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class RemoteAccessUdpNotifierTest {

    @Test
    void notifySessionEventDoesNotThrow() {
        assertDoesNotThrow(() -> RemoteAccessUdpNotifier.notifySessionEvent(
                "weather@aisafe.local", "127.0.0.1", 9000, "US44", "LOGIN_SUCCESS"));
    }

    @Test
    void notifySessionEventSanitizesNullEmail() {
        assertDoesNotThrow(() -> RemoteAccessUdpNotifier.notifySessionEvent(
                null, "127.0.0.1", 9000, "US78", "LOGIN_FAILED"));
    }
}
