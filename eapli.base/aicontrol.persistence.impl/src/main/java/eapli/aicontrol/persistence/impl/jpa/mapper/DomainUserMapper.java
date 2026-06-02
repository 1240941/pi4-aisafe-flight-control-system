package eapli.aicontrol.persistence.impl.jpa.mapper;

import eapli.aicontrol.persistence.impl.jpa.dto.DomainUserDTO;
import eapli.aicontrol.usermanagement.domain.AdminUser;
import eapli.aicontrol.usermanagement.domain.AirControlAreaCollaborator;
import eapli.aicontrol.usermanagement.domain.AirTransportCompanyCollaborator;
import eapli.aicontrol.usermanagement.domain.BackofficeOperatorUser;
import eapli.aicontrol.usermanagement.domain.FlightControlOperator;
import eapli.aicontrol.usermanagement.domain.PhoneNumber;
import eapli.aicontrol.usermanagement.domain.Pilot;
import eapli.aicontrol.usermanagement.domain.PilotStatus;
import eapli.aicontrol.usermanagement.domain.SecurityClearance;
import eapli.aicontrol.usermanagement.domain.SkillsAssessment;
import eapli.aicontrol.usermanagement.domain.User;
import eapli.aicontrol.usermanagement.domain.UserEmail;
import eapli.aicontrol.usermanagement.domain.UserStatus;
import eapli.aicontrol.usermanagement.domain.WeatherPerson;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.StringJoiner;

public final class DomainUserMapper {

    private DomainUserMapper() {
    }

    public static DomainUserDTO toDto(final User user) {
        if (user == null) {
            return null;
        }
        return new DomainUserDTO(
                user.email().address(),
                user.name(),
                user.phone().number(),
                user.security().expiryDate(),
                user.skills().lastAssessmentDate(),
                user.status(),
                user.getClass().getSimpleName(),
                roleData(user));
    }

    public static Optional<Pilot> toPilot(final DomainUserDTO dto) {
        if (dto == null || !Pilot.class.getSimpleName().equals(dto.role())) {
            return Optional.empty();
        }
        final Map<String, String> data = parseRoleData(dto.roleData());
        final String certified = data.get("certifiedAircraftModelIds");
        final List<String> modelIds = certified == null || certified.isBlank()
                ? List.of()
                : Arrays.stream(certified.split(","))
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .toList();
        return Optional.of(new Pilot(
                new UserEmail(dto.email()),
                dto.fullName(),
                new PhoneNumber(dto.phone()),
                new SecurityClearance(dto.securityExpiry()),
                new SkillsAssessment(dto.skillsDate()),
                dto.status(),
                data.get("companyName"),
                data.get("position"),
                modelIds,
                PilotStatus.valueOf(data.getOrDefault("pilotStatus", PilotStatus.ACTIVE.name()))));
    }

    public static Optional<String> airTransportCompanyName(final DomainUserDTO dto) {
        if (dto == null || !AirTransportCompanyCollaborator.class.getSimpleName().equals(dto.role())) {
            return Optional.empty();
        }
        final String companyName = parseRoleData(dto.roleData()).get("companyName");
        return Optional.ofNullable(companyName).filter(s -> !s.isBlank());
    }

    static Map<String, String> parseRoleData(final String roleData) {
        final Map<String, String> map = new HashMap<>();
        if (roleData == null || roleData.isBlank()) {
            return map;
        }
        for (final String part : roleData.split(";")) {
            final int eq = part.indexOf('=');
            if (eq > 0) {
                map.put(part.substring(0, eq).trim(), part.substring(eq + 1).trim());
            }
        }
        return map;
    }

    private static String roleData(final User user) {
        final StringJoiner joiner = new StringJoiner(";");
        if (user instanceof AdminUser u) {
            joiner.add("adminScope=" + u.adminScope());
        } else if (user instanceof BackofficeOperatorUser u) {
            joiner.add("operationScope=" + u.operationScope());
        } else if (user instanceof AirTransportCompanyCollaborator u) {
            joiner.add("companyName=" + u.companyName()).add("position=" + u.position());
        } else if (user instanceof Pilot u) {
            joiner.add("companyName=" + u.companyName())
                    .add("position=" + u.position())
                    .add("pilotStatus=" + u.pilotStatus().name())
                    .add("certifiedAircraftModelIds=" + String.join(",", u.certifiedAircraftModelIds()));
        } else if (user instanceof FlightControlOperator u) {
            joiner.add("code=" + u.code()).add("position=" + u.position());
        } else if (user instanceof AirControlAreaCollaborator u) {
            joiner.add("code=" + u.code()).add("position=" + u.position());
        } else if (user instanceof WeatherPerson u) {
            joiner.add("designation=" + u.designation());
        }
        return joiner.toString();
    }
}
