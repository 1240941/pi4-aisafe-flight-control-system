package eapli.aicontrol.persistence.impl.jpa.mapper;

import eapli.aicontrol.persistence.impl.jpa.dto.PilotDTO;
import eapli.aicontrol.pilotmanagement.domain.CertifiedAircraftModelNames;
import eapli.aicontrol.pilotmanagement.domain.Pilot;
import eapli.aicontrol.usermanagement.domain.PhoneNumber;
import eapli.aicontrol.usermanagement.domain.SecurityClearance;
import eapli.aicontrol.usermanagement.domain.SkillsAssessment;
import eapli.aicontrol.usermanagement.domain.UserEmail;

public final class PilotMapper {

    private PilotMapper() {
    }

    public static Pilot toDomain(final PilotDTO dto) {
        if (dto == null) {
            return null;
        }
        return new Pilot(
                new UserEmail(dto.email()),
                dto.name(),
                new PhoneNumber(dto.phone()),
                new SecurityClearance(dto.securityExpiry()),
                new SkillsAssessment(dto.skillsDate()),
                dto.status(),
                dto.companyName(),
                dto.position(),
                new CertifiedAircraftModelNames(dto.certifiedModelNames()),
                dto.pilotStatus());
    }

    public static PilotDTO toDto(final Pilot pilot) {
        if (pilot == null) {
            return null;
        }
        return new PilotDTO(
                pilot.email().address(),
                pilot.name(),
                pilot.phone().number(),
                pilot.security().expiryDate(),
                pilot.skills().lastAssessmentDate(),
                pilot.status(),
                pilot.companyName(),
                pilot.position(),
                pilot.pilotStatus(),
                pilot.certifiedAircraftModels().modelNames());
    }
}
