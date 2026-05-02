package eapli.aicontrol.collaboratormanagement.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;

class CustomerCollaboratorDomainTest {

    @Test
    void createValidCollaborator() {
        final CustomerCollaborator collaborator = new CustomerCollaborator(
                "atcc@tap.pt", "+351912345678", CustomerType.AIR_TRANSPORT_COMPANY, "TAP", "Operations");
        assertEquals("atcc@tap.pt", collaborator.email());
        assertEquals("+351912345678", collaborator.phoneNumber());
        assertEquals(CustomerType.AIR_TRANSPORT_COMPANY, collaborator.customerType());
        assertEquals("TAP", collaborator.customerRef());
        assertEquals("Operations", collaborator.position());
    }

    @Test
    void valueObjectsRejectBlankAndNullData() {
        assertThrows(IllegalArgumentException.class, () -> new UserEmail(" "));
        assertThrows(IllegalArgumentException.class, () -> new PhoneNumber(""));
        assertThrows(IllegalArgumentException.class, () -> new Position("   "));
        assertThrows(IllegalArgumentException.class, () -> new CustomerRef(null));
        assertThrows(IllegalArgumentException.class, () -> new CustomerCollaboratorId(" ", CustomerType.AIR_TRANSPORT_COMPANY, "TAP"));
        assertThrowsExactly(NullPointerException.class, () -> new CustomerCollaboratorId("a@b.pt", null, "TAP"));
    }

    @Test
    void valueObjectsEqualityHashAndToStringCoverage() {
        final UserEmail e1 = new UserEmail("a@b.pt");
        final UserEmail e2 = new UserEmail("a@b.pt");
        final UserEmail e3 = new UserEmail("x@y.pt");
        assertEquals(e1, e2);
        assertEquals(e1.hashCode(), e2.hashCode());
        assertNotEquals(e1, e3);

        final PhoneNumber p1 = new PhoneNumber("+351900000001");
        final PhoneNumber p2 = new PhoneNumber("+351900000001");
        assertEquals(p1, p2);
        assertEquals(p1.hashCode(), p2.hashCode());

        final Position pos1 = new Position("Ops");
        final Position pos2 = new Position("Ops");
        assertEquals(pos1, pos2);
        assertEquals(pos1.hashCode(), pos2.hashCode());

        final CustomerRef c1 = new CustomerRef("TAP");
        final CustomerRef c2 = new CustomerRef("TAP");
        assertEquals(c1, c2);
        assertEquals(c1.hashCode(), c2.hashCode());
    }

    @Test
    void collaboratorIdEqualityAndProperties() {
        final CustomerCollaboratorId id1 = new CustomerCollaboratorId("fco@north.pt", CustomerType.AIR_CONTROL_AREA, "PT_NORTH");
        final CustomerCollaboratorId id2 = new CustomerCollaboratorId("fco@north.pt", CustomerType.AIR_CONTROL_AREA, "PT_NORTH");
        final CustomerCollaboratorId id3 = new CustomerCollaboratorId("fco@north.pt", CustomerType.AIR_TRANSPORT_COMPANY, "TAP");
        assertEquals(id1, id2);
        assertEquals(id1.hashCode(), id2.hashCode());
        assertNotEquals(id1, id3);
        assertEquals("fco@north.pt", id1.userEmail());
        assertEquals(CustomerType.AIR_CONTROL_AREA, id1.customerType());
        assertEquals("PT_NORTH", id1.customerRef());
    }
}
