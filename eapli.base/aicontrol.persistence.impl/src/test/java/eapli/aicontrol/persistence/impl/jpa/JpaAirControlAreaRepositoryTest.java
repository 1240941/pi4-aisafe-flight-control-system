package eapli.aicontrol.persistence.impl.jpa;

import eapli.aicontrol.aircontrolareamanagement.domain.AirControlArea;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JpaAirControlAreaRepositoryTest {

    private JpaAirControlAreaRepository repo;

    @BeforeEach
    void setup() {
        repo = new JpaAirControlAreaRepository();
        repo.deleteAllForTests();
    }

    @Test
    void saveExistsFindBy() {
        final AirControlArea area = new AirControlArea(
                "ACA1",
                45.0,
                1.0,
                46.0,
                2.0,
                10.0);

        assertFalse(repo.existsByAreaCode("aca1"));

        final AirControlArea saved = repo.save(area);

        assertEquals("ACA1", saved.areaCode());
        assertTrue(repo.existsByAreaCode("ACA1"));
        assertTrue(repo.existsByAreaCode("aca1"));
        assertTrue(repo.findByAreaCode("aca1").isPresent());
    }
}
