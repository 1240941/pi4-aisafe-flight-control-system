package eapli.aicontrol.persistence.impl.jpa;

import eapli.aicontrol.persistence.impl.jpa.mapper.DomainUserMapper;
import eapli.aicontrol.usermanagement.domain.Pilot;
import eapli.aicontrol.usermanagement.domain.PilotStatus;
import eapli.aicontrol.usermanagement.domain.SecurityClearance;
import eapli.aicontrol.usermanagement.domain.SkillsAssessment;
import eapli.aicontrol.usermanagement.domain.UserEmail;
import eapli.aicontrol.usermanagement.domain.UserStatus;
import eapli.aicontrol.usermanagement.domain.PhoneNumber;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DomainUserMapperTest {

    @Test
    void mapsPilotToDtoAndBack() {
        final Pilot pilot = new Pilot(
                new UserEmail("pilot@aisafe.com"),
                "Demo Pilot",
                new PhoneNumber("+351977777777"),
                new SecurityClearance(LocalDate.now().plusYears(2)),
                new SkillsAssessment(LocalDate.now().minusMonths(3)),
                UserStatus.ACTIVE,
                "AISafe",
                "Captain",
                List.of("737-800", "A320"),
                PilotStatus.ACTIVE);

        final Pilot roundTrip = DomainUserMapper.toPilot(DomainUserMapper.toDto(pilot)).orElseThrow();

        assertEquals(pilot.email().address(), roundTrip.email().address());
        assertEquals(pilot.companyName(), roundTrip.companyName());
        assertEquals(2, roundTrip.certifiedAircraftModelIds().size());
        assertTrue(roundTrip.certifiedAircraftModelIds().contains("737-800"));
    }
}
