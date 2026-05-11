package eapli.aicontrol.aircontrolareamanagement.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MinFuelAtArrivalTest {

    @Test
    void rejectsNonPositiveFuel() {
        assertThrows(IllegalArgumentException.class,
                () -> new MinFuelAtArrival(0));  // Zero fuel not allowed

        assertThrows(IllegalArgumentException.class,
                () -> new MinFuelAtArrival(-10)); // Negative fuel not allowed
    }

    @Test
    void storesValueCorrectly() {
        MinFuelAtArrival fuel = new MinFuelAtArrival(100);
        assertEquals(100, fuel.value());
    }

    @Test
    void equalityWorks() {
        MinFuelAtArrival a = new MinFuelAtArrival(100);
        MinFuelAtArrival b = new MinFuelAtArrival(100);

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertTrue(a.equals(a));
        assertFalse(a.equals(null));
        assertFalse(a.equals("some string")); // different type
    }

    @Test
    void inequalityWorks() {
        MinFuelAtArrival a = new MinFuelAtArrival(100);
        MinFuelAtArrival b = new MinFuelAtArrival(200);

        assertNotEquals(a, b);
    }

    @Test
    void toStringReturnsValue() {
        MinFuelAtArrival fuel = new MinFuelAtArrival(150);
        String str = fuel.toString();
        assertTrue(str.contains("150"));
    }

    @Test
    void largeValueAccepted() {
        MinFuelAtArrival fuel = new MinFuelAtArrival(Integer.MAX_VALUE);
        assertEquals(Integer.MAX_VALUE, fuel.value());
    }
    @Test
    void hashCodeConsistency() {
        MinFuelAtArrival fuel = new MinFuelAtArrival(123.45);
        int initialHash = fuel.hashCode();
        for (int i = 0; i < 10; i++) {
            assertEquals(initialHash, fuel.hashCode(), "hashCode should be consistent across calls");
        }
    }

    @Test
    void equalityIsReflexiveSymmetricTransitive() {
        MinFuelAtArrival a = new MinFuelAtArrival(50);
        MinFuelAtArrival b = new MinFuelAtArrival(50);
        MinFuelAtArrival c = new MinFuelAtArrival(50);

        // Reflexive
        assertTrue(a.equals(a));

        // Symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // Transitive
        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }

    @Test
    void verySmallPositiveValueAccepted() {
        MinFuelAtArrival fuel = new MinFuelAtArrival(0.0001);
        assertEquals(0.0001, fuel.value());
    }

    @Test
    void decimalValuesStoredCorrectly() {
        MinFuelAtArrival fuel = new MinFuelAtArrival(12.34);
        assertEquals(12.34, fuel.value());
    }

    @Test
    void toStringMatchesValueExactly() {
        MinFuelAtArrival fuel = new MinFuelAtArrival(42.42);
        String str = fuel.toString();
        assertTrue(str.contains("42.42"));
    }

    @Test
    void inequalityWithDifferentValues() {
        MinFuelAtArrival a = new MinFuelAtArrival(10);
        MinFuelAtArrival b = new MinFuelAtArrival(20);
        assertFalse(a.equals(b));
        assertNotEquals(a.hashCode(), b.hashCode());
    }
}