package eapli.aicontrol.usermanagement.domain;

public class FlightControlOperator extends User {

    private String code;
    private String position;

    protected FlightControlOperator() {
    }

    public FlightControlOperator(final UserEmail email, final String name, final PhoneNumber phone,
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
