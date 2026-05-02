package eapli.aicontrol.usermanagement.application;

import eapli.aicontrol.infrastructure.persistence.PersistenceContext;
import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.aicontrol.usermanagement.domain.User;
import eapli.aicontrol.usermanagement.repositories.BackofficeUserRepository;
import eapli.aicontrol.usermanagement.repositories.FrameworkBackofficeUserRepository;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.time.LocalDate;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

@UseCaseController
public class RegisterUserController {
    private final RegisterUserService service;
    private final AuthorizationService authz;

    public RegisterUserController() {
        this(new FrameworkBackofficeUserRepository(PersistenceContext.repositories().users()));
    }

    RegisterUserController(final BackofficeUserRepository userRepository) {
        this(new RegisterUserService(userRepository), AuthzRegistry.authorizationService());
    }

    RegisterUserController(final RegisterUserService service, final AuthorizationService authz) {
        this.service = service;
        this.authz = authz;
    }

    public User registerUser(final String email, final String name, final String phone,
                             final LocalDate secExpiry, final LocalDate skillsDate,
                             final String role,
                             final Map<String, Object> roleSpecificData) {
        authz.ensureAuthenticatedUserHasAnyOf(AiControlRoles.ADMIN);
        validateInput(email, name, phone, secExpiry, skillsDate, role);
        return service.registerUser(email.trim(), name.trim(), phone.trim(), secExpiry, skillsDate,
                role.trim().toUpperCase(Locale.ROOT), roleSpecificData == null ? Map.of() : roleSpecificData);
    }

    private void validateInput(final String email, final String name, final String phone,
                               final LocalDate secExpiry, final LocalDate skillsDate, final String role) {
        requireNonBlank(email, "Email is required");
        requireNonBlank(name, "Name is required");
        requireNonBlank(phone, "Phone number is required");
        requireNonBlank(role, "Role is required");
        Objects.requireNonNull(secExpiry, "Security clearance expiry date is required");
        Objects.requireNonNull(skillsDate, "Skills assessment date is required");
    }

    private void requireNonBlank(final String value, final String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
    }
}
