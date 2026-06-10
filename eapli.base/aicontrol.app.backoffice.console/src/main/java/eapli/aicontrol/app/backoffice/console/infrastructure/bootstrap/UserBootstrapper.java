package eapli.aicontrol.app.backoffice.console.infrastructure.bootstrap;

import eapli.aicontrol.infrastructure.persistence.PersistenceContext;
import eapli.aicontrol.usermanagement.application.RegisterUserService;
import eapli.aicontrol.usermanagement.repositories.FrameworkBackofficeUserRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * US031.3 — pré-carga de utilizadores. Alinhado a {@link EngineModelBootstrapper} (US056).
 */
public class UserBootstrapper {
    private final RegisterUserService service = new RegisterUserService(
            new FrameworkBackofficeUserRepository(PersistenceContext.repositories().users()));

    public boolean execute() {
        try {
            safeRegister("ops.lead@aicontrol.local", "Ops Lead", "+351911111111",
                    "ADMIN", Map.of("adminScope", "GLOBAL"));
            safeRegister("ops.bo@aicontrol.local", "Backoffice Staff", "+351922222222",
                    "BACKOFFICE_OPERATOR", Map.of("operationScope", "SCHEDULING"));
            safeRegister("weather@aicontrol.local", "Meteo Analyst", "+351933333333",
                    "WEATHER_PERSON", Map.of("designation", "Forecaster"));
            safeRegister("fco.lis@aicontrol.local", "LIS Controller", "+351944444444",
                    "FLIGHT_CONTROL_OPERATOR", Map.of("code", "LIS-CTR", "position", "Tower"));
            safeRegister("aca.north@aicontrol.local", "Area Collaborator", "+351955555555",
                    "AIR_CONTROL_AREA_COLLABORATOR", Map.of("code", "PT_NORTH", "position", "Coordinator"));
            safeRegister("atcc.aisafe@aisafe.com", "ATC Company User", "+351966666666",
                    "AIR_TRANSPORT_COMPANY_COLLABORATOR", Map.of("companyName", "AISafe", "position", "Dispatcher"));
            safeRegister("pilot.demo@aisafe.com", "Demo Pilot", "+351977777777",
                    "PILOT", Map.of(
                            "companyName", "AISafe",
                            "position", "Captain",
                            "certifiedAircraftModelIds", List.of("A320", "A321"),
                            "pilotStatus", "ACTIVE"));
            safeRegister("pilot.testeus@aisafe.com", "Piloto testeus", "+351978888888",
                    "PILOT", Map.of(
                            "companyName", "AISafe",
                            "position", "Captain",
                            "certifiedAircraftModelIds", List.of("737-800"),
                            "pilotStatus", "ACTIVE"));
            return true;
        } catch (final Exception ex) {
            return false;
        }
    }

    private void safeRegister(final String email, final String name, final String phone,
                              final String role, final Map<String, Object> data) {
        if (alreadyExists(email)) {
            return;
        }
        try {
            final LocalDate sec = LocalDate.now().plusYears(2);
            final LocalDate skills = LocalDate.now().minusMonths(3);
            service.registerUser(email, name, phone, sec, skills, role, data);
        } catch (final RuntimeException ex) {
            System.err.println("User bootstrap skipped " + email + ": " + ex.getMessage());
        }
    }

    private boolean alreadyExists(final String email) {
        final var users = PersistenceContext.repositories().users();
        for (final var u : users.findAll()) {
            if (u.email() != null && u.email().toString().equalsIgnoreCase(email)) {
                return true;
            }
        }
        return false;
    }
}
