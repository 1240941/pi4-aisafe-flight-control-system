package eapli.aicontrol.app.backoffice.console.infrastructure.remotetcp;

import eapli.aicontrol.Application;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Unified remote TCP server for Weather / ATCC / Pilot clients (US044, US078, US086).
 * Started headless via {@link eapli.aicontrol.app.backoffice.console.RemoteAccessMain}.
 */
public class RemoteAccessTcpServer implements AutoCloseable {

    private static final Logger LOGGER = LoggerFactory.getLogger(RemoteAccessTcpServer.class);

    private final int port;
    private final ExecutorService executor = Executors.newCachedThreadPool();
    private final AtomicBoolean running = new AtomicBoolean(false);
    private ServerSocket serverSocket;
    private Thread acceptThread;

    public RemoteAccessTcpServer() {
        this(Application.settings().getRemoteTcpPort());
    }

    public RemoteAccessTcpServer(final int port) {
        if (port <= 0 || port > 65535) {
            throw new IllegalArgumentException("Invalid TCP port: " + port);
        }
        this.port = port;
    }

    public void start() throws IOException {
        if (!running.compareAndSet(false, true)) {
            return;
        }
        serverSocket = new ServerSocket(port);
        LOGGER.info("Remote TCP server listening on port {}", port);
        acceptThread = new Thread(this::acceptLoop, "remote-tcp-accept");
        acceptThread.setDaemon(true);
        acceptThread.start();
    }

    private void acceptLoop() {
        try {
            while (running.get()) {
                final Socket client = serverSocket.accept();
                executor.submit(new RemoteTcpSessionHandler(client));
            }
        } catch (final IOException ex) {
            if (running.get()) {
                LOGGER.error("Remote TCP server stopped: {}", ex.getMessage());
            }
        }
    }

    public int port() {
        return port;
    }

    @Override
    public void close() {
        running.set(false);
        if (serverSocket != null && !serverSocket.isClosed()) {
            try {
                serverSocket.close();
            } catch (final IOException ignored) {
                // shutting down
            }
        }
        executor.shutdownNow();
        if (acceptThread != null) {
            acceptThread.interrupt();
        }
    }
}
