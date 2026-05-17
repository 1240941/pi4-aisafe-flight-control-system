package eapli.aicontrol.usermanagement.domain;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class UserEntityCoverageTest {

    @AfterEach
    void cleanupClock() {
        DomainClock.reset();
    }

    @Test
    void embeddablesSupportEqualityHashCodeAndToString() {
        final PhoneNumber p1 = new PhoneNumber("+351912345678");
        final PhoneNumber p2 = new PhoneNumber("+351 912 345 678");
        assertEquals(p1, p2);
        assertEquals(p1.hashCode(), p2.hashCode());
        assertTrue(p1.toString().contains("+351912345678"));

        final SecurityClearance s1 = new SecurityClearance(LocalDate.now().plusDays(10));
        final SecurityClearance s2 = new SecurityClearance(LocalDate.now().plusDays(10));
        assertEquals(s1, s2);
        assertEquals(s1.hashCode(), s2.hashCode());
        assertTrue(s1.toString().contains("expiryDate"));

        final SkillsAssessment a1 = new SkillsAssessment(LocalDate.now().minusDays(1));
        final SkillsAssessment a2 = new SkillsAssessment(LocalDate.now().minusDays(1));
        assertEquals(a1, a2);
        assertEquals(a1.hashCode(), a2.hashCode());
        assertTrue(a1.toString().contains("lastAssessmentDate"));
    }

    @Test
    void ormProtectedConstructorsCanBeInvokedForEmbeddables() throws Exception {
        assertNotNull(newInstance(PhoneNumber.class));
        assertNotNull(newInstance(SecurityClearance.class));
        assertNotNull(newInstance(SkillsAssessment.class));
    }

    @Test
    void ormProtectedConstructorsCanBeInvokedForUserEntities() throws Exception {
        assertNotNull(newInstance(AdminUser.class));
        assertNotNull(newInstance(BackofficeOperatorUser.class));
        assertNotNull(newInstance(AirTransportCompanyCollaborator.class));
        assertNotNull(newInstance(Pilot.class));
        assertNotNull(newInstance(FlightControlOperator.class));
        assertNotNull(newInstance(AirControlAreaCollaborator.class));
        assertNotNull(newInstance(WeatherPerson.class));
    }

    @Test
    void rejectsMissingSecurityAndSkillsInBaseValidation() {
        final UserEmail email = new UserEmail("base@aicontrol.local");
        final PhoneNumber phone = new PhoneNumber("+351912345678");
        final SkillsAssessment skills = new SkillsAssessment(LocalDate.now().minusDays(20));
        final SecurityClearance security = new SecurityClearance(LocalDate.now().plusDays(20));

        assertThrows(IllegalArgumentException.class, () ->
                new AdminUser(email, "Name", phone, null, skills, UserStatus.ACTIVE, "GLOBAL"));
        assertThrows(IllegalArgumentException.class, () ->
                new AdminUser(email, "Name", phone, security, null, UserStatus.ACTIVE, "GLOBAL"));
    }

    @Test
    void specializedRolesRejectRemainingInvalidFields() {
        final UserEmail email = new UserEmail("roles@aicontrol.local");
        final PhoneNumber phone = new PhoneNumber("+351945678901");
        final SecurityClearance security = new SecurityClearance(LocalDate.now().plusDays(30));
        final SkillsAssessment skills = new SkillsAssessment(LocalDate.now().minusMonths(1));

        assertThrows(IllegalArgumentException.class, () -> new AirTransportCompanyCollaborator(
                email, "ATCC", phone, security, skills, UserStatus.ACTIVE, "Company", " "));
        assertThrows(IllegalArgumentException.class, () -> new FlightControlOperator(
                email, "FCO", phone, security, skills, UserStatus.ACTIVE, "NTH", " "));
        assertThrows(IllegalArgumentException.class, () -> new AirControlAreaCollaborator(
                email, "ACAC", phone, security, skills, UserStatus.ACTIVE, "OPO", " "));
        assertThrows(IllegalArgumentException.class, () -> new Pilot(
                email, "Pilot", phone, security, skills, UserStatus.ACTIVE, " ",
                "Captain", List.of("A320"), PilotStatus.ACTIVE));
        assertThrows(IllegalArgumentException.class, () -> new Pilot(
                email, "Pilot", phone, security, skills, UserStatus.ACTIVE, "AISafe",
                " ", List.of("A320"), PilotStatus.ACTIVE));
    }

    private static <T> T newInstance(final Class<T> type) throws Exception {
        final Constructor<T> ctor = type.getDeclaredConstructor();
        ctor.setAccessible(true);
        return ctor.newInstance();
    }
}
