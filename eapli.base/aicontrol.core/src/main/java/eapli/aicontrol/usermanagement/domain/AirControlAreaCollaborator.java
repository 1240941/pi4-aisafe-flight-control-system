package eapli.aicontrol.usermanagement.domain;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("AirControlAreaCollaborator")
public class AirControlAreaCollaborator extends User {

    @Column(name = "acac_area_code")
    private String code;

    @Column(name = "acac_job_position")
    private String position;

    protected AirControlAreaCollaborator() {
    }

    public AirControlAreaCollaborator(final UserEmail email, final String name, final PhoneNumber phone,
                                      final SecurityClearance security, final SkillsAssessment skills,
                                      final UserStatus status, final String code, final String position) {
        super(email, name, phone, security, skills, status);
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Area code is required");
        }
        if (position == null || position.isBlank()) {
            throw new IllegalArgumentException("Position is required");
        }
        this.code = code.trim();
        this.position = position.trim();
    }

    public String code() {
        return code;
    }

    public String position() {
        return position;
    }
}
