package eapli.aicontrol.flightroutemanagement.application;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RemoteAccessNetworkContextTest {

    @Test
    void createsContext() {
        final RemoteAccessNetworkContext ctx = new RemoteAccessNetworkContext("10.0.0.1", 9000, "US44");
        assertEquals("10.0.0.1", ctx.clientAddress());
        assertEquals(9000, ctx.clientPort());
        assertEquals("US44", ctx.service());
    }

    @Test
    void rejectsNullClientAddress() {
        assertThrows(NullPointerException.class,
                () -> new RemoteAccessNetworkContext(null, 9000, "US44"));
    }

    @Test
    void rejectsNullService() {
        assertThrows(NullPointerException.class,
                () -> new RemoteAccessNetworkContext("10.0.0.1", 9000, null));
    }
}
