package eapli.aicontrol.usermanagement.domain;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;

import static org.junit.jupiter.api.Assertions.*;

class UserEmailTest {

    @Test
    void normalizesAndValidatesAllowedDomain() {
        final UserEmail email = new UserEmail("  TEST@AICONTROL.LOCAL ");
        assertEquals("test@aicontrol.local", email.address());
    }

    @Test
    void rejectsBlankInvalidAndDisallowedDomain() {
        assertThrows(IllegalArgumentException.class, () -> new UserEmail(" "));
        assertThrows(IllegalArgumentException.class, () -> new UserEmail("not-an-email"));
        assertThrows(IllegalArgumentException.class, () -> new UserEmail("user@example.com"));
    }

    @Test
    void equalityHashCodeAndToStringContracts() {
        final UserEmail first = new UserEmail("same@aicontrol.local");
        final UserEmail same = new UserEmail("same@aicontrol.local");
        final UserEmail other = new UserEmail("other@aicontrol.local");

        assertEquals(first, same);
        assertEquals(first.hashCode(), same.hashCode());
        assertNotEquals(first, other);
        assertNotEquals(first, null);
        assertNotEquals(first, "same@aicontrol.local");
        assertTrue(first.toString().contains("same@aicontrol.local"));
    }

    @Test
    void ormProtectedConstructorExists() throws Exception {
        final Constructor<UserEmail> ctor = UserEmail.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        final UserEmail email = ctor.newInstance();
        assertNotNull(email);
        assertNull(email.address());
    }
}
