package eapli.aicontrol.flightroutemanagement.application;

import eapli.aicontrol.Application;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.time.Instant;

/**
 * US090 — forwards remote TCP session events (login/logout/disconnect) to the logging server via UDP.
 */
public final class RemoteAccessUdpNotifier {

    private static final Logger LOGGER = LoggerFactory.getLogger(RemoteAccessUdpNotifier.class);

    private RemoteAccessUdpNotifier() {
    }

    public static void notifySessionEvent(final String userEmail, final String clientIp, final int clientPort,
                                          final String usCode, final String event) {
        if (!Application.settings().isRemoteAccessUdpLoggingEnabled()) {
            return;
        }
        final String payload = RemoteAccessUdpWireFormat.format(
                Instant.now(), userEmail, clientIp, clientPort, usCode, event);

        try (DatagramSocket socket = new DatagramSocket()) {
            final byte[] data = payload.getBytes(StandardCharsets.UTF_8);
            final InetAddress host = InetAddress.getByName(Application.settings().getRemoteAccessUdpLoggingHost());
            final int port = Application.settings().getRemoteAccessUdpLoggingPort();
            socket.send(new DatagramPacket(data, data.length, host, port));
        } catch (final Exception ex) {
            LOGGER.debug("UDP session notify failed: {}", ex.getMessage());
        }
    }
}
