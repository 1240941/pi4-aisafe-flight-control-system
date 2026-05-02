package eapli.aicontrol.collaboratormanagement.domain;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "CUSTOMER_COLLABORATOR", uniqueConstraints = @UniqueConstraint(columnNames = {"user_email", "customer_type", "customer_ref"}))
public class CustomerCollaborator {
    @EmbeddedId
    private CustomerCollaboratorId id;
    @Embedded
    @AttributeOverride(name = "address", column = @Column(name = "user_email", nullable = false, insertable = false, updatable = false))
    private UserEmail email;
    @Embedded
    @AttributeOverride(name = "number", column = @Column(name = "phone_number", nullable = false))
    private PhoneNumber phoneNumber;
    @Enumerated(EnumType.STRING)
    @Column(name = "customer_type", nullable = false, insertable = false, updatable = false)
    private CustomerType customerType;
    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "customer_ref", nullable = false, insertable = false, updatable = false))
    private CustomerRef customerRef;
    @Embedded
    @AttributeOverride(name = "name", column = @Column(name = "position", nullable = false))
    private Position position;
    protected CustomerCollaborator() {}
    public CustomerCollaborator(final String email, final String phoneNumber, final CustomerType customerType, final String customerRef, final String position) {
        this.id = new CustomerCollaboratorId(email, customerType, customerRef);
        this.email = new UserEmail(email);
        this.phoneNumber = new PhoneNumber(phoneNumber);
        this.customerType = customerType;
        this.customerRef = new CustomerRef(customerRef);
        this.position = new Position(position);
    }
    public String email() { return email.address(); }
    public String phoneNumber() { return phoneNumber.number(); }
    public CustomerType customerType() { return customerType; }
    public String customerRef() { return customerRef.value(); }
    public String position() { return position.name(); }
}
