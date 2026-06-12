package eapli.aicontrol.app.backoffice.console.infrastructure.bootstrap;

import eapli.aicontrol.infrastructure.persistence.PersistenceContext;
import eapli.aicontrol.usermanagement.application.RegisterUserService;
import eapli.aicontrol.usermanagement.repositories.FrameworkBackofficeUserRepository;

import java.time.LocalDate;
import java.util.Map;

/**
 * Seeds backoffice users for remote TCP clients (US044 weather; US078/US086 TODO).
 */
public class RemoteAccessUserBootstrapper {

    private final RegisterUserService service = new RegisterUserService(
            new FrameworkBackofficeUserRepository(PersistenceContext.repositories().users()));

    public void execute() {
        safeRegister("weather@aisafe.local", "Weather Person", "Weather123",
                "WEATHER_PERSON", Map.of("designation", "Forecaster"));
        // TODO US078: collaborator@aisafe.local (ATCC)
        // TODO US086: pilot@aisafe.local (Pilot)
    }

    private void safeRegister(final String email, final String name, final String password,
                              final String role, final Map<String, Object> data) {
        if (alreadyExists(email)) {
            return;
        }
        try {
            final Map<String, Object> withPassword = new java.util.HashMap<>(data);
            withPassword.put("password", password);
            final LocalDate sec = LocalDate.now().plusYears(2);
            final LocalDate skills = LocalDate.now().minusMonths(3);
            service.registerUser(email, name, "+351910000000", sec, skills, role, withPassword);
        } catch (final RuntimeException ex) {
            System.err.println("Remote access user bootstrap skipped for " + email + ": " + ex.getMessage());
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
