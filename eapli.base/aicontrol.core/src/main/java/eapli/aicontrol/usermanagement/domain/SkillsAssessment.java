package eapli.aicontrol.usermanagement.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

@Embeddable
public class SkillsAssessment implements Serializable {
    private static final long serialVersionUID = 1L;

    @Column(nullable = false)
    private LocalDate lastAssessmentDate;

    protected SkillsAssessment() {
        // for ORM
    }

    public SkillsAssessment(final LocalDate lastAssessmentDate) {
        if (lastAssessmentDate == null) {
            throw new IllegalArgumentException("Skills assessment date is required");
        }
        if (lastAssessmentDate.isAfter(DomainClock.today())) {
            throw new IllegalArgumentException("Skills assessment date cannot be in the future");
        }
        this.lastAssessmentDate = lastAssessmentDate;
    }

    public LocalDate lastAssessmentDate() {
        return lastAssessmentDate;
    }

    public boolean needsRenewal() {
        return lastAssessmentDate.isBefore(DomainClock.today().minusYears(5));
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SkillsAssessment that)) {
            return false;
        }
        return Objects.equals(lastAssessmentDate, that.lastAssessmentDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(lastAssessmentDate);
    }

    @Override
    public String toString() {
        return "SkillsAssessment[lastAssessmentDate=" + lastAssessmentDate + "]";
    }
}
