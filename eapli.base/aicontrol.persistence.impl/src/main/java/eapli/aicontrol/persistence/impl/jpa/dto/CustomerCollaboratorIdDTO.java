package eapli.aicontrol.persistence.impl.jpa.dto;

import eapli.aicontrol.collaboratormanagement.domain.CustomerType;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class CustomerCollaboratorIdDTO implements Serializable {

    @Column(name = "user_email", nullable = false, length = 200)
    private String userEmail;

    @Enumerated(EnumType.STRING)
    @Column(name = "customer_type", nullable = false, length = 40)
    private CustomerType customerType;

    @Column(name = "customer_ref", nullable = false, length = 120)
    private String customerRef;

    protected CustomerCollaboratorIdDTO() {
        // JPA
    }

    public CustomerCollaboratorIdDTO(final String userEmail, final CustomerType customerType, final String customerRef) {
        this.userEmail = userEmail;
        this.customerType = customerType;
        this.customerRef = customerRef;
    }

    public String userEmail() {
        return userEmail;
    }

    public CustomerType customerType() {
        return customerType;
    }

    public String customerRef() {
        return customerRef;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CustomerCollaboratorIdDTO that)) {
            return false;
        }
        return Objects.equals(userEmail, that.userEmail)
                && customerType == that.customerType
                && Objects.equals(customerRef, that.customerRef);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userEmail, customerType, customerRef);
    }
}
