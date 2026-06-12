package eapli.aicontrol.flightroutemanagement.application;

/**
 * Thread-local holder for {@link RemoteAccessNetworkContext} while a remote TCP request is handled.
 */
public final class RemoteAccessNetworkContextHolder {

    private static final ThreadLocal<RemoteAccessNetworkContext> CONTEXT = new ThreadLocal<>();

    private RemoteAccessNetworkContextHolder() {
    }

    public static void set(final RemoteAccessNetworkContext context) {
        CONTEXT.set(context);
    }

    public static RemoteAccessNetworkContext get() {
        return CONTEXT.get();
    }

    public static void clear() {
        CONTEXT.remove();
    }
}
