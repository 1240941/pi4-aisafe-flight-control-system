package eapli.aicontrol.usermanagement.domain;

import java.util.ArrayList;
import java.util.List;

public class Pilot extends User {

    private String companyName;
    private String position;
    private PilotStatus pilotStatus;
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
