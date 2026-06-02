package eapli.aicontrol.persistence.impl.jpa.dto;

import eapli.aicontrol.collaboratormanagement.domain.CustomerType;
import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "CUSTOMER_COLLABORATOR", uniqueConstraints = @UniqueConstraint(
        columnNames = {"user_email", "customer_type", "customer_ref"}))
public class CustomerCollaboratorDTO {

    @EmbeddedId
    private CustomerCollaboratorIdDTO id;

    @Column(name = "phone_number", nullable = false, length = 40)
    private String phoneNumber;

    @Column(name = "position", nullable = false, length = 120)
    private String position;

    protected CustomerCollaboratorDTO() {
        // JPA
    }

    public CustomerCollaboratorDTO(
            final String userEmail,
            final CustomerType customerType,
            final String customerRef,
            final String phoneNumber,
            final String position) {
        this.id = new CustomerCollaboratorIdDTO(userEmail, customerType, customerRef);
        this.phoneNumber = phoneNumber;
        this.position = position;
    }

    public CustomerCollaboratorIdDTO id() {
        return id;
    }

    public String phoneNumber() {
        return phoneNumber;
    }

    public String position() {
        return position;
    }
}
