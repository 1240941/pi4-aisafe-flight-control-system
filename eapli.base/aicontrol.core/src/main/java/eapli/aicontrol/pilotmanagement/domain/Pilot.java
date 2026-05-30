package eapli.aicontrol.pilotmanagement.domain;

import eapli.aicontrol.usermanagement.domain.*;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

@Entity
@DiscriminatorValue("Pilot")
public class Pilot extends User {

    @Column(name = "pilot_company_name")
    private String companyName;

    @Column(name = "pilot_job_position")
    private String position;

    @Enumerated(EnumType.STRING)
    @Column(name = "pilot_status")
    private PilotStatus pilotStatus;

    @Embedded
    @AttributeOverride(
            name = "modelNames",
            column = @Column(name = "aircraft_model_name")
    )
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
            final PilotStatus pilotStatus
    ) {

        super(email, name, phone, security, skills, status);

        if (companyName == null || companyName.isBlank()) {
            throw new IllegalArgumentException("Company name is required");
        }

        if (position == null || position.isBlank()) {
            throw new IllegalArgumentException("Position is required");
        }

        if (certifiedAircraftModels == null) {
            throw new IllegalArgumentException(
                    "Certified aircraft models are required"
            );
        }

        this.companyName = companyName.trim();
        this.position = position.trim();
        this.certifiedAircraftModels = certifiedAircraftModels;
        this.pilotStatus =
                pilotStatus == null ? PilotStatus.ACTIVE : pilotStatus;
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

}