package eapli.aicontrol.usermanagement.domain;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Embedded;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;

@Entity
@Table(name = "DOMAIN_USER")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "role", discriminatorType = DiscriminatorType.STRING, length = 64)
public abstract class User {
    @EmbeddedId
    @AttributeOverride(name = "address", column = @Column(name = "email", nullable = false, length = 255))
    private UserEmail email;

    @Column(name = "full_name", nullable = false)
    private String name;

    @Embedded
    @AttributeOverride(name = "number", column = @Column(name = "phone", nullable = false, length = 32))
    private PhoneNumber phone;

    @Embedded
    @AttributeOverride(name = "expiryDate", column = @Column(name = "security_expiry", nullable = false))
    private SecurityClearance security;

    @Embedded
    @AttributeOverride(name = "lastAssessmentDate", column = @Column(name = "skills_date", nullable = false))
    private SkillsAssessment skills;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private UserStatus status;

    protected User() {
        // for ORM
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
