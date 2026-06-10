package eapli.aicontrol.flightroutemanagement.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CompanyInitialsTest {

    @Test
    void singleWordUsesFirstTwoLetters() {
        assertEquals("AI", CompanyInitials.fromCompanyName("AISafe"));
        assertEquals("AI", CompanyInitials.fromCompanyName("  AISafe  "));
    }

    @Test
    void singleWordStripsNonLettersBeforeTakingInitials() {
        assertEquals("AI", CompanyInitials.fromCompanyName("AI-Safe"));
    }

    @Test
    void multipleWordsUseFirstAndLastWordInitials() {
        assertEquals("TP", CompanyInitials.fromCompanyName("TAP Air Portugal"));
    }

    @Test
    void rejectsNullOrBlankCompanyName() {
        assertThrows(IllegalArgumentException.class, () -> CompanyInitials.fromCompanyName(null));
        assertThrows(IllegalArgumentException.class, () -> CompanyInitials.fromCompanyName("   "));
    }

    @Test
    void rejectsCompanyNameWithoutEnoughLetters() {
        assertThrows(IllegalArgumentException.class, () -> CompanyInitials.fromCompanyName("A"));
        assertThrows(IllegalArgumentException.class, () -> CompanyInitials.fromCompanyName("123"));
    }

    @Test
    void rejectsWordWithoutLettersInMultiWordName() {
        assertThrows(IllegalArgumentException.class, () -> CompanyInitials.fromCompanyName("123 456"));
    }

    @Test
    void usesFirstLetterSkippingLeadingDigitsInWord() {
        assertEquals("TP", CompanyInitials.fromCompanyName("1TAP Air 2Portugal"));
    }
}
