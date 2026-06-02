package eapli.aicontrol.persistence.impl.jpa;

import eapli.aicontrol.persistence.impl.jpa.mapper.PilotMapper;
import eapli.aicontrol.pilotmanagement.domain.CertifiedAircraftModelNames;
import eapli.aicontrol.pilotmanagement.domain.Pilot;
import eapli.aicontrol.pilotmanagement.domain.PilotStatus;
import eapli.aicontrol.usermanagement.domain.PhoneNumber;
import eapli.aicontrol.usermanagement.domain.SecurityClearance;
import eapli.aicontrol.usermanagement.domain.SkillsAssessment;
import eapli.aicontrol.usermanagement.domain.UserEmail;
import eapli.aicontrol.usermanagement.domain.UserStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PilotMapperTest {

    @Test
    void mapsDomainToDtoAndBack() {
        final Pilot domain = new Pilot(
                new UserEmail("pilot@aicontrol.local"),
                "John Doe",
                new PhoneNumber("123456789"),
                new SecurityClearance(LocalDate.now().plusDays(10)),
                new SkillsAssessment(LocalDate.now().minusYears(1)),
                UserStatus.ACTIVE,
                "AIRLINE_X",
                "Captain",
                new CertifiedAircraftModelNames(List.of("A320")),
                PilotStatus.ACTIVE);

        final Pilot roundTrip = PilotMapper.toDomain(PilotMapper.toDto(domain));

        assertEquals(domain.email().address(), roundTrip.email().address());
        assertEquals(domain.companyName(), roundTrip.companyName());
        assertEquals(domain.certifiedAircraftModels().modelNames(), roundTrip.certifiedAircraftModels().modelNames());
    }
}
