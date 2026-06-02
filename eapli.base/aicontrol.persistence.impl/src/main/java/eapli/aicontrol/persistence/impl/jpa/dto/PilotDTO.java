package eapli.aicontrol.persistence.impl.jpa.dto;

import eapli.aicontrol.pilotmanagement.domain.PilotStatus;
import eapli.aicontrol.usermanagement.domain.UserStatus;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "PILOT")
public class PilotDTO {

    @Id
    @Column(name = "email", nullable = false, length = 255)
    private String email;

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Column(name = "phone", nullable = false, length = 50)
    private String phone;

    @Column(name = "security_expiry", nullable = false)
    private LocalDate securityExpiry;

    @Column(name = "skills_date", nullable = false)
    private LocalDate skillsDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private UserStatus status;

    @Column(name = "company_name", nullable = false, length = 120)
    private String companyName;

    @Column(name = "position", nullable = false, length = 120)
    private String position;

    @Enumerated(EnumType.STRING)
    @Column(name = "pilot_status", nullable = false, length = 20)
    private PilotStatus pilotStatus;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "PILOT_CERTIFIED_MODELS",
            joinColumns = @JoinColumn(name = "pilot_email", referencedColumnName = "email"))
    @Column(name = "model_name", nullable = false, length = 120)
    private List<String> certifiedModelNames = new ArrayList<>();

    protected PilotDTO() {
        // JPA
    }

    public PilotDTO(
            final String email,
            final String name,
            final String phone,
            final LocalDate securityExpiry,
            final LocalDate skillsDate,
            final UserStatus status,
            final String companyName,
            final String position,
            final PilotStatus pilotStatus,
            final List<String> certifiedModelNames) {
        this.email = email;
        this.name = name;
        this.phone = phone;
        this.securityExpiry = securityExpiry;
        this.skillsDate = skillsDate;
        this.status = status;
        this.companyName = companyName;
        this.position = position;
        this.pilotStatus = pilotStatus;
        if (certifiedModelNames != null) {
            this.certifiedModelNames = new ArrayList<>(certifiedModelNames);
        }
    }

    public String email() {
        return email;
    }

    public String name() {
        return name;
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

    public String companyName() {
        return companyName;
    }

    public String position() {
        return position;
    }

    public PilotStatus pilotStatus() {
        return pilotStatus;
    }

    public List<String> certifiedModelNames() {
        return certifiedModelNames;
    }
}
