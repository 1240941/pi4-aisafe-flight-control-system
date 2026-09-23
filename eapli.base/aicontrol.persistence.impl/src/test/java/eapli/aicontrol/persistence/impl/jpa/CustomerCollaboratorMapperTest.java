package eapli.aicontrol.persistence.impl.jpa;

import eapli.aicontrol.collaboratormanagement.domain.CustomerCollaborator;
import eapli.aicontrol.collaboratormanagement.domain.CustomerType;
import eapli.aicontrol.persistence.impl.jpa.mapper.CustomerCollaboratorMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CustomerCollaboratorMapperTest {

    @Test
    void mapsDomainToDtoAndBack() {
        final CustomerCollaborator domain = new CustomerCollaborator(
                "ana@tap.pt", "+351912345678", CustomerType.AIR_TRANSPORT_COMPANY, "TAP", "Operations");

        final CustomerCollaborator roundTrip = CustomerCollaboratorMapper.toDomain(CustomerCollaboratorMapper.toDto(domain));

        assertEquals(domain.email(), roundTrip.email());
        assertEquals(domain.phoneNumber(), roundTrip.phoneNumber());
        assertEquals(domain.customerType(), roundTrip.customerType());
        assertEquals(domain.customerRef(), roundTrip.customerRef());
        assertEquals(domain.position(), roundTrip.position());
    }
}
