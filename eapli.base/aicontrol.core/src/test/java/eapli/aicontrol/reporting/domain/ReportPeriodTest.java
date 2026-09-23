package eapli.aicontrol.reporting.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ReportPeriodTest {

    @Test
    void createsValidPeriod() {
        final ReportPeriod period = new ReportPeriod(2026, 6);
        assertEquals(2026, period.year());
        assertEquals(6, period.month());
        assertEquals("2026-06", period.label());
    }

    @Test
    void rejectsInvalidMonth() {
        assertThrows(IllegalArgumentException.class, () -> new ReportPeriod(2026, 0));
        assertThrows(IllegalArgumentException.class, () -> new ReportPeriod(2026, 13));
    }

    @Test
    void rejectsInvalidYear() {
        assertThrows(IllegalArgumentException.class, () -> new ReportPeriod(1999, 6));
        assertThrows(IllegalArgumentException.class, () -> new ReportPeriod(2101, 6));
    }

    @Test
    void equalsAndHashCodeUseYearAndMonth() {
        final ReportPeriod june = new ReportPeriod(2026, 6);
        assertEquals(june, new ReportPeriod(2026, 6));
        assertNotEquals(june, new ReportPeriod(2026, 7));
        assertEquals(june.hashCode(), new ReportPeriod(2026, 6).hashCode());
        assertNotEquals(june, "2026-06");
    }
}
