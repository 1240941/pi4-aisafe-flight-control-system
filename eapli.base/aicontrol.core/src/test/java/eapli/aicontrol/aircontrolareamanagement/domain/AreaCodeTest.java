package eapli.aicontrol.aircontrolareamanagement.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AreaCodeTest {

    @Test
    void rejectsBlankAreaCode() {
        assertThrows(IllegalArgumentException.class,
                () -> new AreaCode(" "));
    }

    @Test
    void rejectsNullAreaCode() {
        assertThrows(IllegalArgumentException.class,
                () -> new AreaCode(null));
    }

    @Test
    void storesValueCorrectly() {
        final AreaCode code = new AreaCode("LIS01");
        assertEquals("LIS01", code.code());
    }

    @Test
    void equalityWorks() {
        final AreaCode a = new AreaCode("LIS01");
        final AreaCode b = new AreaCode("LIS01");

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertTrue(a.equals(a));
    }

    @Test
    void inequalityWorks() {
        final AreaCode a = new AreaCode("LIS01");
        final AreaCode b = new AreaCode("OPO01");

        assertNotEquals(a, b);
        assertNotEquals(a.hashCode(), b.hashCode());
        assertFalse(a.equals(b));
    }

    @Test
    void notEqualsNull() {
        final AreaCode code = new AreaCode("LIS01");
        assertFalse(code.equals(null));
    }

    @Test
    void notEqualsDifferentType() {
        final AreaCode code = new AreaCode("LIS01");
        assertFalse(code.equals("LIS01")); // different type
    }

    @Test
    void toStringReturnsCode() {
        final AreaCode code = new AreaCode("LIS01");
        assertEquals("LIS01", code.toString());
    }

    @Test
    void trimsWhitespaceFromInput() {
        final AreaCode code = new AreaCode("  LIS01  ");
        assertEquals("LIS01", code.code(), "Constructor should trim leading/trailing spaces");
    }

    @Test
    void caseSensitivityIsPreserved() {
        final AreaCode upper = new AreaCode("LIS01");
        final AreaCode lower = new AreaCode("lis01");
        assertNotEquals(upper, lower, "AreaCode equality should be case-sensitive");
    }

    @Test
    void multipleInstancesWithSameCodeAreEqual() {
        final AreaCode code1 = new AreaCode("OPO02");
        final AreaCode code2 = new AreaCode("OPO02");
        final AreaCode code3 = new AreaCode("OPO02");
        assertEquals(code1, code2);
        assertEquals(code2, code3);
        assertEquals(code1.hashCode(), code2.hashCode());
    }

    @Test
    void hashCodeConsistency() {
        final AreaCode code = new AreaCode("LIS99");
        int initialHash = code.hashCode();
        for (int i = 0; i < 10; i++) {
            assertEquals(initialHash, code.hashCode(), "hashCode should be consistent across calls");
        }
    }

    @Test
    void equalsIsReflexiveSymmetricTransitive() {
        final AreaCode a = new AreaCode("A01");
        final AreaCode b = new AreaCode("A01");
        final AreaCode c = new AreaCode("A01");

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
    void inequalityWithDifferentCodes() {
        final AreaCode a = new AreaCode("A01");
        final AreaCode b = new AreaCode("B01");
        assertFalse(a.equals(b));
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void toStringReflectsTrimmedCode() {
        final AreaCode code = new AreaCode("  OPO03  ");
        assertEquals("OPO03", code.toString(), "toString should return trimmed code");
    }
}