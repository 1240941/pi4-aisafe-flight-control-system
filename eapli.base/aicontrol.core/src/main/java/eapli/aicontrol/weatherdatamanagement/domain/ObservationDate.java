package eapli.aicontrol.weatherdatamanagement.domain;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

public class ObservationDate implements Serializable {
    private final LocalDateTime date;

    public ObservationDate(final LocalDateTime date) {
        this.date = Objects.requireNonNull(date, "observation date must not be null");
    }

    public LocalDateTime date() {
        return date;
    }

    @Override
    public boolean equals(final Object o) {
        return this == o || (o instanceof ObservationDate that && Objects.equals(date, that.date));
    }

    @Override
    public int hashCode() {
        return Objects.hash(date);
    }
}
