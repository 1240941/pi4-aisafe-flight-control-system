package eapli.aicontrol.app.backoffice.console.infrastructure.weathertcp;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Embedded TCP server for Weather Person remote access (US044). One client session per connection/thread.
 */
public class WeatherTcpServer implements AutoCloseable {

    private static final Logger LOGGER = LoggerFactory.getLogger(WeatherTcpServer.class);

    private final int port;
    private final ExecutorService executor = Executors.newCachedThreadPool();
    private final AtomicBoolean running = new AtomicBoolean(false);
    private ServerSocket serverSocket;
    private Thread acceptThread;

    public WeatherTcpServer(final int port) {
        if (port <= 0 || port > 65535) {
            throw new IllegalArgumentException("Invalid TCP port: " + port);
        }
        this.port = port;
    }

    public void start() {
        if (!running.compareAndSet(false, true)) {
            return;
        }
        acceptThread = new Thread(this::acceptLoop, "weather-tcp-accept");
        acceptThread.setDaemon(true);
        acceptThread.start();
    }

    private void acceptLoop() {
        try (ServerSocket ss = new ServerSocket(port)) {
            serverSocket = ss;
            LOGGER.info("Weather Person TCP server listening on port {}", port);
            while (running.get()) {
                final Socket client = ss.accept();
                executor.submit(new WeatherTcpSessionHandler(client));
            }
        } catch (final IOException ex) {
            if (running.get()) {
                LOGGER.error("Weather TCP server stopped: {}", ex.getMessage());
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
