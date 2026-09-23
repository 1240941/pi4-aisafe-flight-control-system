package eapli.aicontrol.usermanagement.domain;

public abstract class User {
    private UserEmail email;
    private String name;
    private PhoneNumber phone;
    private SecurityClearance security;
    private SkillsAssessment skills;
    private UserStatus status;

    protected User() {
    }

    protected User(final UserEmail email, final String name, final PhoneNumber phone,
                     final SecurityClearance security, final SkillsAssessment skills, final UserStatus status) {
        this.email = email;
        this.name = name == null ? null : name.trim();
        this.phone = phone;
        this.security = security;
        this.skills = skills;
        this.status = status == null ? UserStatus.ACTIVE : status;
        validate();
    }

    public UserEmail email() {
        return email;
    }

    public String name() {
        return name;
    }

    public PhoneNumber phone() {
        return phone;
    }

    public SecurityClearance security() {
        return security;
    }

    public SkillsAssessment skills() {
        return skills;
    }

    public UserStatus status() {
        return status;
    }

    public boolean isSecurityClearanceValid() {
        return security.expiryDate().isAfter(DomainClock.today());
    }

    public boolean isSkillsAssessmentExpired() {
        return skills.needsRenewal();
    }

    protected void validate() {
        if (email == null) {
            throw new IllegalArgumentException("Email is required");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name is required");
        }
        if (phone == null) {
            throw new IllegalArgumentException("Phone is required");
        }
        if (security == null || !isSecurityClearanceValid()) {
            throw new IllegalArgumentException("A valid security clearance is required");
        }
        if (skills == null || isSkillsAssessmentExpired()) {
            throw new IllegalArgumentException("Skills assessment must be within 5 years");
        }
    }
}
