package eapli.aicontrol.collaboratormanagement.repositories;

import eapli.aicontrol.collaboratormanagement.domain.CustomerCollaborator;
import eapli.aicontrol.collaboratormanagement.domain.CustomerType;

public interface CustomerCollaboratorRepository {
    boolean existsByEmailAndCustomer(String email, CustomerType customerType, String customerRef);
    CustomerCollaborator save(CustomerCollaborator collaborator);
    void deleteByEmailAndCustomer(String email, CustomerType customerType, String customerRef);
}
