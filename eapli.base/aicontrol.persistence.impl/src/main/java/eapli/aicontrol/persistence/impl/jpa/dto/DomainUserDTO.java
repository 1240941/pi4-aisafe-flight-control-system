package eapli.aicontrol.persistence.impl.jpa.dto;

import eapli.aicontrol.usermanagement.domain.UserStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "DOMAIN_USER")
public class DomainUserDTO {

    @Id
    @Column(name = "email", nullable = false, length = 255)
    private String email;

    @Column(name = "full_name", nullable = false, length = 255)
    private String fullName;

    @Column(name = "phone", nullable = false, length = 32)
    private String phone;

    @Column(name = "security_expiry", nullable = false)
    private LocalDate securityExpiry;

    @Column(name = "skills_date", nullable = false)
    private LocalDate skillsDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private UserStatus status;

    @Column(name = "role", nullable = false, length = 64)
    private String role;

    @Column(name = "role_data", length = 1024)
    private String roleData;

    protected DomainUserDTO() {
        // JPA
    }

    public DomainUserDTO(
            final String email,
            final String fullName,
            final String phone,
            final LocalDate securityExpiry,
            final LocalDate skillsDate,
            final UserStatus status,
            final String role,
            final String roleData) {
        this.email = email;
        this.fullName = fullName;
        this.phone = phone;
        this.securityExpiry = securityExpiry;
        this.skillsDate = skillsDate;
        this.status = status;
        this.role = role;
        this.roleData = roleData;
    }

    public String email() {
        return email;
    }

    public String fullName() {
        return fullName;
    }

    public String phone() {
        return phone;
    }

    public LocalDate securityExpiry() {
        return securityExpiry;
    }

    public LocalDate skillsDate() {
        return skillsDate;
    }

    public UserStatus status() {
        return status;
    }

    public String role() {
        return role;
    }

    public String roleData() {
        return roleData;
    }
}
