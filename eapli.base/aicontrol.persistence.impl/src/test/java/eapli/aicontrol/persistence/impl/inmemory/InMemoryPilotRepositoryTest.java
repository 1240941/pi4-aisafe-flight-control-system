package eapli.aicontrol.persistence.impl.inmemory;

import eapli.aicontrol.pilotmanagement.domain.CertifiedAircraftModelNames;
import eapli.aicontrol.pilotmanagement.domain.Pilot;
import eapli.aicontrol.pilotmanagement.domain.PilotStatus;
import eapli.aicontrol.usermanagement.domain.PhoneNumber;
import eapli.aicontrol.usermanagement.domain.SecurityClearance;
import eapli.aicontrol.usermanagement.domain.SkillsAssessment;
import eapli.aicontrol.usermanagement.domain.UserEmail;
import eapli.aicontrol.usermanagement.domain.UserStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryPilotRepositoryTest {

    private InMemoryPilotRepository repository;

    @BeforeEach
    void setup() {
        repository = new InMemoryPilotRepository();
    }

    @Test
    void saveExistsFindByEmailAndCompanyWork() {
        final UserEmail email = new UserEmail("pilot@aicontrol.local");
        final Pilot pilot = new Pilot(
                email,
                "John Doe",
                new PhoneNumber("123456789"),
                new SecurityClearance(LocalDate.now().plusDays(10)),
                new SkillsAssessment(LocalDate.now().minusYears(1)),
                UserStatus.ACTIVE,
                "AIRLINE_X",
                "Captain",
                new CertifiedAircraftModelNames(List.of("A320", "B737")),
                PilotStatus.ACTIVE);

        assertFalse(repository.existsByEmail(email));
        repository.save(pilot);
        assertTrue(repository.existsByEmail(email));

        final Pilot loaded = repository.findByEmail(email).orElseThrow();
        assertEquals("John Doe", loaded.name());
        assertEquals(2, loaded.certifiedAircraftModels().modelNames().size());
        assertEquals(1, repository.findByCompanyName("AIRLINE_X").size());
    }

    @Test
    void updatePersistsStatusChanges() {
        final UserEmail email = new UserEmail("pilot@aicontrol.local");
        final Pilot pilot = new Pilot(
                email,
                "John Doe",
                new PhoneNumber("123456789"),
                new SecurityClearance(LocalDate.now().plusDays(10)),
                new SkillsAssessment(LocalDate.now().minusYears(1)),
                UserStatus.ACTIVE,
                "AIRLINE_X",
                "Captain",
                new CertifiedAircraftModelNames(List.of("A320")),
                PilotStatus.ACTIVE);

        repository.save(pilot);
        pilot.deactivate();
        repository.update(pilot);

        assertEquals(PilotStatus.INACTIVE,
                repository.findByEmail(email).orElseThrow().pilotStatus());
    }
}
