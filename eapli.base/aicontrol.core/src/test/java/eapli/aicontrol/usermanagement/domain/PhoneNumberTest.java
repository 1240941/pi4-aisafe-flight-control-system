package eapli.aicontrol.usermanagement.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PhoneNumberTest {

    @Test
    @DisplayName("accept minimum digit length (7) with plus prefix")
    void acceptSevenDigitsWithPlus() {
        final PhoneNumber p = new PhoneNumber("+1234567");
        assertEquals("+1234567", p.number());
    }

    @Test
    @DisplayName("accept maximum digit length (15) without plus")
    void acceptFifteenDigitsWithoutPlus() {
        final String fifteen = "123456789012345";
        final PhoneNumber p = new PhoneNumber(fifteen);
        assertEquals(fifteen, p.number());
    }

    @Test
    @DisplayName("normalize formatting to digits with optional plus")
    void normalizesParenthesesAndSpaces() {
        final PhoneNumber p = new PhoneNumber("+351 912 345 678");
        assertEquals("+351912345678", p.number());
    }

    @Test
    @DisplayName("reject too few digits")
    void rejectTooFewDigits() {
        assertThrows(IllegalArgumentException.class, () -> new PhoneNumber("+123456"));
    }

    @Test
    @DisplayName("reject too many digits")
    void rejectTooManyDigits() {
        assertThrows(IllegalArgumentException.class, () -> new PhoneNumber("+1234567890123456"));
    }

    @Test
    @DisplayName("reject invalid characters")
    void rejectInvalidCharacters() {
        assertThrows(IllegalArgumentException.class, () -> new PhoneNumber("phone"));
    }

    @Test
    @DisplayName("reject null or blank")
    void rejectNullOrBlank() {
        assertThrows(IllegalArgumentException.class, () -> new PhoneNumber(null));
        assertThrows(IllegalArgumentException.class, () -> new PhoneNumber("   "));
    }

    @Test
    @DisplayName("accept digits with common separators")
    void acceptFormattedInternationalNumber() {
        assertDoesNotThrow(() -> new PhoneNumber("+1 (415) 555-2671"));
    }
}
