package eapli.aicontrol.persistence.impl.jpa;

import eapli.aicontrol.usermanagement.domain.Pilot;
import eapli.aicontrol.usermanagement.domain.PilotStatus;
import eapli.aicontrol.usermanagement.domain.SecurityClearance;
import eapli.aicontrol.usermanagement.domain.SkillsAssessment;
import eapli.aicontrol.usermanagement.domain.UserEmail;
import eapli.aicontrol.usermanagement.domain.UserStatus;
import eapli.aicontrol.usermanagement.domain.PhoneNumber;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class JpaDomainUserRepositoryTest {

    private JpaDomainUserRepository repository;

    @BeforeEach
    void setup() {
        repository = new JpaDomainUserRepository();
        repository.deleteAllForTests();
    }

    @Test
    void findPilotByEmailReturnsSavedPilot() {
        final Pilot pilot = new Pilot(
                new UserEmail("pilot@aisafe.com"),
                "Demo Pilot",
                new PhoneNumber("+351977777777"),
                new SecurityClearance(LocalDate.now().plusYears(2)),
                new SkillsAssessment(LocalDate.now().minusMonths(3)),
                UserStatus.ACTIVE,
                "AISafe",
                "Captain",
                List.of("737-800"),
                PilotStatus.ACTIVE);
        repository.save(pilot);

        final Optional<Pilot> found = repository.findPilotByEmail("pilot@aisafe.com");
        assertTrue(found.isPresent());
        assertEquals("AISafe", found.orElseThrow().companyName());
        assertEquals(PilotStatus.ACTIVE, found.orElseThrow().pilotStatus());
        assertTrue(repository.existsByEmail(new UserEmail("pilot@aisafe.com")));
    }

    @Test
    void hasValidSecurityClearanceForUserEmail() {
        repository.save(new Pilot(
                new UserEmail("atcc@aisafe.com"), "ATCC", new PhoneNumber("+351900000003"),
                new SecurityClearance(LocalDate.now().plusYears(2)), new SkillsAssessment(LocalDate.now().minusMonths(1)),
                UserStatus.ACTIVE, "AISafe", "Captain", List.of("737-800"), PilotStatus.ACTIVE));
        assertTrue(repository.hasValidSecurityClearanceForUserEmail("atcc@aisafe.com"));
        assertFalse(repository.hasValidSecurityClearanceForUserEmail("missing@aisafe.com"));
    }
}
