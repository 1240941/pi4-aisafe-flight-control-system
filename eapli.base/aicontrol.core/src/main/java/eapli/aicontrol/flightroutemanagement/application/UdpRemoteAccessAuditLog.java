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
 * US090 — forwards remote operation audit events to the logging server via UDP datagram.
 */
public final class UdpRemoteAccessAuditLog implements RemoteAccessAuditLog {

    private static final Logger LOGGER = LoggerFactory.getLogger(UdpRemoteAccessAuditLog.class);

    @Override
    public void logRemoteRequest(final String userEmail, final String operation, final String details) {
        if (!Application.settings().isRemoteAccessUdpLoggingEnabled()) {
            return;
        }
        final RemoteAccessNetworkContext ctx = RemoteAccessNetworkContextHolder.get();
        final String clientIp = ctx == null ? "unknown" : ctx.clientAddress();
        final int clientPort = ctx == null ? 0 : ctx.clientPort();
        final String usCode = ctx == null ? "REMOTE" : ctx.service();
        final String event = details == null || details.isBlank() ? operation : operation + ";" + details;
        final String payload = RemoteAccessUdpWireFormat.format(
                Instant.now(), userEmail, clientIp, clientPort, usCode, event);

        try (DatagramSocket socket = new DatagramSocket()) {
            final byte[] data = payload.getBytes(StandardCharsets.UTF_8);
            final InetAddress host = InetAddress.getByName(Application.settings().getRemoteAccessUdpLoggingHost());
            final int port = Application.settings().getRemoteAccessUdpLoggingPort();
            socket.send(new DatagramPacket(data, data.length, host, port));
        } catch (final Exception ex) {
            LOGGER.debug("UDP remote access log failed: {}", ex.getMessage());
        }
    }
}
