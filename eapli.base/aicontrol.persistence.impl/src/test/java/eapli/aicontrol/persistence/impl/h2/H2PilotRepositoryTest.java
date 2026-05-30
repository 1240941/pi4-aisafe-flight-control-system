package eapli.aicontrol.persistence.impl.h2;

import eapli.aicontrol.pilotmanagement.domain.CertifiedAircraftModelNames;
import eapli.aicontrol.pilotmanagement.domain.Pilot;
import eapli.aicontrol.pilotmanagement.domain.PilotStatus;
import eapli.aicontrol.usermanagement.domain.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class H2PilotRepositoryTest {

    private static final String JDBC_URL = "jdbc:h2:~/eapliaicontrol";
    private static final String JDBC_USER = "sa";
    private static final String JDBC_PASSWORD = "";

    private H2PilotRepository repo;

    @BeforeEach
    void setup() throws Exception {
        try (Connection conn = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
             Statement stmt = conn.createStatement()) {

            stmt.execute("drop table if exists PILOT_CERTIFIED_MODELS");
            stmt.execute("drop table if exists PILOT");
        }

        repo = new H2PilotRepository();
    }

    @Test
    void saveExistsFindBy() {

        final UserEmail email = new UserEmail("pilot@aicontrol.local");

        Pilot pilot = new Pilot(
                email,
                "John Doe",
                new PhoneNumber("123456789"),
                new SecurityClearance(LocalDate.now().plusDays(10)),
                new SkillsAssessment(LocalDate.now().minusYears(1)),
                UserStatus.ACTIVE,
                "AIRLINE_X",
                "Captain",
                new CertifiedAircraftModelNames(List.of("A320", "B737")),
                PilotStatus.ACTIVE
        );

        assertFalse(repo.existsByEmail(email));

        repo.save(pilot);

        assertTrue(repo.existsByEmail(email));

        Pilot loaded = repo.findByEmail(email)
                .orElseThrow();

        assertEquals("pilot@aicontrol.local", loaded.email().address());
        assertEquals("John Doe", loaded.name());
        assertEquals("AIRLINE_X", loaded.companyName());
        assertEquals("Captain", loaded.position());
        assertEquals(PilotStatus.ACTIVE, loaded.pilotStatus());

        assertEquals(2, loaded.certifiedAircraftModels().modelNames().size());
        assertTrue(loaded.certifiedAircraftModels().modelNames().contains("A320"));
        assertTrue(loaded.certifiedAircraftModels().modelNames().contains("B737"));
    }
}