package eapli.aicontrol.usermanagement.domain;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DomainClockTest {

    @AfterEach
    void tearDown() {
        DomainClock.reset();
    }

    @Test
    void todayFollowsConfiguredClock() {
        final LocalDate fixed = LocalDate.of(2024, 6, 15);
        DomainClock.setClock(Clock.fixed(Instant.parse(fixed + "T00:00:00Z"), ZoneId.of("UTC")));
        assertEquals(fixed, DomainClock.today());
    }

    @Test
    void setClockRejectsNull() {
        assertThrows(NullPointerException.class, () -> DomainClock.setClock(null));
    }
}
