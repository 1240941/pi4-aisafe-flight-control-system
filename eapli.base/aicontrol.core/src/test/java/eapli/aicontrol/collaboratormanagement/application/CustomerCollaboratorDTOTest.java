package eapli.aicontrol.collaboratormanagement.application;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CustomerCollaboratorDTOTest {

    @Test
    void dtoStoresAllFieldsCorrectly() {

        final CustomerCollaboratorDTO dto =
                new CustomerCollaboratorDTO(
                        "test@mail.com",
                        "+351900000000",
                        "TAP",
                        "Operations"
                );

        assertEquals("test@mail.com", dto.email());
        assertEquals("+351900000000", dto.phoneNumber());
        assertEquals("TAP", dto.customerRef());
        assertEquals("Operations", dto.position());
    }
}