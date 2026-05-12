package eapli.aicontrol.collaboratormanagement.application;

public class CustomerCollaboratorDTO {

    private final String email;
    private final String phoneNumber;
    private final String customerRef;
    private final String position;

    public CustomerCollaboratorDTO(
            final String email,
            final String phoneNumber,
            final String customerRef,
            final String position) {

        this.email = email;
        this.phoneNumber = phoneNumber;
        this.customerRef = customerRef;
        this.position = position;
    }

    public String email() {
        return email;
    }

    public String phoneNumber() {
        return phoneNumber;
    }

    public String customerRef() {
        return customerRef;
    }

    public String position() {
        return position;
    }
}