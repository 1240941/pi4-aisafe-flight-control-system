package eapli.aicontrol.flightroutemanagement.domain;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RouteNameTest {

    @Test
    void normalizesToUpperCase() {
        final RouteName name = new RouteName(" al101 ");
        assertEquals("AL101", name.name());
    }

    @Test
    void rejectsBlankOrNull() {
        assertThrows(IllegalArgumentException.class, () -> new RouteName(null));
        assertThrows(IllegalArgumentException.class, () -> new RouteName("  "));
    }

    @Test
    void equalsAndHashCode() {
        final RouteName left = new RouteName("AL101");
        final RouteName same = new RouteName("al101");
        final RouteName other = new RouteName("AL102");

        assertEquals(left, same);
        assertEquals(left.hashCode(), same.hashCode());
        assertNotEquals(left, other);
        assertNotEquals(left, null);
        assertNotEquals(left, "AL101");
    }

    @Test
    void protectedConstructorForOrm() throws Exception {
        final Constructor<RouteName> ctor = RouteName.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        final RouteName empty = ctor.newInstance();
        assertEquals(empty, empty);
    }
}
