package eapli.aicontrol.usermanagement.application;

import eapli.aicontrol.usermanagement.domain.AdminUser;
import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.aicontrol.usermanagement.domain.PhoneNumber;
import eapli.aicontrol.usermanagement.domain.SecurityClearance;
import eapli.aicontrol.usermanagement.domain.SkillsAssessment;
import eapli.aicontrol.usermanagement.domain.User;
import eapli.aicontrol.usermanagement.domain.UserEmail;
import eapli.aicontrol.usermanagement.domain.UserStatus;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RegisterUserControllerTest {

    @Test
    @DisplayName("delegates to service after ADMIN auth check")
    void delegatesAfterAuth() {
        final RegisterUserService service = mock(RegisterUserService.class);
        final AuthorizationService authz = mock(AuthorizationService.class);
        final RegisterUserController controller = new RegisterUserController(service, authz);
        final User expected = new AdminUser(
                new UserEmail("admin@aicontrol.local"),
                "Admin User",
                new PhoneNumber("+351912345678"),
                new SecurityClearance(LocalDate.now().plusYears(1)),
                new SkillsAssessment(LocalDate.now().minusMonths(6)),
                UserStatus.ACTIVE,
                "GLOBAL");

        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.ADMIN);
        when(service.registerUser(any(), any(), any(), any(), any(), any(), any())).thenReturn(expected);

        controller.registerUser(
                "admin@aicontrol.local",
                "Admin User",
                "+351912345678",
                LocalDate.now().plusYears(1),
                LocalDate.now().minusMonths(6),
                "ADMIN",
                Map.of("adminScope", "GLOBAL"));

        verify(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.ADMIN);
        verify(service).registerUser(
                eq("admin@aicontrol.local"),
                eq("Admin User"),
                eq("+351912345678"),
                any(),
                any(),
                eq("ADMIN"),
                eq(Map.of("adminScope", "GLOBAL")));
    }

    @Test
    @DisplayName("rejects null email before service")
    void rejectsNullEmail() {
        final RegisterUserService service = mock(RegisterUserService.class);
        final AuthorizationService authz = mock(AuthorizationService.class);
        final RegisterUserController controller = new RegisterUserController(service, authz);
        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.ADMIN);

        assertThrows(IllegalArgumentException.class, () -> controller.registerUser(
                null,
                "Name",
                "+351912345678",
                LocalDate.now().plusYears(1),
                LocalDate.now().minusMonths(6),
                "ADMIN",
                Map.of("adminScope", "GLOBAL")));
        verifyNoInteractions(service);
    }

    @Test
    @DisplayName("rejects null name before service")
    void rejectsNullName() {
        final RegisterUserService service = mock(RegisterUserService.class);
        final AuthorizationService authz = mock(AuthorizationService.class);
        final RegisterUserController controller = new RegisterUserController(service, authz);
        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.ADMIN);

        assertThrows(IllegalArgumentException.class, () -> controller.registerUser(
                "a@aicontrol.local",
                null,
                "+351912345678",
                LocalDate.now().plusYears(1),
                LocalDate.now().minusMonths(6),
                "ADMIN",
                Map.of("adminScope", "GLOBAL")));
        verifyNoInteractions(service);
    }

    @Test
    @DisplayName("rejects null phone before service")
    void rejectsNullPhone() {
        final RegisterUserService service = mock(RegisterUserService.class);
        final AuthorizationService authz = mock(AuthorizationService.class);
        final RegisterUserController controller = new RegisterUserController(service, authz);
        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.ADMIN);

        assertThrows(IllegalArgumentException.class, () -> controller.registerUser(
                "a@aicontrol.local",
                "Name",
                null,
                LocalDate.now().plusYears(1),
                LocalDate.now().minusMonths(6),
                "ADMIN",
                Map.of("adminScope", "GLOBAL")));
        verifyNoInteractions(service);
    }

    @Test
    @DisplayName("rejects blank email before service")
    void rejectsBlankEmail() {
        final RegisterUserService service = mock(RegisterUserService.class);
        final AuthorizationService authz = mock(AuthorizationService.class);
        final RegisterUserController controller = new RegisterUserController(service, authz);
        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.ADMIN);

        assertThrows(IllegalArgumentException.class, () -> controller.registerUser(
                " ",
                "Name",
                "+351912345678",
                LocalDate.now().plusYears(1),
                LocalDate.now().minusMonths(6),
                "ADMIN",
                Map.of("adminScope", "GLOBAL")));
    }

    @Test
    @DisplayName("rejects blank name before service")
    void rejectsBlankName() {
        final RegisterUserService service = mock(RegisterUserService.class);
        final AuthorizationService authz = mock(AuthorizationService.class);
        final RegisterUserController controller = new RegisterUserController(service, authz);
        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.ADMIN);

        assertThrows(IllegalArgumentException.class, () -> controller.registerUser(
                "a@aicontrol.local",
                "  ",
                "+351912345678",
                LocalDate.now().plusYears(1),
                LocalDate.now().minusMonths(6),
                "ADMIN",
                Map.of("adminScope", "GLOBAL")));
        verify(service, never()).registerUser(any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    @DisplayName("rejects blank phone before service")
    void rejectsBlankPhone() {
        final RegisterUserService service = mock(RegisterUserService.class);
        final AuthorizationService authz = mock(AuthorizationService.class);
        final RegisterUserController controller = new RegisterUserController(service, authz);
        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.ADMIN);

        assertThrows(IllegalArgumentException.class, () -> controller.registerUser(
                "a@aicontrol.local",
                "Name",
                " ",
                LocalDate.now().plusYears(1),
                LocalDate.now().minusMonths(6),
                "ADMIN",
                Map.of("adminScope", "GLOBAL")));
        verify(service, never()).registerUser(any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    @DisplayName("rejects blank role before service")
    void rejectsBlankRole() {
        final RegisterUserService service = mock(RegisterUserService.class);
        final AuthorizationService authz = mock(AuthorizationService.class);
        final RegisterUserController controller = new RegisterUserController(service, authz);
        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.ADMIN);

        assertThrows(IllegalArgumentException.class, () -> controller.registerUser(
                "a@aicontrol.local",
                "Name",
                "+351912345678",
                LocalDate.now().plusYears(1),
                LocalDate.now().minusMonths(6),
                "  ",
                Map.of("adminScope", "GLOBAL")));
        verify(service, never()).registerUser(any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    @DisplayName("rejects null security clearance date")
    void rejectsNullSecExpiry() {
        final RegisterUserService service = mock(RegisterUserService.class);
        final AuthorizationService authz = mock(AuthorizationService.class);
        final RegisterUserController controller = new RegisterUserController(service, authz);
        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.ADMIN);

        assertThrows(NullPointerException.class, () -> controller.registerUser(
                "a@aicontrol.local",
                "Name",
                "+351912345678",
                null,
                LocalDate.now().minusMonths(6),
                "ADMIN",
                Map.of("adminScope", "GLOBAL")));
        verify(service, never()).registerUser(any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    @DisplayName("rejects null skills assessment date")
    void rejectsNullSkillsDate() {
        final RegisterUserService service = mock(RegisterUserService.class);
        final AuthorizationService authz = mock(AuthorizationService.class);
        final RegisterUserController controller = new RegisterUserController(service, authz);
        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.ADMIN);

        assertThrows(NullPointerException.class, () -> controller.registerUser(
                "a@aicontrol.local",
                "Name",
                "+351912345678",
                LocalDate.now().plusYears(1),
                null,
                "ADMIN",
                Map.of("adminScope", "GLOBAL")));
        verify(service, never()).registerUser(any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    @DisplayName("trims inputs and uppercases role before delegating")
    void trimsAndUppercasesRole() {
        final RegisterUserService service = mock(RegisterUserService.class);
        final AuthorizationService authz = mock(AuthorizationService.class);
        final RegisterUserController controller = new RegisterUserController(service, authz);
        final User expected = new AdminUser(
                new UserEmail("trim@aicontrol.local"),
                "Trim User",
                new PhoneNumber("+351912345678"),
                new SecurityClearance(LocalDate.now().plusYears(1)),
                new SkillsAssessment(LocalDate.now().minusMonths(6)),
                UserStatus.ACTIVE,
                "GLOBAL");

        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.ADMIN);
        when(service.registerUser(any(), any(), any(), any(), any(), any(), any())).thenReturn(expected);

        controller.registerUser(
                "  trim@aicontrol.local  ",
                "  Trim User  ",
                "  +351912345678  ",
                LocalDate.now().plusYears(1),
                LocalDate.now().minusMonths(6),
                "  admin  ",
                Map.of("adminScope", "GLOBAL"));

        verify(service).registerUser(
                eq("trim@aicontrol.local"),
                eq("Trim User"),
                eq("+351912345678"),
                any(),
                any(),
                eq("ADMIN"),
                eq(Map.of("adminScope", "GLOBAL")));
    }

    @Test
    @DisplayName("null roleSpecificData becomes empty map for service")
    void nullRoleDataPassesEmptyMap() {
        final RegisterUserService service = mock(RegisterUserService.class);
        final AuthorizationService authz = mock(AuthorizationService.class);
        final RegisterUserController controller = new RegisterUserController(service, authz);
        final User expected = new AdminUser(
                new UserEmail("nullmap@aicontrol.local"),
                "U",
                new PhoneNumber("+351912345678"),
                new SecurityClearance(LocalDate.now().plusYears(1)),
                new SkillsAssessment(LocalDate.now().minusMonths(6)),
                UserStatus.ACTIVE,
                "GLOBAL");

        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.ADMIN);
        when(service.registerUser(any(), any(), any(), any(), any(), any(), any())).thenReturn(expected);

        controller.registerUser(
                "nullmap@aicontrol.local",
                "U",
                "+351912345678",
                LocalDate.now().plusYears(1),
                LocalDate.now().minusMonths(6),
                "ADMIN",
                null);

        verify(service).registerUser(
                eq("nullmap@aicontrol.local"),
                eq("U"),
                eq("+351912345678"),
                any(),
                any(),
                eq("ADMIN"),
                eq(Map.of()));
    }
}
