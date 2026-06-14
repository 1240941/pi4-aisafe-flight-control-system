package eapli.aicontrol.flightroutemanagement.application;

import java.time.Instant;

/**
 * US090 wire format: {@code timestamp;username;clientIp;clientPort;service;event}.
 */
final class RemoteAccessUdpWireFormat {

    private RemoteAccessUdpWireFormat() {
    }

    static String format(final Instant timestamp, final String userEmail, final String clientIp,
                         final int clientPort, final String usCode, final String event) {
        return timestamp
                + ";" + sanitize(userEmail)
                + ";" + sanitize(clientIp)
                + ";" + clientPort
                + ";" + sanitize(usCode)
                + ";" + sanitize(event);
    }

    static String sanitize(final String value) {
        if (value == null) {
            return "";
        }
        return value.replace(';', ',').replace('\n', ' ').trim();
    }
}
