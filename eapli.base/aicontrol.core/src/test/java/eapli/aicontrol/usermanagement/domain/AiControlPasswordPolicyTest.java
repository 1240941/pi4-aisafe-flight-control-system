package eapli.aicontrol.usermanagement.domain;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class AiControlPasswordPolicyTest {

    private final AiControlPasswordPolicy policy = new AiControlPasswordPolicy();

    @Test
    @DisplayName("rejects null and empty password")
    void rejectsNullOrEmptyPassword() {
        assertFalse(policy.isSatisfiedBy(null));
        assertFalse(policy.isSatisfiedBy(""));
    }

    @Test
    @DisplayName("rejects passwords shorter than 6 characters")
    void rejectsTooShortPassword() {
        assertFalse(policy.isSatisfiedBy("Ab1"));
        assertFalse(policy.isSatisfiedBy("A1bcd"));
    }

    @Test
    @DisplayName("rejects password without a digit")
    void rejectsPasswordWithoutDigit() {
        assertFalse(policy.isSatisfiedBy("Abcdef"));
    }

    @Test
    @DisplayName("rejects password without an uppercase letter")
    void rejectsPasswordWithoutUppercase() {
        assertFalse(policy.isSatisfiedBy("abcde1"));
    }

    @Test
    @DisplayName("accepts password with minimum required complexity")
    void acceptsPasswordWithUppercaseDigitAndLength() {
        assertTrue(policy.isSatisfiedBy("Abcde1"));
        assertTrue(policy.isSatisfiedBy("StrongPassword9"));
    }
}
