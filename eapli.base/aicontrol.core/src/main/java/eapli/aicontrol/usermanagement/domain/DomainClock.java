package eapli.aicontrol.usermanagement.domain;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Objects;

public class DomainClock {
    private static Clock clock = Clock.systemDefaultZone();

    private DomainClock() {
    }

    public static LocalDate today() {
        return LocalDate.now(clock);
    }

    public static void setClock(final Clock newClock) {
        clock = Objects.requireNonNull(newClock, "Clock cannot be null");
    }

    public static void reset() {
        clock = Clock.systemDefaultZone();
    }
}
