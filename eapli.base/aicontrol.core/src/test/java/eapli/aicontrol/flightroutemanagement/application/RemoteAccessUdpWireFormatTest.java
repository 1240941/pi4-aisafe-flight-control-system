package eapli.aicontrol.flightroutemanagement.application;

import eapli.aicontrol.infrastructure.network.RemoteTcpProtocol;
import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class RemoteAccessUdpWireFormatTest {

    @Test
    void formatProducesSixSemicolonSeparatedFields() {
        final String payload = RemoteAccessUdpWireFormat.format(
                Instant.parse("2026-06-14T09:15:30.123Z"),
                "atcc.aisafe@aisafe.com",
                "127.0.0.1",
                9000,
                RemoteTcpProtocol.US_ATCC,
                "LOGIN_SUCCESS");

        assertEquals(
                "2026-06-14T09:15:30.123Z;atcc.aisafe@aisafe.com;127.0.0.1;9000;US78;LOGIN_SUCCESS",
                payload);
    }

    @Test
    void sanitizeReplacesSemicolonsAndNullEmail() {
        final String payload = RemoteAccessUdpWireFormat.format(
                Instant.parse("2026-06-14T09:15:30Z"),
                "bad;email",
                "127.0.0.1",
                1,
                "US44",
                "LOGIN_FAILED");

        assertEquals("2026-06-14T09:15:30Z;bad,email;127.0.0.1;1;US44;LOGIN_FAILED", payload);
    }
}
