package eapli.aicontrol.flightroutemanagement.application;

public interface RemoteAccessAuditLog {

    void logRemoteRequest(String userEmail, String operation, String details);
}
