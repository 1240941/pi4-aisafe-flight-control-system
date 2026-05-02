package eapli.aicontrol.usermanagement.domain;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("WeatherPerson")
public class WeatherPerson extends User {

    @Column(name = "designation")
    private String designation;

    protected WeatherPerson() {
    }

    public WeatherPerson(final UserEmail email, final String name, final PhoneNumber phone,
                         final SecurityClearance security, final SkillsAssessment skills,
                         final UserStatus status, final String designation) {
        super(email, name, phone, security, skills, status);
        if (designation == null || designation.isBlank()) {
            throw new IllegalArgumentException("Designation is required");
        }
        this.designation = designation.trim();
    }

    public String designation() {
        return designation;
    }
}
