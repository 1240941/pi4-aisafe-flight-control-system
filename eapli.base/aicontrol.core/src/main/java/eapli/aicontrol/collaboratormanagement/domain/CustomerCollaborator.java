package eapli.aicontrol.collaboratormanagement.domain;

public class CustomerCollaborator {
    private CustomerCollaboratorId id;
    private UserEmail email;
    private PhoneNumber phoneNumber;
    private CustomerType customerType;
    private CustomerRef customerRef;
    private Position position;

    protected CustomerCollaborator() {
    }

    public CustomerCollaborator(final String email, final String phoneNumber, final CustomerType customerType,
                                final String customerRef, final String position) {
        this.id = new CustomerCollaboratorId(email, customerType, customerRef);
        this.email = new UserEmail(email);
        this.phoneNumber = new PhoneNumber(phoneNumber);
        this.customerType = customerType;
        this.customerRef = new CustomerRef(customerRef);
        this.position = new Position(position);
    }

    public String email() {
        return email.address();
    }

    public String phoneNumber() {
        return phoneNumber.number();
    }

    public CustomerType customerType() {
        return customerType;
    }

    public String customerRef() {
        return customerRef.value();
    }

    public String position() {
        return position.name();
    }
}
