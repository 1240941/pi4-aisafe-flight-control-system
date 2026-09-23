package eapli.aicontrol.usermanagement.domain;

public class AirTransportCompanyCollaborator extends User {

    private String companyName;
    private String position;

    protected AirTransportCompanyCollaborator() {
    }

    public AirTransportCompanyCollaborator(final UserEmail email, final String name, final PhoneNumber phone,
                                           final SecurityClearance security, final SkillsAssessment skills,
                                           final UserStatus status, final String companyName, final String position) {
        super(email, name, phone, security, skills, status);
        if (companyName == null || companyName.isBlank()) {
            throw new IllegalArgumentException("Company name is required");
        }
        if (position == null || position.isBlank()) {
            throw new IllegalArgumentException("Position is required");
        }
        this.companyName = companyName.trim();
        this.position = position.trim();
    }

    public String companyName() {
        return companyName;
    }

    public String position() {
        return position;
    }
}
