package eapli.aicontrol.usermanagement.domain;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SkillsAssessmentTest {

    @AfterEach
    void tearDown() {
        DomainClock.reset();
    }

    @Test
    @DisplayName("reject future assessment date")
    void rejectFutureDate() {
        DomainClock.setClock(fixedClock(LocalDate.of(2026, 5, 2)));
        assertThrows(IllegalArgumentException.class,
                () -> new SkillsAssessment(LocalDate.of(2026, 5, 3)));
    }

    @Test
    @DisplayName("reject null date")
    void rejectNullDate() {
        assertThrows(IllegalArgumentException.class, () -> new SkillsAssessment(null));
    }

    @Test
    @DisplayName("needsRenewal is false exactly five calendar years before today")
    void renewalBoundaryStillValidAtFiveYears() {
        final LocalDate today = LocalDate.of(2026, 5, 2);
        DomainClock.setClock(fixedClock(today));
        final LocalDate fiveYearsAgo = today.minusYears(5);
        final SkillsAssessment s = new SkillsAssessment(fiveYearsAgo);
        assertFalse(s.needsRenewal());
    }

    @Test
    @DisplayName("needsRenewal is true one day beyond five-year boundary")
    void renewalRequiredOneDayBeforeFiveYearCutoff() {
        final LocalDate today = LocalDate.of(2026, 5, 2);
        DomainClock.setClock(fixedClock(today));
        final LocalDate justExpired = today.minusYears(5).minusDays(1);
        final SkillsAssessment s = new SkillsAssessment(justExpired);
        assertTrue(s.needsRenewal());
    }

    @Test
    @DisplayName("needsRenewal is false for recent assessment")
    void noRenewalWithinFiveYears() {
        DomainClock.setClock(fixedClock(LocalDate.of(2026, 5, 2)));
        final SkillsAssessment s = new SkillsAssessment(LocalDate.of(2025, 1, 1));
        assertFalse(s.needsRenewal());
    }

    private static Clock fixedClock(final LocalDate day) {
        return Clock.fixed(Instant.parse(day + "T12:00:00Z"), ZoneId.of("UTC"));
    }
}
