package eapli.aicontrol.collaboratormanagement.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class CustomerCollaboratorId implements Serializable {
    @Column(name = "user_email", nullable = false)
    private String userEmail;
    @Enumerated(EnumType.STRING)
    @Column(name = "customer_type", nullable = false)
    private CustomerType customerType;
    @Column(name = "customer_ref", nullable = false)
    private String customerRef;
    protected CustomerCollaboratorId() {}
    public CustomerCollaboratorId(final String userEmail, final CustomerType customerType, final String customerRef) {
        this.userEmail = normalize(userEmail, "userEmail");
        this.customerType = Objects.requireNonNull(customerType, "customerType must not be null");
        this.customerRef = normalize(customerRef, "customerRef");
    }
    private static String normalize(final String value, final String field) {
        if (value == null || value.trim().isEmpty()) throw new IllegalArgumentException(field + " must not be blank");
        return value.trim();
    }
    public String userEmail() { return userEmail; }
    public CustomerType customerType() { return customerType; }
    public String customerRef() { return customerRef; }
    @Override public boolean equals(final Object o) {
        return this == o || (o instanceof CustomerCollaboratorId that && Objects.equals(userEmail, that.userEmail)
                && customerType == that.customerType && Objects.equals(customerRef, that.customerRef));
    }
    @Override public int hashCode() { return Objects.hash(userEmail, customerType, customerRef); }
}
