package eapli.aicontrol.flightroutemanagement.application;

import java.util.Objects;

/**
 * Client network metadata for US090 remote-access audit (set by TCP handlers per session thread).
 */
public record RemoteAccessNetworkContext(String clientAddress, int clientPort, String service) {

    public RemoteAccessNetworkContext {
        Objects.requireNonNull(clientAddress, "clientAddress must not be null");
        Objects.requireNonNull(service, "service must not be null");
    }
}
