package eapli.aicontrol.pilotmanagement.domain;

import eapli.aicontrol.usermanagement.domain.PhoneNumber;
import eapli.aicontrol.usermanagement.domain.SecurityClearance;
import eapli.aicontrol.usermanagement.domain.SkillsAssessment;
import eapli.aicontrol.usermanagement.domain.User;
import eapli.aicontrol.usermanagement.domain.UserEmail;
import eapli.aicontrol.usermanagement.domain.UserStatus;

public class Pilot extends User {

    private String companyName;
    private String position;
    private PilotStatus pilotStatus;
    private CertifiedAircraftModelNames certifiedAircraftModels;

    protected Pilot() {
    }

    public Pilot(
            final UserEmail email,
            final String name,
            final PhoneNumber phone,
            final SecurityClearance security,
            final SkillsAssessment skills,
            final UserStatus status,
            final String companyName,
            final String position,
            final CertifiedAircraftModelNames certifiedAircraftModels,
            final PilotStatus pilotStatus) {

        super(email, name, phone, security, skills, status);

        if (companyName == null || companyName.isBlank()) {
            throw new IllegalArgumentException("Company name is required");
        }

        if (position == null || position.isBlank()) {
            throw new IllegalArgumentException("Position is required");
        }

        if (certifiedAircraftModels == null) {
            throw new IllegalArgumentException("Certified aircraft models are required");
        }

        this.companyName = companyName.trim();
        this.position = position.trim();
        this.certifiedAircraftModels = certifiedAircraftModels;
        this.pilotStatus = pilotStatus == null ? PilotStatus.ACTIVE : pilotStatus;
    }

    public String companyName() {
        return companyName;
    }

    public String position() {
        return position;
    }

    public CertifiedAircraftModelNames certifiedAircraftModels() {
        return certifiedAircraftModels;
    }

    public PilotStatus pilotStatus() {
        return pilotStatus;
    }

    /**
     * Marks the pilot inactive in the company roster (US077).
     */
    public void deactivate() {
        if (pilotStatus == PilotStatus.INACTIVE) {
            throw new IllegalStateException("pilot is already inactive");
        }
        this.pilotStatus = PilotStatus.INACTIVE;
    }
}
