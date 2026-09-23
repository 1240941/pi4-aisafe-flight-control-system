package eapli.aicontrol.infrastructure.network;

/**
 * Line-based TCP protocol for unified remote access (US044 / US078 / US086).
 * Wire format aligned with integrative RCOMP tutorial: {@code SUCCESS: CODE;details} / {@code AUTH_FAILED}.
 */
public final class RemoteTcpProtocol {

    public static final String GREETING = "SUCCESS: READY;AIControl Remote TCP v1";

    public static final String CMD_LOGIN = "LOGIN";
    public static final String CMD_LOGOUT = "LOGOUT";
    public static final String CMD_BYE = "BYE";

    public static final String CMD_REGISTER = "REGISTER";
    public static final String CMD_CONSULT = "CONSULT";
    public static final String CMD_BULK_BEGIN = "BULK_BEGIN";
    public static final String CMD_BULK_END = "BULK_END";

    public static final String CMD_DEACTIVATE_ROUTE = "DEACTIVATE_ROUTE";
    public static final String CMD_LIST_PILOT_ROSTER = "LIST_PILOT_ROSTER";
    public static final String CMD_ADD_AIRCRAFT = "ADD_AIRCRAFT";
    public static final String CMD_DECOMMISSION_AIRCRAFT = "DECOMMISSION_AIRCRAFT";
    public static final String CMD_LIST_FLEET = "LIST_FLEET";
    public static final String CMD_CREATE_ROUTE = "CREATE_ROUTE";
    public static final String CMD_ADD_PILOT = "ADD_PILOT";
    public static final String CMD_DEACTIVATE_PILOT = "DEACTIVATE_PILOT";
    public static final String CMD_ADD_WEATHER = "ADD_WEATHER";
    public static final String CMD_IMPORT_FLIGHT_PLAN = "IMPORT_FLIGHT_PLAN";
    public static final String CMD_IMPORT_FLIGHT_PLAN_END = "IMPORT_FLIGHT_PLAN_END";
    public static final String CMD_VALIDATE_FLIGHT_PLAN = "VALIDATE";
    public static final String CMD_REGISTER_FLIGHT_PLAN = "REGISTER_FLIGHT_PLAN";
    public static final String CMD_LIST_REGISTERED = "LIST_REGISTERED";
    public static final String CMD_LIST_IMPORTED = "LIST_IMPORTED";
    public static final String CMD_CONSULT_WEATHER = "CONSULT_WEATHER";

    public static final String SUCCESS = "SUCCESS";
    public static final String FAILURE = "FAILURE";
    public static final String AUTH_FAILED = "AUTH_FAILED";

    public static final String CODE_SESSION = "SESSION";
    public static final String CODE_LOGOUT = "LOGOUT";
    public static final String CODE_WEATHER_REGISTERED = "WEATHER_REGISTERED";
    public static final String CODE_WEATHER_CONSULT = "WEATHER_CONSULT";
    public static final String CODE_ROUTE_DEACTIVATED = "ROUTE_DEACTIVATED";
    public static final String CODE_PILOT_ROSTER = "PILOT_ROSTER";
    public static final String CODE_AIRCRAFT_ADDED = "AIRCRAFT_ADDED";
    public static final String CODE_AIRCRAFT_DECOMMISSIONED = "AIRCRAFT_DECOMMISSIONED";
    public static final String CODE_FLEET_LIST = "FLEET_LIST";
    public static final String CODE_ROUTE_CREATED = "ROUTE_CREATED";
    public static final String CODE_PILOT_ADDED = "PILOT_ADDED";
    public static final String CODE_PILOT_DEACTIVATED = "PILOT_DEACTIVATED";
    public static final String CODE_WEATHER_ADDED = "WEATHER_ADDED";
    public static final String CODE_FLIGHT_IMPORTED = "FLIGHT_IMPORTED";
    public static final String CODE_FLIGHT_REGISTERED = "FLIGHT_REGISTERED";
    public static final String CODE_FLIGHT_VALIDATED = "FLIGHT_VALIDATED";
    public static final String CODE_FLIGHT_PLANS_REGISTERED = "FLIGHT_PLANS_REGISTERED";
    public static final String CODE_FLIGHT_PLANS_IMPORTED = "FLIGHT_PLANS_IMPORTED";

    public static final String US_WEATHER = "US44";
    public static final String US_ATCC = "US78";
    public static final String US_PILOT = "US86";

    private RemoteTcpProtocol() {
    }

    public static String[] splitCommand(final String line) {
        return line.trim().split("[;|]", -1);
    }

    public static String success(final String code, final String details) {
        if (details == null || details.isBlank()) {
            return SUCCESS + ": " + code;
        }
        return SUCCESS + ": " + code + ";" + details;
    }

    public static String failure(final String message) {
        return FAILURE + ": " + (message == null ? "error" : message);
    }
}
