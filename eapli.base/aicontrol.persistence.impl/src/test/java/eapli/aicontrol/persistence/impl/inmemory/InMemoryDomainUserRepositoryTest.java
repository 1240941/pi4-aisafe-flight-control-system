package eapli.aicontrol.persistence.impl.inmemory;

import eapli.aicontrol.usermanagement.domain.AirTransportCompanyCollaborator;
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

class InMemoryDomainUserRepositoryTest {

    private InMemoryDomainUserRepository repository;

    @BeforeEach
    void setup() {
        repository = new InMemoryDomainUserRepository();
    }

    @Test
    void saveExistsFindPilotAndCompanyNameWork() {
        final Pilot pilot = new Pilot(
                new UserEmail("pilot@alsafe.com"),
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

        assertTrue(repository.existsByEmail(new UserEmail("PILOT@ALSAFE.COM")));
        assertTrue(repository.findPilotByEmail("pilot@alsafe.com").isPresent());
        assertEquals("AISafe", repository.findPilotByEmail("pilot@alsafe.com").orElseThrow().companyName());

        final AirTransportCompanyCollaborator atcc = new AirTransportCompanyCollaborator(
                new UserEmail("ops@alsafe.com"),
                "Ops User",
                new PhoneNumber("+351900000000"),
                new SecurityClearance(LocalDate.now().plusYears(1)),
                new SkillsAssessment(LocalDate.now().minusMonths(1)),
                UserStatus.ACTIVE,
                "TAP",
                "Dispatcher");
        repository.save(atcc);

        final Optional<String> company = repository.airTransportCompanyNameForUserEmail("ops@alsafe.com");
        assertTrue(company.isPresent());
        assertEquals("TAP", company.orElseThrow());
    }

    @Test
    void hasValidSecurityClearanceForUserEmail() {
        repository.save(new AirTransportCompanyCollaborator(
                new UserEmail("atcc@alsafe.com"), "ATCC", new PhoneNumber("+351900000003"),
                new SecurityClearance(LocalDate.now().plusYears(2)), new SkillsAssessment(LocalDate.now().minusMonths(1)),
                UserStatus.ACTIVE, "ALSafe", "Dispatcher"));
        assertTrue(repository.hasValidSecurityClearanceForUserEmail("atcc@alsafe.com"));
        assertFalse(repository.hasValidSecurityClearanceForUserEmail("missing@alsafe.com"));
    }
}
