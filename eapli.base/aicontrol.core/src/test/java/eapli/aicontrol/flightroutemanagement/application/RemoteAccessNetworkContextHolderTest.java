package eapli.aicontrol.flightroutemanagement.application;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class RemoteAccessNetworkContextHolderTest {

    @AfterEach
    void tearDown() {
        RemoteAccessNetworkContextHolder.clear();
    }

    @Test
    void setGetAndClear() {
        assertNull(RemoteAccessNetworkContextHolder.get());

        final RemoteAccessNetworkContext ctx = new RemoteAccessNetworkContext("127.0.0.1", 4242, "US78");
        RemoteAccessNetworkContextHolder.set(ctx);
        assertEquals(ctx, RemoteAccessNetworkContextHolder.get());

        RemoteAccessNetworkContextHolder.clear();
        assertNull(RemoteAccessNetworkContextHolder.get());
    }
}
