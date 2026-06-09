package eapli.aicontrol.reporting.domain;

import java.util.Objects;

public final class AreaCode {

    private final String code;

    public AreaCode(final String code) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("area code is required");
        }
        this.code = code.trim();
    }

    public String code() {
        return code;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof AreaCode that)) {
            return false;
        }
        return Objects.equals(code, that.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code);
    }
}
