package eapli.aicontrol.usermanagement.application;

import eapli.aicontrol.usermanagement.domain.*;
import eapli.aicontrol.usermanagement.repositories.BackofficeUserRepository;
import eapli.aicontrol.usermanagement.repositories.DomainUserRepository;
import eapli.framework.infrastructure.authz.application.UserManagementService;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RegisterUserServiceTest {

    private static final LocalDate SEC = LocalDate.now().plusYears(1);
    private static final LocalDate SKILLS = LocalDate.now().minusMonths(6);

    @Test
    @DisplayName("register admin persists domain user and creates framework user")
    void registerAdmin() {
        final BackofficeUserRepository br = mock(BackofficeUserRepository.class);
        final DomainUserRepository dr = mock(DomainUserRepository.class);
        final UserManagementService us = mock(UserManagementService.class);
        when(br.existsByEmail(any(UserEmail.class))).thenReturn(false);
        when(dr.existsByEmail(any(UserEmail.class))).thenReturn(false);
        when(br.existsByUsername("admin")).thenReturn(false);
        when(us.registerNewUser(any(), any(), any(), any(), any(), anySet())).thenReturn(mock(SystemUser.class));
        when(dr.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        final RegisterUserService svc = new RegisterUserService(br, dr, us);
        final User u = svc.registerUser(
                "admin@aicontrol.local",
                "Admin Person",
                "+351912345678",
                SEC,
                SKILLS,
                "ADMIN",
                Map.of("adminScope", "GLOBAL"));

        assertInstanceOf(AdminUser.class, u);
    }

    @Test
    @DisplayName("reject duplicate email in backoffice")
    void rejectDuplicate() {
        final BackofficeUserRepository br = mock(BackofficeUserRepository.class);
        final DomainUserRepository dr = mock(DomainUserRepository.class);
        final UserManagementService us = mock(UserManagementService.class);
        when(br.existsByEmail(any(UserEmail.class))).thenReturn(true);

        final RegisterUserService svc = new RegisterUserService(br, dr, us);
        assertThrows(IllegalArgumentException.class, () -> svc.registerUser(
                "x@aicontrol.local", "N", "+351912345678",
                SEC, SKILLS,
                "ADMIN", Map.of("adminScope", "G")));
    }

    @Test
    @DisplayName("reject duplicate email in domain repository only")
    void rejectDuplicateDomainOnly() {
        final BackofficeUserRepository br = mock(BackofficeUserRepository.class);
        final DomainUserRepository dr = mock(DomainUserRepository.class);
        final UserManagementService us = mock(UserManagementService.class);
        when(br.existsByEmail(any(UserEmail.class))).thenReturn(false);
        when(dr.existsByEmail(any(UserEmail.class))).thenReturn(true);

        final RegisterUserService svc = new RegisterUserService(br, dr, us);
        assertThrows(IllegalArgumentException.class, () -> svc.registerUser(
                "dup@aicontrol.local", "N", "+351912345678",
                SEC, SKILLS,
                "ADMIN", Map.of("adminScope", "G")));
    }

    @Test
    @DisplayName("register backoffice operator")
    void registerBackofficeOperator() {
        final BackofficeUserRepository br = mock(BackofficeUserRepository.class);
        final DomainUserRepository dr = mock(DomainUserRepository.class);
        final UserManagementService us = mock(UserManagementService.class);
        stubNoCollision(br, dr, us, "bo@aicontrol.local", "bo");
        when(dr.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        final RegisterUserService svc = new RegisterUserService(br, dr, us);
        final User u = svc.registerUser(
                "bo@aicontrol.local",
                "Back Office",
                "+351912345678",
                SEC,
                SKILLS,
                "BACKOFFICE_OPERATOR",
                Map.of("operationScope", "OPS"));

        assertInstanceOf(BackofficeOperatorUser.class, u);
    }

    @Test
    @DisplayName("register air transport company collaborator")
    void registerAtcc() {
        final BackofficeUserRepository br = mock(BackofficeUserRepository.class);
        final DomainUserRepository dr = mock(DomainUserRepository.class);
        final UserManagementService us = mock(UserManagementService.class);
        stubNoCollision(br, dr, us, "atcc@aicontrol.local", "atcc");
        when(dr.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        final RegisterUserService svc = new RegisterUserService(br, dr, us);
        final User u = svc.registerUser(
                "atcc@aicontrol.local",
                "ATCC User",
                "+351912345678",
                SEC,
                SKILLS,
                "AIR_TRANSPORT_COMPANY_COLLABORATOR",
                Map.of("companyName", "ACME", "position", "Agent"));

        assertInstanceOf(AirTransportCompanyCollaborator.class, u);
    }

    @Test
    @DisplayName("register pilot with comma-separated aircraft ids and inactive status")
    void registerPilotCommaAndStatus() {
        final BackofficeUserRepository br = mock(BackofficeUserRepository.class);
        final DomainUserRepository dr = mock(DomainUserRepository.class);
        final UserManagementService us = mock(UserManagementService.class);
        stubNoCollision(br, dr, us, "p1@aicontrol.local", "p1");
        when(dr.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        final RegisterUserService svc = new RegisterUserService(br, dr, us);
        final User u = svc.registerUser(
                "p1@aicontrol.local",
                "Pilot One",
                "+351912345678",
                SEC,
                SKILLS,
                "PILOT",
                Map.of(
                        "companyName", "ACME",
                        "position", "Captain",
                        "certifiedAircraftModelIds", " A320 , B737 ",
                        "pilotStatus", "INACTIVE"));

        assertInstanceOf(Pilot.class, u);
    }

    @Test
    @DisplayName("register pilot with list of certified model ids")
    void registerPilotListIds() {
        final BackofficeUserRepository br = mock(BackofficeUserRepository.class);
        final DomainUserRepository dr = mock(DomainUserRepository.class);
        final UserManagementService us = mock(UserManagementService.class);
        stubNoCollision(br, dr, us, "p2@aicontrol.local", "p2");
        when(dr.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        final RegisterUserService svc = new RegisterUserService(br, dr, us);
        final User u = svc.registerUser(
                "p2@aicontrol.local",
                "Pilot Two",
                "+351912345678",
                SEC,
                SKILLS,
                "PILOT",
                Map.of(
                        "companyName", "ACME",
                        "position", "FO",
                        "certifiedAircraftModelIds", List.of("M1", "M2")));

        assertInstanceOf(Pilot.class, u);
    }

    @Test
    @DisplayName("register flight control operator")
    void registerFco() {
        final BackofficeUserRepository br = mock(BackofficeUserRepository.class);
        final DomainUserRepository dr = mock(DomainUserRepository.class);
        final UserManagementService us = mock(UserManagementService.class);
        stubNoCollision(br, dr, us, "fco@aicontrol.local", "fco");
        when(dr.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        final RegisterUserService svc = new RegisterUserService(br, dr, us);
        final User u = svc.registerUser(
                "fco@aicontrol.local",
                "FCO User",
                "+351912345678",
                SEC,
                SKILLS,
                "FLIGHT_CONTROL_OPERATOR",
                Map.of("code", "F01", "position", "Desk"));

        assertInstanceOf(FlightControlOperator.class, u);
    }

    @Test
    @DisplayName("register air control area collaborator")
    void registerAcac() {
        final BackofficeUserRepository br = mock(BackofficeUserRepository.class);
        final DomainUserRepository dr = mock(DomainUserRepository.class);
        final UserManagementService us = mock(UserManagementService.class);
        stubNoCollision(br, dr, us, "acac@aicontrol.local", "acac");
        when(dr.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        final RegisterUserService svc = new RegisterUserService(br, dr, us);
        final User u = svc.registerUser(
                "acac@aicontrol.local",
                "ACAC User",
                "+351912345678",
                SEC,
                SKILLS,
                "AIR_CONTROL_AREA_COLLABORATOR",
                Map.of("code", "A01", "position", "Coord"));

        assertInstanceOf(AirControlAreaCollaborator.class, u);
    }

    @Test
    @DisplayName("register weather person")
    void registerWeather() {
        final BackofficeUserRepository br = mock(BackofficeUserRepository.class);
        final DomainUserRepository dr = mock(DomainUserRepository.class);
        final UserManagementService us = mock(UserManagementService.class);
        stubNoCollision(br, dr, us, "wx@aicontrol.local", "wx");
        when(dr.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        final RegisterUserService svc = new RegisterUserService(br, dr, us);
        final User u = svc.registerUser(
                "wx@aicontrol.local",
                "Wx User",
                "+351912345678",
                SEC,
                SKILLS,
                "WEATHER_PERSON",
                Map.of("designation", "Meteo"));

        assertInstanceOf(WeatherPerson.class, u);
    }

    @Test
    @DisplayName("reject unsupported role")
    void rejectUnsupportedRole() {
        final BackofficeUserRepository br = mock(BackofficeUserRepository.class);
        final DomainUserRepository dr = mock(DomainUserRepository.class);
        final UserManagementService us = mock(UserManagementService.class);
        when(br.existsByEmail(any(UserEmail.class))).thenReturn(false);
        when(dr.existsByEmail(any(UserEmail.class))).thenReturn(false);

        final RegisterUserService svc = new RegisterUserService(br, dr, us);
        assertThrows(IllegalArgumentException.class, () -> svc.registerUser(
                "bad@aicontrol.local", "X", "+351912345678",
                SEC, SKILLS,
                "NOT_A_ROLE", Map.of()));
    }

    @Test
    @DisplayName("reject missing admin scope")
    void rejectMissingAdminScope() {
        final BackofficeUserRepository br = mock(BackofficeUserRepository.class);
        final DomainUserRepository dr = mock(DomainUserRepository.class);
        final UserManagementService us = mock(UserManagementService.class);
        when(br.existsByEmail(any(UserEmail.class))).thenReturn(false);
        when(dr.existsByEmail(any(UserEmail.class))).thenReturn(false);

        final RegisterUserService svc = new RegisterUserService(br, dr, us);
        assertThrows(IllegalArgumentException.class, () -> svc.registerUser(
                "adm2@aicontrol.local", "A", "+351912345678",
                SEC, SKILLS,
                "ADMIN", Map.of()));
    }

    @Test
    @DisplayName("role is matched case-insensitively")
    void roleCaseInsensitive() {
        final BackofficeUserRepository br = mock(BackofficeUserRepository.class);
        final DomainUserRepository dr = mock(DomainUserRepository.class);
        final UserManagementService us = mock(UserManagementService.class);
        stubNoCollision(br, dr, us, "lc@aicontrol.local", "lc");
        when(dr.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        final RegisterUserService svc = new RegisterUserService(br, dr, us);
        final User u = svc.registerUser(
                "lc@aicontrol.local",
                "Lower",
                "+351912345678",
                SEC,
                SKILLS,
                "weather_person",
                Map.of("designation", "Meteo"));

        assertInstanceOf(WeatherPerson.class, u);
    }

    @Test
    @DisplayName("null roleSpecificData uses empty map")
    void nullRoleData() {
        final BackofficeUserRepository br = mock(BackofficeUserRepository.class);
        final DomainUserRepository dr = mock(DomainUserRepository.class);
        final UserManagementService us = mock(UserManagementService.class);
        when(br.existsByEmail(any(UserEmail.class))).thenReturn(false);
        when(dr.existsByEmail(any(UserEmail.class))).thenReturn(false);

        final RegisterUserService svc = new RegisterUserService(br, dr, us);
        assertThrows(IllegalArgumentException.class, () -> svc.registerUser(
                "nullmap@aicontrol.local", "N", "+351912345678",
                SEC, SKILLS,
                "ADMIN", null));
    }

    @Test
    @DisplayName("unique username appends suffix when base is taken")
    void usernameCollisionUsesSuffix() {
        final BackofficeUserRepository br = mock(BackofficeUserRepository.class);
        final DomainUserRepository dr = mock(DomainUserRepository.class);
        final UserManagementService us = mock(UserManagementService.class);
        when(br.existsByEmail(any(UserEmail.class))).thenReturn(false);
        when(dr.existsByEmail(any(UserEmail.class))).thenReturn(false);
        when(br.existsByUsername("john")).thenReturn(true);
        when(br.existsByUsername("john1")).thenReturn(false);
        when(us.registerNewUser(any(), any(), any(), any(), any(), anySet())).thenReturn(mock(SystemUser.class));
        when(dr.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        final RegisterUserService svc = new RegisterUserService(br, dr, us);
        svc.registerUser(
                "john@aicontrol.local",
                "John",
                "+351912345678",
                SEC,
                SKILLS,
                "WEATHER_PERSON",
                Map.of("designation", "Wx"));

        verify(us).registerNewUser(
                eq("john1"),
                any(), any(), any(), any(), anySet());
    }

    @Test
    @DisplayName("framework user registration failure does not call deactivate")
    void frameworkRegistrationFailureDoesNotDeactivate() {
        final BackofficeUserRepository br = mock(BackofficeUserRepository.class);
        final DomainUserRepository dr = mock(DomainUserRepository.class);
        final UserManagementService us = mock(UserManagementService.class);
        stubNoCollision(br, dr, us, "fw@aicontrol.local", "fw");
        when(us.registerNewUser(any(), any(), any(), any(), any(), anySet()))
                .thenThrow(new RuntimeException("framework"));

        final RegisterUserService svc = new RegisterUserService(br, dr, us);
        assertThrows(RuntimeException.class, () -> svc.registerUser(
                "fw@aicontrol.local",
                "F",
                "+351912345678",
                SEC,
                SKILLS,
                "WEATHER_PERSON",
                Map.of("designation", "Wx")));

        verify(us, never()).deactivateUser(any());
    }

    @Test
    @DisplayName("deactivates framework user when domain save fails after registration")
    void compensateOnSaveFailure() {
        final BackofficeUserRepository br = mock(BackofficeUserRepository.class);
        final DomainUserRepository dr = mock(DomainUserRepository.class);
        final UserManagementService us = mock(UserManagementService.class);
        stubNoCollision(br, dr, us, "savefail@aicontrol.local", "savefail");
        final SystemUser created = mock(SystemUser.class);
        when(us.registerNewUser(any(), any(), any(), any(), any(), anySet())).thenReturn(created);
        when(dr.save(any(User.class))).thenThrow(new RuntimeException("persist"));
        when(us.deactivateUser(created)).thenReturn(created);

        final RegisterUserService svc = new RegisterUserService(br, dr, us);
        assertThrows(RuntimeException.class, () -> svc.registerUser(
                "savefail@aicontrol.local",
                "S",
                "+351912345678",
                SEC,
                SKILLS,
                "WEATHER_PERSON",
                Map.of("designation", "Wx")));

        verify(us).deactivateUser(created);
    }

    @Test
    @DisplayName("save failure still propagates when deactivate also fails")
    void compensateDeactivateFailureIgnored() {
        final BackofficeUserRepository br = mock(BackofficeUserRepository.class);
        final DomainUserRepository dr = mock(DomainUserRepository.class);
        final UserManagementService us = mock(UserManagementService.class);
        stubNoCollision(br, dr, us, "bothfail@aicontrol.local", "bothfail");
        final SystemUser created = mock(SystemUser.class);
        when(us.registerNewUser(any(), any(), any(), any(), any(), anySet())).thenReturn(created);
        when(dr.save(any(User.class))).thenThrow(new RuntimeException("persist"));
        when(us.deactivateUser(created)).thenThrow(new RuntimeException("deactivate failed"));

        final RegisterUserService svc = new RegisterUserService(br, dr, us);
        final RuntimeException ex = assertThrows(RuntimeException.class, () -> svc.registerUser(
                "bothfail@aicontrol.local",
                "S",
                "+351912345678",
                SEC,
                SKILLS,
                "WEATHER_PERSON",
                Map.of("designation", "Wx")));

        assertTrue(ex.getMessage().contains("persist"));
        verify(us).deactivateUser(created);
    }

    @Test
    @DisplayName("full name with single word yields hyphen as second name segment")
    void singleWordFullName() {
        final BackofficeUserRepository br = mock(BackofficeUserRepository.class);
        final DomainUserRepository dr = mock(DomainUserRepository.class);
        final UserManagementService us = mock(UserManagementService.class);
        stubNoCollision(br, dr, us, "single@aicontrol.local", "single");
        when(us.registerNewUser(any(), any(), any(), any(), any(), anySet())).thenReturn(mock(SystemUser.class));
        when(dr.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        final RegisterUserService svc = new RegisterUserService(br, dr, us);
        svc.registerUser(
                "single@aicontrol.local",
                "Onlyword",
                "+351912345678",
                SEC,
                SKILLS,
                "WEATHER_PERSON",
                Map.of("designation", "Wx"));

        verify(us).registerNewUser(
                any(), any(),
                eq("Onlyword"),
                eq("-"),
                any(), anySet());
    }

    @Test
    @DisplayName("blank full name is rejected")
    void blankNameRejected() {
        final BackofficeUserRepository br = mock(BackofficeUserRepository.class);
        final DomainUserRepository dr = mock(DomainUserRepository.class);
        final UserManagementService us = mock(UserManagementService.class);
        when(br.existsByEmail(any(UserEmail.class))).thenReturn(false);
        when(dr.existsByEmail(any(UserEmail.class))).thenReturn(false);
        when(br.existsByUsername("nm")).thenReturn(false);

        final RegisterUserService svc = new RegisterUserService(br, dr, us);
        assertThrows(IllegalArgumentException.class, () -> svc.registerUser(
                "nm@aicontrol.local",
                "   ",
                "+351912345678",
                SEC, SKILLS,
                "WEATHER_PERSON",
                Map.of("designation", "Wx")));
    }

    @Test
    @DisplayName("admin registration adds backoffice operator role to framework user")
    void adminAddsBackofficeRole() {
        final BackofficeUserRepository br = mock(BackofficeUserRepository.class);
        final DomainUserRepository dr = mock(DomainUserRepository.class);
        final UserManagementService us = mock(UserManagementService.class);
        when(br.existsByEmail(any(UserEmail.class))).thenReturn(false);
        when(dr.existsByEmail(any(UserEmail.class))).thenReturn(false);
        when(br.existsByUsername("adm3")).thenReturn(false);
        when(us.registerNewUser(any(), any(), any(), any(), any(), anySet())).thenReturn(mock(SystemUser.class));
        when(dr.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        final RegisterUserService svc = new RegisterUserService(br, dr, us);
        svc.registerUser(
                "adm3@aicontrol.local",
                "Admin Three",
                "+351912345678",
                SEC,
                SKILLS,
                "ADMIN",
                Map.of("adminScope", "GLOBAL"));

        verify(us).registerNewUser(
                eq("adm3"), any(), eq("Admin"), eq("Three"), eq("adm3@aicontrol.local"),
                ArgumentMatchers.argThat(roles -> roles.contains(AiControlRoles.ADMIN)
                        && roles.contains(AiControlRoles.BACKOFFICE_OPERATOR)));
    }

    private static void stubNoCollision(final BackofficeUserRepository br, final DomainUserRepository dr,
                                        final UserManagementService us,
                                        final String email, final String localPart) {
        when(br.existsByEmail(any(UserEmail.class))).thenReturn(false);
        when(dr.existsByEmail(any(UserEmail.class))).thenReturn(false);
        when(br.existsByUsername(localPart)).thenReturn(false);
        when(us.registerNewUser(any(), any(), any(), any(), any(), anySet())).thenReturn(mock(SystemUser.class));
    }
}
