package eapli.aicontrol.aircontrolareamanagement.domain;

import java.util.Objects;

public class AreaCode {
    private final String code;

    public AreaCode(final String code) {
        if (code == null || code.trim().isEmpty()) {
            throw new IllegalArgumentException("Area code must not be blank");
        }
        this.code = code.trim();
    }

    public String code() {
        return code;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AreaCode)) return false;
        AreaCode areaCode = (AreaCode) o;
        return code.equals(areaCode.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code);
    }

    @Override
    public String toString() {
        return code;
    }
}