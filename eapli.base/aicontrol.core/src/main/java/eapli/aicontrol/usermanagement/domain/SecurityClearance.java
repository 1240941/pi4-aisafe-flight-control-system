package eapli.aicontrol.usermanagement.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

@Embeddable
public class SecurityClearance implements Serializable {
    private static final long serialVersionUID = 1L;

    @Column(nullable = false)
    private LocalDate expiryDate;

    protected SecurityClearance() {
        // for ORM
    }

    public SecurityClearance(final LocalDate expiryDate) {
        if (expiryDate == null) {
            throw new IllegalArgumentException("Security clearance expiry date is required");
        }
        if (!expiryDate.isAfter(DomainClock.today())) {
            throw new IllegalArgumentException("Security clearance must expire after today");
        }
        this.expiryDate = expiryDate;
    }

    public LocalDate expiryDate() {
        return expiryDate;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SecurityClearance that)) {
            return false;
        }
        return Objects.equals(expiryDate, that.expiryDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(expiryDate);
    }

    @Override
    public String toString() {
        return "SecurityClearance[expiryDate=" + expiryDate + "]";
    }
}
