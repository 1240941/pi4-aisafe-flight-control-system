package eapli.aicontrol.persistence.impl.jpa.mapper;

import eapli.aicontrol.collaboratormanagement.domain.CustomerCollaborator;
import eapli.aicontrol.persistence.impl.jpa.dto.CustomerCollaboratorDTO;

public final class CustomerCollaboratorMapper {

    private CustomerCollaboratorMapper() {
    }

    public static CustomerCollaborator toDomain(final CustomerCollaboratorDTO dto) {
        if (dto == null) {
            return null;
        }
        return new CustomerCollaborator(
                dto.id().userEmail(),
                dto.phoneNumber(),
                dto.id().customerType(),
                dto.id().customerRef(),
                dto.position());
    }

    public static CustomerCollaboratorDTO toDto(final CustomerCollaborator collaborator) {
        if (collaborator == null) {
            return null;
        }
        return new CustomerCollaboratorDTO(
                collaborator.email(),
                collaborator.customerType(),
                collaborator.customerRef(),
                collaborator.phoneNumber(),
                collaborator.position());
    }
}
