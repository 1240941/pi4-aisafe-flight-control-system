package eapli.aicontrol.usermanagement.domain;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;

import java.util.ArrayList;
import java.util.List;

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

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "DOMAIN_USER_PILOT_CERT", joinColumns = @JoinColumn(name = "pilot_email", referencedColumnName = "email"))
    @Column(name = "aircraft_model_id", nullable = false, length = 120)
    private List<String> certifiedAircraftModelIds = new ArrayList<>();

    protected Pilot() {
    }

    public Pilot(final UserEmail email, final String name, final PhoneNumber phone,
                 final SecurityClearance security, final SkillsAssessment skills, final UserStatus status,
                 final String companyName, final String position, final List<String> certifiedAircraftModelIds,
                 final PilotStatus pilotStatus) {
        super(email, name, phone, security, skills, status);
        if (companyName == null || companyName.isBlank()) {
            throw new IllegalArgumentException("Company name is required");
        }
        if (position == null || position.isBlank()) {
            throw new IllegalArgumentException("Position is required");
        }
        if (certifiedAircraftModelIds == null || certifiedAircraftModelIds.isEmpty()) {
            throw new IllegalArgumentException("At least one certified aircraft model is required");
        }
        this.companyName = companyName.trim();
        this.position = position.trim();
        this.certifiedAircraftModelIds = new ArrayList<>(certifiedAircraftModelIds);
        this.pilotStatus = pilotStatus == null ? PilotStatus.ACTIVE : pilotStatus;
    }

    public String companyName() {
        return companyName;
    }

    public String position() {
        return position;
    }

    public List<String> certifiedAircraftModelIds() {
        return List.copyOf(certifiedAircraftModelIds);
    }

    public PilotStatus pilotStatus() {
        return pilotStatus;
    }
}
