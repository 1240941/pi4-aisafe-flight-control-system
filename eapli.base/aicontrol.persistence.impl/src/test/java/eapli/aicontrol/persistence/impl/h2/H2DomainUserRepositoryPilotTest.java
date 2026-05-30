package eapli.aicontrol.persistence.impl.h2;

import eapli.aicontrol.usermanagement.domain.Pilot;
import eapli.aicontrol.usermanagement.domain.PilotStatus;
import eapli.aicontrol.usermanagement.domain.SecurityClearance;
import eapli.aicontrol.usermanagement.domain.SkillsAssessment;
import eapli.aicontrol.usermanagement.domain.UserEmail;
import eapli.aicontrol.usermanagement.domain.UserStatus;
import eapli.aicontrol.usermanagement.domain.PhoneNumber;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class H2DomainUserRepositoryPilotTest {

    private static final String JDBC_URL = "jdbc:h2:~/eapliaicontrol";
    private static final String JDBC_USER = "sa";
    private static final String JDBC_PASSWORD = "";

    private final H2DomainUserRepository repository = new H2DomainUserRepository();

    @BeforeEach
    void cleanupTable() throws Exception {
        try (Connection conn = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
             Statement stmt = conn.createStatement()) {
            stmt.execute("delete from DOMAIN_USER");
        }
    }

    @Test
    void findPilotByEmailReturnsSavedPilot() {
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

        final Optional<Pilot> found = repository.findPilotByEmail("pilot@alsafe.com");
        assertTrue(found.isPresent());
        assertEquals("AISafe", found.orElseThrow().companyName());
        assertEquals(PilotStatus.ACTIVE, found.orElseThrow().pilotStatus());
    }
}
