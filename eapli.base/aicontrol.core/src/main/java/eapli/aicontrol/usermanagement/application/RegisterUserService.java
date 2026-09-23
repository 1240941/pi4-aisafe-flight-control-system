package eapli.aicontrol.usermanagement.application;

import eapli.aicontrol.usermanagement.domain.*;
import eapli.aicontrol.usermanagement.repositories.BackofficeUserRepository;
import eapli.aicontrol.usermanagement.repositories.DomainUserRepository;
import eapli.aicontrol.usermanagement.repositories.DomainUserRepositoryProvider;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.application.UserManagementService;
import eapli.framework.infrastructure.authz.domain.model.Role;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;

import jakarta.transaction.Transactional;

import java.time.LocalDate;
import java.util.*;

public class RegisterUserService {
    private final BackofficeUserRepository backofficeUserRepository;
    private final DomainUserRepository domainUserRepository;
    private final UserManagementService userSvc;

    public RegisterUserService(final BackofficeUserRepository userRepository) {
        this(userRepository, DomainUserRepositoryProvider.get(), AuthzRegistry.userService());
    }

    RegisterUserService(final BackofficeUserRepository backofficeUserRepository,
                        final DomainUserRepository domainUserRepository,
                        final UserManagementService userSvc) {
        this.backofficeUserRepository = backofficeUserRepository;
        this.domainUserRepository = domainUserRepository;
        this.userSvc = userSvc;
    }

    @Transactional
    public User registerUser(final String email, final String name, final String phone,
                             final LocalDate secExpiry, final LocalDate skillsDate,
                             final String role,
                             final Map<String, Object> roleSpecificData) {
        final UserEmail emailVO = new UserEmail(email);
        if (existsByEmail(emailVO)) {
            throw new IllegalArgumentException("A user with this email already exists");
        }
        final PhoneNumber phoneVO = new PhoneNumber(phone);
        final SecurityClearance securityVO = new SecurityClearance(secExpiry);
        final SkillsAssessment skillsVO = new SkillsAssessment(skillsDate);
        final Map<String, Object> data = roleSpecificData == null ? Map.of() : roleSpecificData;

        final User domainUser = buildDomainUser(emailVO, name, phoneVO, securityVO, skillsVO, UserStatus.ACTIVE, role, data);
        SystemUser createdSystemUser = null;
        try {
            createdSystemUser = registerSystemUser(emailVO.address(), name, data, mapRole(role));
            return domainUserRepository.save(domainUser);
        } catch (final RuntimeException ex) {
            if (createdSystemUser != null) {
                try {
                    userSvc.deactivateUser(createdSystemUser);
                } catch (final RuntimeException ignored) {
                    // best-effort compensation
                }
            }
            throw ex;
        }
    }

    private boolean existsByEmail(final UserEmail email) {
        return backofficeUserRepository.existsByEmail(email) || domainUserRepository.existsByEmail(email);
    }

    private SystemUser registerSystemUser(final String email, final String fullName, final Map<String, Object> roleSpecificData,
                                          final Role role) {
        final String username = uniqueUsernameFromEmail(email);
        final String password = Objects.toString(roleSpecificData.getOrDefault("password", "Password1"));

        final String[] names = splitName(fullName);
        final Set<Role> roles = new HashSet<>();
        roles.add(role);
        if (role.equals(AiControlRoles.ADMIN)) {
            roles.add(AiControlRoles.BACKOFFICE_OPERATOR);
        }

        return userSvc.registerNewUser(username, password, names[0], names[1], email, roles);
    }

    private String uniqueUsernameFromEmail(final String email) {
        final String base = email.substring(0, email.indexOf('@'));
        String candidate = base;
        int suffix = 1;
        while (backofficeUserRepository.existsByUsername(candidate)) {
            candidate = base + suffix++;
        }
        return candidate;
    }

    private String[] splitName(final String fullName) {
        final String trimmed = fullName == null ? "" : fullName.trim();
        if (trimmed.isBlank()) {
            throw new IllegalArgumentException("Name is required");
        }
        final String[] parts = trimmed.split("\\s+", 2);
        return new String[] { parts[0], parts.length > 1 ? parts[1] : "-" };
    }

    private User buildDomainUser(final UserEmail email, final String name, final PhoneNumber phone,
                                 final SecurityClearance security, final SkillsAssessment skills,
                                 final UserStatus status, final String role, final Map<String, Object> data) {
        return switch (role.toUpperCase(Locale.ROOT)) {
            case "ADMIN" -> new AdminUser(email, name, phone, security, skills, status, required(data, "adminScope"));
            case "BACKOFFICE_OPERATOR" ->
                    new BackofficeOperatorUser(email, name, phone, security, skills, status, required(data, "operationScope"));
            case "AIR_TRANSPORT_COMPANY_COLLABORATOR" ->
                    new AirTransportCompanyCollaborator(email, name, phone, security, skills, status,
                            required(data, "companyName"), required(data, "position"));
            case "PILOT" -> new Pilot(email, name, phone, security, skills, status,
                    required(data, "companyName"), required(data, "position"),
                    toStringList(data.get("certifiedAircraftModelIds")),
                    PilotStatus.valueOf(Objects.toString(data.getOrDefault("pilotStatus", "ACTIVE")).toUpperCase(Locale.ROOT)));
            case "FLIGHT_CONTROL_OPERATOR" ->
                    new FlightControlOperator(email, name, phone, security, skills, status,
                            required(data, "code"), required(data, "position"));
            case "AIR_CONTROL_AREA_COLLABORATOR" ->
                    new AirControlAreaCollaborator(email, name, phone, security, skills, status,
                            required(data, "code"), required(data, "position"));
            case "WEATHER_PERSON" ->
                    new WeatherPerson(email, name, phone, security, skills, status, required(data, "designation"));
            default -> throw new IllegalArgumentException("Unsupported role: " + role);
        };
    }

    private Role mapRole(final String role) {
        return switch (role.toUpperCase(Locale.ROOT)) {
            case "ADMIN" -> AiControlRoles.ADMIN;
            case "BACKOFFICE_OPERATOR" -> AiControlRoles.BACKOFFICE_OPERATOR;
            case "WEATHER_PERSON" -> AiControlRoles.WEATHER_PERSON;
            case "FLIGHT_CONTROL_OPERATOR" -> AiControlRoles.FLIGHT_CONTROL_OPERATOR;
            case "AIR_CONTROL_AREA_COLLABORATOR" -> AiControlRoles.AIR_CONTROL_AREA_COLLABORATOR;
            case "AIR_TRANSPORT_COMPANY_COLLABORATOR" -> AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR;
            case "PILOT" -> AiControlRoles.PILOT;
            default -> throw new IllegalArgumentException("Unsupported role: " + role);
        };
    }

    private String required(final Map<String, Object> data, final String key) {
        final Object value = data.get(key);
        if (value == null || Objects.toString(value).isBlank()) {
            throw new IllegalArgumentException("Missing required role-specific data: " + key);
        }
        return Objects.toString(value).trim();
    }

    @SuppressWarnings("unchecked")
    private List<String> toStringList(final Object source) {
        if (source == null) {
            return List.of();
        }
        if (source instanceof List<?> list) {
            final List<String> result = new ArrayList<>();
            for (final Object item : list) {
                result.add(Objects.toString(item));
            }
            return result;
        }
        return Arrays.stream(Objects.toString(source).split(","))
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .toList();
    }
}
