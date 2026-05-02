package eapli.aicontrol.usermanagement.domain;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SecurityClearanceTest {

    @AfterEach
    void tearDown() {
        DomainClock.reset();
    }

    @Test
    @DisplayName("reject null expiry")
    void rejectNullExpiry() {
        assertThrows(IllegalArgumentException.class, () -> new SecurityClearance(null));
    }

    @Test
    @DisplayName("reject expiry on or before today")
    void rejectExpiryNotStrictlyAfterToday() {
        final LocalDate today = LocalDate.of(2026, 5, 2);
        DomainClock.setClock(fixedClock(today));
        assertThrows(IllegalArgumentException.class, () -> new SecurityClearance(today));
        assertThrows(IllegalArgumentException.class, () -> new SecurityClearance(today.minusDays(1)));
    }

    @Test
    @DisplayName("accept expiry strictly after today")
    void acceptFutureExpiry() {
        final LocalDate today = LocalDate.of(2026, 5, 2);
        DomainClock.setClock(fixedClock(today));
        assertDoesNotThrow(() -> new SecurityClearance(today.plusDays(1)));
    }

    private static Clock fixedClock(final LocalDate day) {
        return Clock.fixed(Instant.parse(day + "T12:00:00Z"), ZoneId.of("UTC"));
    }
}
