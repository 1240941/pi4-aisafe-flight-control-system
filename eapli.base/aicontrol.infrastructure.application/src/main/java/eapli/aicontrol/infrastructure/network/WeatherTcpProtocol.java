package eapli.aicontrol.infrastructure.network;

/**
 * Line-based TCP protocol for Weather Person remote access (US044).
 * Client sends one command per line; server replies with {@code OK} or {@code ERR|message}.
 */
public final class WeatherTcpProtocol {

    public static final String GREETING = "OK|AIControl Weather TCP v1";

    public static final String CMD_LOGIN = "LOGIN";
    public static final String CMD_LOGOUT = "LOGOUT";
    public static final String CMD_REGISTER = "REGISTER";
    public static final String CMD_CONSULT = "CONSULT";
    public static final String CMD_BULK_BEGIN = "BULK_BEGIN";
    public static final String CMD_BULK_END = "BULK_END";
    public static final String CMD_BYE = "BYE";

    public static final String OK = "OK";
    public static final String ERR = "ERR";

    private WeatherTcpProtocol() {
    }

    public static String ok(final String payload) {
        if (payload == null || payload.isBlank()) {
            return OK;
        }
        return OK + "|" + payload;
    }

    public static String err(final String message) {
        return ERR + "|" + (message == null ? "error" : message);
    }
}
