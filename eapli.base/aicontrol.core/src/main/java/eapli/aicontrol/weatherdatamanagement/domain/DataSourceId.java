package eapli.aicontrol.weatherdatamanagement.domain;

import java.io.Serializable;
import java.util.Objects;

public final class DataSourceId implements Serializable {
    private final String value;

    public DataSourceId(final String value) {
        this.value = Objects.requireNonNull(value, "value must not be null").trim();
        if (this.value.isEmpty()) {
            throw new IllegalArgumentException("data source id must not be blank");
        }
    }

    public String value() {
        return value;
    }
}
