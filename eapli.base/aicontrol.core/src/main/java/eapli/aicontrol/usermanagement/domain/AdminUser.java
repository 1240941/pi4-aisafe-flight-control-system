package eapli.aicontrol.usermanagement.domain;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("AdminUser")
public class AdminUser extends User {

    @Column(name = "admin_scope")
    private String adminScope;

    protected AdminUser() {
    }

    public AdminUser(final UserEmail email, final String name, final PhoneNumber phone,
                     final SecurityClearance security, final SkillsAssessment skills,
                     final UserStatus status, final String adminScope) {
        super(email, name, phone, security, skills, status);
        if (adminScope == null || adminScope.isBlank()) {
            throw new IllegalArgumentException("Administrator scope is required");
        }
        this.adminScope = adminScope.trim();
    }

    public String adminScope() {
        return adminScope;
    }
}
