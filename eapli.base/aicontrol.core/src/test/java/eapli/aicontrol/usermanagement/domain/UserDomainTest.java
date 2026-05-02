package eapli.aicontrol.usermanagement.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserDomainTest {

    @Test
    @DisplayName("reject aggregate when email is null")
    void rejectNullEmail() {
        assertThrows(IllegalArgumentException.class, () -> new AdminUser(
                null,
                "Name",
                new PhoneNumber("+351912345678"),
                new SecurityClearance(LocalDate.now().plusYears(1)),
                new SkillsAssessment(LocalDate.now().minusMonths(6)),
                UserStatus.ACTIVE,
                "GLOBAL"));
    }

    @Test
    @DisplayName("reject aggregate when phone is null")
    void rejectNullPhone() {
        assertThrows(IllegalArgumentException.class, () -> new AdminUser(
                new UserEmail("nop@aicontrol.local"),
                "Name",
                null,
                new SecurityClearance(LocalDate.now().plusYears(1)),
                new SkillsAssessment(LocalDate.now().minusMonths(6)),
                UserStatus.ACTIVE,
                "GLOBAL"));
    }

    @Test
    @DisplayName("pilot accessors return trimmed construction values")
    void pilotAccessorsReturnValues() {
        final Pilot pilot = new Pilot(
                new UserEmail("pi@aicontrol.local"),
                "Pilot Name",
                new PhoneNumber("+351923456789"),
                new SecurityClearance(LocalDate.now().plusYears(1)),
                new SkillsAssessment(LocalDate.now().minusMonths(6)),
                UserStatus.ACTIVE,
                "  ALSafe Air  ",
                " Captain ",
                List.of("A320"),
                PilotStatus.INACTIVE);
        assertEquals("ALSafe Air", pilot.companyName());
        assertEquals("Captain", pilot.position());
        assertEquals(List.of("A320"), pilot.certifiedAircraftModelIds());
        assertEquals(PilotStatus.INACTIVE, pilot.pilotStatus());
    }

    @Test
    @DisplayName("reject admin user with empty name")
    void rejectAdminWithEmptyName() {
        assertThrows(IllegalArgumentException.class, () -> new AdminUser(
                new UserEmail("admin@aicontrol.local"),
                " ",
                new PhoneNumber("+351912345678"),
                new SecurityClearance(LocalDate.now().plusYears(1)),
                new SkillsAssessment(LocalDate.now().minusMonths(6)),
                UserStatus.ACTIVE,
                "GLOBAL"
        ));
    }

    @Test
    @DisplayName("reject pilot without certified aircraft models")
    void rejectPilotWithoutCertifications() {
        assertThrows(IllegalArgumentException.class, () -> new Pilot(
                new UserEmail("pilot@aicontrol.local"),
                "Pilot User",
                new PhoneNumber("+351923456789"),
                new SecurityClearance(LocalDate.now().plusYears(1)),
                new SkillsAssessment(LocalDate.now().minusMonths(6)),
                UserStatus.ACTIVE,
                "ALSafe Air",
                "Captain",
                List.of(),
                PilotStatus.ACTIVE
        ));
    }

    @Test
    @DisplayName("accept valid pilot aggregate")
    void acceptValidPilot() {
        assertDoesNotThrow(() -> new Pilot(
                new UserEmail("pilot@aicontrol.local"),
                "Pilot User",
                new PhoneNumber("+351923456789"),
                new SecurityClearance(LocalDate.now().plusYears(1)),
                new SkillsAssessment(LocalDate.now().minusMonths(6)),
                UserStatus.ACTIVE,
                "ALSafe Air",
                "Captain",
                List.of("A320"),
                PilotStatus.ACTIVE
        ));
    }

    @Test
    @DisplayName("reject user with past security clearance date")
    void rejectPastSecurityClearanceDate() {
        assertThrows(IllegalArgumentException.class, () -> new SecurityClearance(LocalDate.now().minusDays(1)));
    }

    @Test
    @DisplayName("reject user with obsolete skills assessment")
    void rejectObsoleteSkillsAssessment() {
        assertThrows(IllegalArgumentException.class, () -> new AdminUser(
                new UserEmail("admin@aicontrol.local"),
                "Admin User",
                new PhoneNumber("+351912345678"),
                new SecurityClearance(LocalDate.now().plusYears(1)),
                new SkillsAssessment(LocalDate.now().minusYears(50)),
                UserStatus.ACTIVE,
                "GLOBAL"
        ));
    }

    @Test
    @DisplayName("reject weather person without designation")
    void rejectWeatherPersonWithoutDesignation() {
        assertThrows(IllegalArgumentException.class, () -> new WeatherPerson(
                new UserEmail("wp@aicontrol.local"),
                "Weather Person",
                new PhoneNumber("+351978901234"),
                new SecurityClearance(LocalDate.now().plusYears(1)),
                new SkillsAssessment(LocalDate.now().minusMonths(8)),
                UserStatus.ACTIVE,
                " "
        ));
    }

    @Test
    @DisplayName("reject flight control operator without area code")
    void rejectFlightControlOperatorWithoutCode() {
        assertThrows(IllegalArgumentException.class, () -> new FlightControlOperator(
                new UserEmail("fco@aicontrol.local"),
                "Flight Controller",
                new PhoneNumber("+351945678901"),
                new SecurityClearance(LocalDate.now().plusYears(1)),
                new SkillsAssessment(LocalDate.now().minusMonths(6)),
                UserStatus.ACTIVE,
                "",
                "Tower"
        ));
    }

    @Test
    @DisplayName("default null user status to ACTIVE for aggregate root")
    void defaultNullUserStatusToActive() {
        final AdminUser user = new AdminUser(
                new UserEmail("st@aicontrol.local"),
                "Status User",
                new PhoneNumber("+351912345678"),
                new SecurityClearance(LocalDate.now().plusYears(1)),
                new SkillsAssessment(LocalDate.now().minusMonths(6)),
                null,
                "GLOBAL");
        assertEquals(UserStatus.ACTIVE, user.status());
    }

    @Test
    @DisplayName("default null pilot status to ACTIVE")
    void defaultNullPilotStatusToActive() {
        final Pilot pilot = new Pilot(
                new UserEmail("p2@aicontrol.local"),
                "Pilot User",
                new PhoneNumber("+351923456789"),
                new SecurityClearance(LocalDate.now().plusYears(1)),
                new SkillsAssessment(LocalDate.now().minusMonths(6)),
                UserStatus.ACTIVE,
                "ALSafe Air",
                "Captain",
                List.of("A320"),
                null);
        assertEquals(PilotStatus.ACTIVE, pilot.pilotStatus());
    }

    @Test
    @DisplayName("reject backoffice operator without operation scope")
    void rejectBackofficeOperatorWithoutScope() {
        assertThrows(IllegalArgumentException.class, () -> new BackofficeOperatorUser(
                new UserEmail("bo@aicontrol.local"),
                "Operator",
                new PhoneNumber("+351912345678"),
                new SecurityClearance(LocalDate.now().plusYears(1)),
                new SkillsAssessment(LocalDate.now().minusMonths(6)),
                UserStatus.ACTIVE,
                " "));
    }

    @Test
    @DisplayName("reject air transport collaborator without company")
    void rejectAtccWithoutCompany() {
        assertThrows(IllegalArgumentException.class, () -> new AirTransportCompanyCollaborator(
                new UserEmail("atcc@aicontrol.local"),
                "Collaborator",
                new PhoneNumber("+351934567890"),
                new SecurityClearance(LocalDate.now().plusYears(1)),
                new SkillsAssessment(LocalDate.now().minusMonths(6)),
                UserStatus.ACTIVE,
                "",
                "Dispatcher"));
    }

    @Test
    @DisplayName("accept air control area collaborator with valid area code")
    void acceptAirControlAreaCollaborator() {
        assertDoesNotThrow(() -> new AirControlAreaCollaborator(
                new UserEmail("aca@aicontrol.local"),
                "Area Staff",
                new PhoneNumber("+351945678901"),
                new SecurityClearance(LocalDate.now().plusYears(1)),
                new SkillsAssessment(LocalDate.now().minusMonths(6)),
                UserStatus.ACTIVE,
                "OPO-CTR",
                "Coordinator"));
    }

    @Test
    @DisplayName("security clearance becomes invalid when clock passes expiry")
    void securityClearanceInvalidAfterExpiry() {
        DomainClock.setClock(Clock.fixed(
                Instant.parse("2026-01-10T12:00:00Z"),
                ZoneId.of("UTC")));
        try {
            final AdminUser user = new AdminUser(
                    new UserEmail("exp@aicontrol.local"),
                    "Expiry User",
                    new PhoneNumber("+351912345678"),
                    new SecurityClearance(LocalDate.of(2026, 6, 1)),
                    new SkillsAssessment(LocalDate.of(2025, 1, 1)),
                    UserStatus.ACTIVE,
                    "GLOBAL");
            assertTrue(user.isSecurityClearanceValid());
            DomainClock.setClock(Clock.fixed(
                    Instant.parse("2026-06-15T12:00:00Z"),
                    ZoneId.of("UTC")));
            assertFalse(user.isSecurityClearanceValid());
        } finally {
            DomainClock.reset();
        }
    }

    @Test
    @DisplayName("skills assessment becomes overdue when clock advances beyond five years")
    void skillsAssessmentExpiredAfterClockAdvances() {
        DomainClock.setClock(Clock.fixed(
                Instant.parse("2021-06-15T12:00:00Z"),
                ZoneId.of("UTC")));
        try {
            final AdminUser user = new AdminUser(
                    new UserEmail("skl@aicontrol.local"),
                    "Skills User",
                    new PhoneNumber("+351912345678"),
                    new SecurityClearance(LocalDate.of(2030, 1, 1)),
                    new SkillsAssessment(LocalDate.of(2020, 6, 1)),
                    UserStatus.ACTIVE,
                    "GLOBAL");
            assertFalse(user.isSkillsAssessmentExpired());
            DomainClock.setClock(Clock.fixed(
                    Instant.parse("2026-06-15T12:00:00Z"),
                    ZoneId.of("UTC")));
            assertTrue(user.isSkillsAssessmentExpired());
        } finally {
            DomainClock.reset();
        }
    }

    @Test
    @DisplayName("security clearance validity follows domain clock")
    void securityClearanceValidityUsesDomainClock() {
        DomainClock.setClock(Clock.fixed(
                Instant.parse("2026-05-02T12:00:00Z"),
                ZoneId.of("UTC")));
        try {
            final AdminUser valid = new AdminUser(
                    new UserEmail("clock@aicontrol.local"),
                    "Clock User",
                    new PhoneNumber("+351912345678"),
                    new SecurityClearance(LocalDate.of(2026, 6, 1)),
                    new SkillsAssessment(LocalDate.of(2025, 1, 1)),
                    UserStatus.ACTIVE,
                    "GLOBAL");
            assertTrue(valid.isSecurityClearanceValid());
        } finally {
            DomainClock.reset();
        }
    }

    @Test
    @DisplayName("admin and backoffice accessors return trimmed scope")
    void adminAndBackofficeAccessors() {
        final AdminUser admin = new AdminUser(
                new UserEmail("admin2@aicontrol.local"),
                "  Admin  User  ",
                new PhoneNumber("+351912345678"),
                new SecurityClearance(LocalDate.now().plusYears(1)),
                new SkillsAssessment(LocalDate.now().minusMonths(1)),
                UserStatus.ACTIVE,
                "  GLOBAL  ");
        assertEquals("GLOBAL", admin.adminScope());
        assertEquals("Admin  User", admin.name());
        assertEquals("admin2@aicontrol.local", admin.email().address());

        final BackofficeOperatorUser bo = new BackofficeOperatorUser(
                new UserEmail("bo2@aicontrol.local"),
                "Backoffice User",
                new PhoneNumber("+351912345679"),
                new SecurityClearance(LocalDate.now().plusYears(1)),
                new SkillsAssessment(LocalDate.now().minusMonths(1)),
                UserStatus.ACTIVE,
                "  OPS  ");
        assertEquals("OPS", bo.operationScope());
        assertEquals("+351912345679", bo.phone().number());
    }

    @Test
    @DisplayName("specialized user accessors return trimmed values")
    void specializedUserAccessors() {
        final AirTransportCompanyCollaborator atcc = new AirTransportCompanyCollaborator(
                new UserEmail("atcc2@aicontrol.local"),
                "ATCC User",
                new PhoneNumber("+351934567890"),
                new SecurityClearance(LocalDate.now().plusYears(1)),
                new SkillsAssessment(LocalDate.now().minusMonths(1)),
                UserStatus.ACTIVE,
                "  ALSafe Air  ",
                "  Dispatcher  ");
        assertEquals("ALSafe Air", atcc.companyName());
        assertEquals("Dispatcher", atcc.position());

        final AirControlAreaCollaborator acac = new AirControlAreaCollaborator(
                new UserEmail("acac2@aicontrol.local"),
                "ACAC User",
                new PhoneNumber("+351945678901"),
                new SecurityClearance(LocalDate.now().plusYears(1)),
                new SkillsAssessment(LocalDate.now().minusMonths(1)),
                UserStatus.ACTIVE,
                "  OPO-CTR  ",
                "  Coordinator  ");
        assertEquals("OPO-CTR", acac.code());
        assertEquals("Coordinator", acac.position());

        final FlightControlOperator fco = new FlightControlOperator(
                new UserEmail("fco2@aicontrol.local"),
                "FCO User",
                new PhoneNumber("+351945678902"),
                new SecurityClearance(LocalDate.now().plusYears(1)),
                new SkillsAssessment(LocalDate.now().minusMonths(1)),
                UserStatus.ACTIVE,
                "  NTH-01  ",
                "  Tower  ");
        assertEquals("NTH-01", fco.code());
        assertEquals("Tower", fco.position());

        final WeatherPerson weather = new WeatherPerson(
                new UserEmail("weather2@aicontrol.local"),
                "Weather User",
                new PhoneNumber("+351978901234"),
                new SecurityClearance(LocalDate.now().plusYears(1)),
                new SkillsAssessment(LocalDate.now().minusMonths(1)),
                UserStatus.ACTIVE,
                "  Meteorologist  ");
        assertEquals("Meteorologist", weather.designation());
    }
}
