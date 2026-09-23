package eapli.aicontrol.weatherdatamanagement.domain;

import java.io.Serializable;
import java.util.Objects;

public class AreaCode implements Serializable {
    private final String code;

    public AreaCode(final String code) {
        if (code == null || code.trim().isEmpty()) {
            throw new IllegalArgumentException("area code must not be blank");
        }
        this.code = code.trim();
    }

    public String code() {
        return code;
    }

    @Override
    public boolean equals(final Object o) {
        return this == o || (o instanceof AreaCode that && Objects.equals(code, that.code));
    }

    @Override
    public int hashCode() {
        return Objects.hash(code);
    }
}
